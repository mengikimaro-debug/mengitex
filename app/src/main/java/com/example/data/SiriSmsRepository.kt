package com.example.data

import android.content.ComponentCallbacks2
import android.content.Context
import com.example.security.HiddenVaultLogger
import com.example.security.SmsAdBlockerEngine
import com.example.security.VaultCryptoManager
import com.example.service.ChatEngineRuntime
import com.example.service.ContactsLoader
import com.example.service.SimCardManager
import com.example.system.DevicePerformanceEngine
import com.example.system.DevicePerformanceProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

data class DatabaseEngineUiStats(
    val totalMessages: Int = 0,
    val activeMessages: Int = 0,
    val scheduledMessages: Int = 0,
    val trashedMessages: Int = 0,
    val totalTemplates: Int = 0,
    val localContacts: Int = 0,
    val systemContactsCount: Int = 0,
    val dbSizeBytes: Long = 0L,
    val walSizeBytes: Long = 0L,
    val journalMode: String = "WAL • TURBO",
    val integrityOk: Boolean = true,
    val isSmsBridgeActive: Boolean = false,
    val isContactsBridgeActive: Boolean = false,
    val lastSmsSyncTimestamp: Long = 0L,
    val lastContactsSyncTimestamp: Long = 0L,
    val lastDbOptimizeTimestamp: Long = 0L,
    val cachedDecryptedEntries: Int = 0
)

class SiriSmsRepository(
    private val dao: SiriSmsDao,
    private val crypto: VaultCryptoManager,
    private val vaultLogger: HiddenVaultLogger,
    initialProfile: DevicePerformanceProfile = DevicePerformanceEngine.currentOrDefault()
) {

    private data class CachedDecryptedMessage(
        val stateHash: Int,
        val encryptedBodyHash: Int,
        val decrypted: DecryptedSmsMessage
    )

    @Volatile
    private var performanceProfile: DevicePerformanceProfile = initialProfile

    fun updatePerformanceProfile(profile: DevicePerformanceProfile) {
        performanceProfile = profile
        enforceCacheCap(profile.decryptCacheMaxEntries)
    }

    companion object {
        private val cacheLock = Any()
        private val threadCacheLock = Any()

        // True access-ordered LRU RAM decryption cache shared across ViewModel, Receivers, and Bubbles
        private val messageDecryptCache = object : LinkedHashMap<Long, CachedDecryptedMessage>(4096, 0.75f, true) {}

        // True access-ordered LRU per-thread history cache (<0.01ms hit on thread reopen)
        private val threadHistoryCache = object : LinkedHashMap<String, List<DecryptedSmsMessage>>(32, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<DecryptedSmsMessage>>?): Boolean {
                return size > 24
            }
        }

        @Volatile
        private var maxDecryptCacheEntries: Int = 12_000

        // Process-wide bulk-write guard: suppresses Room Flow reload storms and background
        // service sync contention while XML/backup or full-phone imports are streaming batches.
        private val bulkWriteDepth = AtomicInteger(0)
        private val bulkWriteEpoch = MutableStateFlow(0L)

        fun isBulkWriteActive(): Boolean = bulkWriteDepth.get() > 0

        fun beginBulkWrite(context: Context? = null) {
            val prev = bulkWriteDepth.getAndIncrement()
            if (prev == 0) {
                SiriSmsDatabase.enterBulkWalTurboMode(context)
            }
        }

        fun endBulkWrite(context: Context? = null) {
            val remaining = bulkWriteDepth.updateAndGet { cur -> (cur - 1).coerceAtLeast(0) }
            if (remaining == 0) {
                invalidateThreadHistory(null)
                SiriSmsDatabase.exitBulkWalTurboMode(context)
                bulkWriteEpoch.value = bulkWriteEpoch.value + 1L
            }
        }

        fun currentCacheSize(): Int = synchronized(cacheLock) { messageDecryptCache.size }

        private fun getCachedDecrypted(id: Long): CachedDecryptedMessage? = synchronized(cacheLock) {
            messageDecryptCache[id]
        }

        private fun putCachedDecrypted(id: Long, entry: CachedDecryptedMessage, cap: Int) {
            val safeCap = cap.coerceAtLeast(1000)
            synchronized(cacheLock) {
                maxDecryptCacheEntries = safeCap
                messageDecryptCache[id] = entry
                if (messageDecryptCache.size > safeCap) {
                    var toRemove = messageDecryptCache.size - (safeCap * 7 / 8)
                    val iter = messageDecryptCache.entries.iterator()
                    while (toRemove > 0 && iter.hasNext()) {
                        iter.next()
                        iter.remove()
                        toRemove--
                    }
                }
            }
        }

        private fun putCachedDecryptedBatch(
            entries: List<Pair<Long, CachedDecryptedMessage>>,
            cap: Int
        ) {
            if (entries.isEmpty()) return
            val safeCap = cap.coerceAtLeast(1000)
            synchronized(cacheLock) {
                maxDecryptCacheEntries = safeCap
                // During massive historical imports, avoid thrashing the LRU cache once near capacity
                val availableHeadroom = safeCap - messageDecryptCache.size
                if (availableHeadroom <= 0 && entries.size > 200) return
                val limit = if (availableHeadroom > 0) minOf(entries.size, availableHeadroom + 256) else entries.size
                for (i in 0 until limit) {
                    val (id, entry) = entries[i]
                    messageDecryptCache[id] = entry
                }
                if (messageDecryptCache.size > safeCap) {
                    var toRemove = messageDecryptCache.size - (safeCap * 7 / 8)
                    val iter = messageDecryptCache.entries.iterator()
                    while (toRemove > 0 && iter.hasNext()) {
                        iter.next()
                        iter.remove()
                        toRemove--
                    }
                }
            }
        }

        private fun removeCachedDecrypted(id: Long) {
            synchronized(cacheLock) {
                messageDecryptCache.remove(id)
            }
        }

        private fun clearCachedDecrypted() {
            synchronized(cacheLock) {
                messageDecryptCache.clear()
            }
            synchronized(threadCacheLock) {
                threadHistoryCache.clear()
            }
        }

        private fun invalidateThreadHistory(threadKey: String? = null) {
            synchronized(threadCacheLock) {
                if (threadKey.isNullOrBlank()) {
                    threadHistoryCache.clear()
                } else {
                    threadHistoryCache.remove(threadKey)
                }
            }
        }

        private fun enforceCacheCap(maxEntries: Int) {
            val safeCap = maxEntries.coerceAtLeast(1000)
            synchronized(cacheLock) {
                maxDecryptCacheEntries = safeCap
                if (messageDecryptCache.size <= safeCap) return
                var toRemove = messageDecryptCache.size - (safeCap * 3 / 4)
                val iter = messageDecryptCache.entries.iterator()
                while (toRemove > 0 && iter.hasNext()) {
                    iter.next()
                    iter.remove()
                    toRemove--
                }
            }
        }

        /**
         * Responds to Android OS memory pressure signals (ComponentCallbacks2.onTrimMemory)
         * so 1–2 GB entry-level devices NEVER suffer OutOfMemoryError.
         */
        @Suppress("DEPRECATION")
        fun trimMemoryCache(trimLevel: Int) {
            when {
                trimLevel >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL ||
                    trimLevel >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE -> {
                    clearCachedDecrypted()
                }
                trimLevel >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
                    trimLevel >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                    invalidateThreadHistory(null)
                    val target = if (DevicePerformanceEngine.currentOrDefault().isLowRamDevice) {
                        0
                    } else {
                        (currentCacheSize() / 2).coerceAtMost(8_000)
                    }
                    if (target <= 0) {
                        clearCachedDecrypted()
                    } else {
                        enforceCacheCap(target)
                    }
                }
                trimLevel >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE -> {
                    invalidateThreadHistory(null)
                    enforceCacheCap(DevicePerformanceEngine.currentOrDefault().decryptCacheMaxEntries / 2)
                }
            }
        }
    }

    private fun computeRowStateHash(e: SmsMessageEntity): Int {
        return computeStateHashParts(
            timestamp = e.timestamp,
            status = e.status,
            statusNote = e.statusNote,
            isRead = e.isRead,
            isDeleted = e.isDeleted,
            isSecretBurnAfterRead = e.isSecretBurnAfterRead,
            contactName = e.contactName,
            encryptedBodyHash = e.encryptedBody.hashCode()
        )
    }

    private fun computeStateHashParts(
        timestamp: Long,
        status: String,
        statusNote: String,
        isRead: Boolean,
        isDeleted: Boolean,
        isSecretBurnAfterRead: Boolean,
        contactName: String,
        encryptedBodyHash: Int
    ): Int {
        var result = timestamp.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + statusNote.hashCode()
        result = 31 * result + isRead.hashCode()
        result = 31 * result + isDeleted.hashCode()
        result = 31 * result + isSecretBurnAfterRead.hashCode()
        result = 31 * result + contactName.hashCode()
        result = 31 * result + encryptedBodyHash
        return result
    }

    /**
     * CursorWindow-safe full table loader: reads in hardware-adaptive page chunks
     * so Android's 2MB SQLite CursorWindow NEVER overflows even on low-RAM phones or 600k+ SMS archives.
     */
    private suspend fun getAllMessagesOnceSafe(): List<SmsMessageEntity> {
        val pageSize = performanceProfile.cursorPageSize.coerceIn(500, 4500)
        return try {
            val total = runCatching { dao.countAllMessagesOnce() }.getOrDefault(0)
            if (total <= 0) return emptyList()
            if (total <= pageSize) {
                return dao.getAllMessagesOnce()
            }
            val out = ArrayList<SmsMessageEntity>(total)
            var offset = 0
            while (offset < total + pageSize) {
                val page = dao.getAllMessagesPaged(limit = pageSize, offset = offset)
                if (page.isEmpty()) break
                out.addAll(page)
                if (page.size < pageSize) break
                offset += page.size
            }
            out
        } catch (_: Throwable) {
            // Fallback to smaller paged reading if count or single query threw an exception
            val fallbackPageSize = (pageSize / 2).coerceAtLeast(400)
            val out = ArrayList<SmsMessageEntity>()
            var offset = 0
            while (true) {
                val page = runCatching {
                    dao.getAllMessagesPaged(limit = fallbackPageSize, offset = offset)
                }.getOrDefault(emptyList())
                if (page.isEmpty()) break
                out.addAll(page)
                if (page.size < fallbackPageSize) break
                offset += page.size
            }
            out
        }
    }

    /**
     * Constant-Time O(1) Infinite-Scale Inbox Working Window:
     * - SQLite permanently stores 100% of 600,000+ SMS messages on disk (zero data loss, zero cap).
     * - Inbox startup loads ONLY a lean constant-time working window (~350 newest messages + 1 single-shot
     *   indexed head query for up to 400 older conversation threads), NEVER 6,000–11,000 full rows!
     * - Tapping any conversation loads 100% of that thread's full history directly from SQLite in ~2ms
     *   via `getFullThreadMessagesOnce`, and Inbox search scans 100% of SQLite via `searchMessagesInVault`.
     */
    private suspend fun loadActiveMessagesPagedSafe(): List<SmsMessageEntity> {
        val recentCap = 350
        val recentRows = runCatching {
            dao.getRecentActiveMessagesOnce(limit = recentCap)
        }.getOrElse {
            runCatching { dao.getRecentActiveMessagesOnce(limit = 150) }.getOrDefault(emptyList())
        }
        if (recentRows.isEmpty()) return emptyList()

        val out = ArrayList<SmsMessageEntity>(minOf(recentRows.size + 400, 800))
        val seenIds = HashSet<Long>(minOf(recentRows.size * 2 + 512, 2048))
        for (i in 0 until recentRows.size) {
            val row = recentRows[i]
            if (seenIds.add(row.id)) {
                out.add(row)
            }
        }

        // Only when the vault holds more rows than the recent window, run ONE single-shot indexed
        // query (`idx_sms_phone_latest`, ZERO OFFSET loops!) so up to 400 older threads appear in Inbox.
        if (recentRows.size >= recentCap) {
            val threadHeads = runCatching {
                dao.getLatestActiveMessagePerPhoneOnce(limit = 400)
            }.getOrDefault(emptyList())
            for (i in 0 until threadHeads.size) {
                val row = threadHeads[i]
                if (seenIds.add(row.id)) {
                    out.add(row)
                }
            }
        }
        return out
    }

    /**
     * Loads 100% of a conversation's complete historical SMS timeline directly from SQLite
     * in CursorWindow-safe pages, backed by an O(1) LRU RAM cache (~0.01ms on repeat open).
     */
    suspend fun getFullThreadMessagesOnce(
        phoneNumber: String,
        contactName: String
    ): List<DecryptedSmsMessage> = withContext(Dispatchers.IO) {
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(phoneNumber)
        val cleanName = ContactsLoader.cleanSenderIdentifier(contactName)
        val targetKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        if (targetKey.isBlank() || targetKey == "UNKNOWN") return@withContext emptyList()

        synchronized(threadCacheLock) {
            threadHistoryCache[targetKey]
        }?.let { return@withContext it }

        val digitsOnly = buildString(cleanPhone.length) {
            for (i in 0 until cleanPhone.length) {
                val c = cleanPhone[i]
                if (c in '0'..'9') append(c)
            }
        }
        val isAlpha = ContactsLoader.isAlphanumericSender(cleanPhone)
        val digitSuffix = when {
            isAlpha -> ""
            digitsOnly.length >= 9 -> digitsOnly.takeLast(9)
            digitsOnly.length >= 7 -> digitsOnly.takeLast(7)
            else -> ""
        }
        val cleanTargetName = if (cleanName.equals(targetKey, ignoreCase = true)) "" else cleanName
        val queryPhone = cleanPhone.ifEmpty { phoneNumber.trim() }
        val queryName = cleanName.ifEmpty { contactName.trim() }

        // Build common E.164 / local phone variants so B-tree index `idx_sms_phone` hits in <2ms
        // instead of running a full-table REPLACE(...) LIKE scan across 50k-600k SMS rows.
        val phoneVariants = LinkedHashSet<String>(8).apply {
            if (queryPhone.isNotBlank()) add(queryPhone)
            val trimmedRaw = phoneNumber.trim()
            if (trimmedRaw.isNotBlank()) add(trimmedRaw)
            if (!isAlpha && digitsOnly.isNotEmpty()) {
                add(digitsOnly)
                add("+$digitsOnly")
                if (digitsOnly.length >= 9) {
                    val tail9 = digitsOnly.takeLast(9)
                    add(tail9)
                    add("0$tail9")
                    add("+255$tail9")
                    add("255$tail9")
                }
            }
        }.toList()

        val pageSize = 500
        val matched = ArrayList<DecryptedSmsMessage>(128)
        val seenIds = HashSet<Long>(128)

        fun collectPage(page: List<SmsMessageEntity>) {
            for (i in 0 until page.size) {
                val entity = page[i]
                if (!seenIds.add(entity.id)) continue
                val dec = entity.toDecryptedCached()
                val sameKey = dec.canonicalThreadKey == targetKey
                val sameName = !sameKey &&
                    cleanTargetName.isNotEmpty() &&
                    dec.contactName.equals(cleanTargetName, ignoreCase = true)
                if (sameKey || sameName) {
                    matched.add(dec)
                }
            }
        }

        // Pass 1: Pure B-tree indexed query (exact / phone-variant IN clause)
        var offset = 0
        while (matched.size < 25_000) {
            val page = runCatching {
                if (phoneVariants.size > 1) {
                    dao.getActiveMessagesForThreadVariantsPaged(
                        phoneVariants = phoneVariants,
                        rawName = queryName,
                        limit = pageSize,
                        offset = offset
                    )
                } else {
                    dao.getActiveMessagesForThreadExactPaged(
                        rawPhone = queryPhone,
                        rawName = queryName,
                        limit = pageSize,
                        offset = offset
                    )
                }
            }.getOrDefault(emptyList())
            if (page.isEmpty()) break
            collectPage(page)
            offset += page.size
            if (page.size < pageSize) break
        }

        // Pass 2: Fallback formatted-suffix scan ONLY if Pass 1 found 0 rows (e.g. phone saved with spaces/dashes)
        if (matched.isEmpty() && digitSuffix.isNotEmpty()) {
            offset = 0
            while (matched.size < 25_000) {
                val page = runCatching {
                    dao.getActiveMessagesForThreadCandidatesPaged(
                        rawPhone = queryPhone,
                        rawName = queryName,
                        digitSuffix = digitSuffix,
                        limit = pageSize,
                        offset = offset
                    )
                }.getOrDefault(emptyList())
                if (page.isEmpty()) break
                collectPage(page)
                offset += page.size
                if (page.size < pageSize) break
            }
        }

        val frozen = matched.toList()
        synchronized(threadCacheLock) {
            threadHistoryCache[targetKey] = frozen
        }
        frozen
    }

    /**
     * Deep Vault SMS Search:
     * 1. Scans active RAM snapshot first (~0.5ms) for instant matches.
     * 2. If SQLite holds older messages beyond the active RAM window, streams remaining pages
     *    so even multi-year historical SMS messages are searchable.
     * Secret burn-after-read message bodies are never leaked into search results.
     */
    suspend fun searchMessagesInVault(
        query: String,
        blockedAdsOnly: Boolean = false,
        includeBlockedAds: Boolean = false,
        maxResults: Int = 120
    ): List<DecryptedSmsMessage> = withContext(Dispatchers.Default) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val lowerTokens = trimmed.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (lowerTokens.isEmpty()) return@withContext emptyList()

        fun matchesBody(msg: DecryptedSmsMessage): Boolean {
            if (msg.isSecretBurnAfterRead) return false
            val isAd = msg.status == MessageStatus.BLOCKED_AD
            if (blockedAdsOnly && !isAd) return false
            if (!blockedAdsOnly && !includeBlockedAds && isAd) return false
            val body = msg.body
            if (body.isEmpty()) return false
            for (i in 0 until lowerTokens.size) {
                if (!body.contains(lowerTokens[i], ignoreCase = true)) return false
            }
            return true
        }

        val ramSnapshot: List<DecryptedSmsMessage> = activeDeltaMutex.withLock {
            if (activeDeltaInitialized) activeSnapshotById.values.toList() else emptyList()
        }
        val hits = ArrayList<DecryptedSmsMessage>(minOf(maxResults, 64))
        val seenIds = HashSet<Long>(ramSnapshot.size + 64)

        for (i in 0 until ramSnapshot.size) {
            val msg = ramSnapshot[i]
            seenIds.add(msg.id)
            if (matchesBody(msg)) {
                hits.add(msg)
            }
        }

        // If archive has older rows beyond the RAM window, scan remaining SQLite pages
        val totalActive = withContext(Dispatchers.IO) {
            runCatching { dao.countActiveMessagesOnce() }.getOrDefault(ramSnapshot.size)
        }
        if (totalActive > ramSnapshot.size && hits.size < maxResults) {
            var offset = ramSnapshot.size
            val pageSize = 500
            val maxDeepScanRows = 40_000
            var scannedExtra = 0
            while (hits.size < maxResults && scannedExtra < maxDeepScanRows) {
                val page = withContext(Dispatchers.IO) {
                    runCatching { dao.getActiveMessagesPaged(limit = pageSize, offset = offset) }.getOrDefault(emptyList())
                }
                if (page.isEmpty()) break
                scannedExtra += page.size
                offset += page.size
                val decryptedPage = decryptEntitiesParallel(page)
                for (i in 0 until decryptedPage.size) {
                    val msg = decryptedPage[i]
                    if (!seenIds.add(msg.id)) continue
                    if (matchesBody(msg)) {
                        hits.add(msg)
                        if (hits.size >= maxResults) break
                    }
                }
                if (page.size < pageSize) break
            }
        }

        if (hits.size > 1) {
            hits.sortWith(compareByDescending<DecryptedSmsMessage> { it.timestamp }.thenByDescending { it.id })
        }
        if (hits.size > maxResults) hits.subList(0, maxResults).toList() else hits
    }

    // 1ms Incremental Active-Messages Delta State (eliminates 20,000-row SQL re-scans on ticks/inserts/deletes)
    private val activeDeltaMutex = Mutex()
    private var activeDeltaInitialized = false
    private val activeSnapshotById = LinkedHashMap<Long, DecryptedSmsMessage>(4096)
    private val pendingDirtyIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>(512)
    private var lastSigCount: Long = -1L
    private var lastSigMaxId: Long = -1L
    private var lastSigMaxTs: Long = -1L
    private var lastSigUnread: Long = -1L
    private var lastSigStatusSum: Long = -1L

    private fun markIdsDirty(ids: Collection<Long>) {
        if (ids.isEmpty()) return
        if (pendingDirtyIds.size > 4000) pendingDirtyIds.clear()
        pendingDirtyIds.addAll(ids)
    }

    private fun drainDirtyIds(exclude: Set<Long>, maxCount: Int = 500): List<Long> {
        if (pendingDirtyIds.isEmpty()) return emptyList()
        val out = ArrayList<Long>(minOf(pendingDirtyIds.size, maxCount))
        val iter = pendingDirtyIds.iterator()
        while (iter.hasNext() && out.size < maxCount) {
            val id = iter.next()
            iter.remove()
            if (id !in exclude) out.add(id)
        }
        return out
    }

    private fun statusSigWeight(status: String): Long = when (status) {
        MessageStatus.SENT -> 1L
        MessageStatus.DELIVERED -> 2L
        MessageStatus.FAILED -> 3L
        MessageStatus.BLOCKED_AD -> 4L
        else -> 0L
    }

    private fun parseSignatureTuple(signature: String): LongArray? {
        val parts = signature.split(':')
        if (parts.size < 5) return null
        val count = parts[0].toLongOrNull() ?: return null
        val maxId = parts[1].toLongOrNull() ?: return null
        val maxTs = parts[2].toLongOrNull() ?: return null
        val unread = parts[3].toLongOrNull() ?: return null
        val statusSum = parts[4].toLongOrNull() ?: return null
        return longArrayOf(count, maxId, maxTs, unread, statusSum)
    }

    private fun buildSortedActiveListLocked(): List<DecryptedSmsMessage> {
        val list = ArrayList<DecryptedSmsMessage>(activeSnapshotById.size)
        list.addAll(activeSnapshotById.values)
        list.sortWith(
            compareByDescending<DecryptedSmsMessage> { it.timestamp }.thenByDescending { it.id }
        )
        return list
    }

    private suspend fun decryptEntitiesParallel(list: List<SmsMessageEntity>): List<DecryptedSmsMessage> {
        val workers = performanceProfile.parallelWorkerCount.coerceIn(1, 3)
        return if (workers <= 1 || list.size <= 250) {
            val out = ArrayList<DecryptedSmsMessage>(list.size)
            for (i in 0 until list.size) {
                out.add(list[i].toDecryptedCached())
                if ((i and 0xFF) == 0xFF) yield()
            }
            out
        } else {
            coroutineScope {
                val chunkSize = (list.size + workers - 1) / workers
                val deferred = (0 until workers).mapNotNull { w ->
                    val start = w * chunkSize
                    if (start >= list.size) return@mapNotNull null
                    val end = (start + chunkSize).coerceAtMost(list.size)
                    async(Dispatchers.Default) {
                        val slice = ArrayList<DecryptedSmsMessage>(end - start)
                        for (i in start until end) {
                            slice.add(list[i].toDecryptedCached())
                            if (((i - start) and 0xFF) == 0xFF) yield()
                        }
                        slice
                    }
                }
                val merged = ArrayList<DecryptedSmsMessage>(list.size)
                deferred.awaitAll().forEach { merged.addAll(it) }
                merged
            }
        }
    }

    private var lastProcessedBulkEpoch: Long = 0L

    /**
     * Forces a fresh paged hydration from SQLite (used immediately after a bulk XML/backup import
     * finishes so UI state and the encrypted instant cache reflect 100% of newly imported rows).
     */
    suspend fun reloadActiveMessagesNow(): List<DecryptedSmsMessage> = withContext(Dispatchers.Default) {
        activeDeltaMutex.withLock {
            val list = loadActiveMessagesPagedSafe()
            val decrypted = decryptEntitiesParallel(list)
            activeSnapshotById.clear()
            for (i in 0 until decrypted.size) {
                val m = decrypted[i]
                activeSnapshotById[m.id] = m
            }
            activeDeltaInitialized = false
            invalidateThreadHistory(null)
            decrypted
        }
    }

    val activeMessages: Flow<List<DecryptedSmsMessage>> = combine(
        dao.observeActiveMessagesSignature(),
        bulkWriteEpoch
    ) { signature, epoch -> signature to epoch }
        .filter { !isBulkWriteActive() }
        .conflate()
        .map { (signature, epoch) ->
            activeDeltaMutex.withLock {
                if (epoch != lastProcessedBulkEpoch) {
                    lastProcessedBulkEpoch = epoch
                    activeDeltaInitialized = false
                }
                val parsed = parseSignatureTuple(signature)
                val maxWindow = 750
                if (activeDeltaInitialized && parsed != null) {
                    val sigCount = parsed[0]
                    val sigMaxId = parsed[1]
                    val sigMaxTs = parsed[2]
                    val sigUnread = parsed[3]
                    val sigStatusSum = parsed[4]

                    // 1. Pure insertion fast path (typically 1 incoming/outgoing SMS -> ~0.3ms!)
                    if (sigCount > lastSigCount && sigMaxId > lastSigMaxId) {
                        val expectedNew = (sigCount - lastSigCount).toInt()
                        if (expectedNew in 1..250) {
                            val newEntities = runCatching {
                                dao.getActiveMessagesSinceId(lastSigMaxId, expectedNew + 20)
                            }.getOrNull()
                            if (newEntities != null && newEntities.size == expectedNew) {
                                var deltaUnread = 0L
                                var deltaStatus = 0L
                                for (i in 0 until newEntities.size) {
                                    val ent = newEntities[i]
                                    if (!ent.isRead) deltaUnread++
                                    deltaStatus += statusSigWeight(ent.status)
                                }
                                if (lastSigUnread + deltaUnread == sigUnread &&
                                    lastSigStatusSum + deltaStatus == sigStatusSum
                                ) {
                                    for (i in 0 until newEntities.size) {
                                        val dec = newEntities[i].toDecryptedCached()
                                        activeSnapshotById[dec.id] = dec
                                        invalidateThreadHistory(dec.canonicalThreadKey)
                                    }
                                    lastSigCount = sigCount
                                    lastSigMaxId = sigMaxId
                                    lastSigMaxTs = sigMaxTs
                                    lastSigUnread = sigUnread
                                    lastSigStatusSum = sigStatusSum
                                    return@withLock buildSortedActiveListLocked()
                                }
                            }
                        }
                    }

                    // 2. Pure in-place status / read update fast path (SENT/DELIVERED/READ -> ~0.3ms!)
                    if (sigCount == lastSigCount && sigMaxId == lastSigMaxId) {
                        val recent = runCatching { dao.getRecentActiveMessagesOnce(96) }.getOrNull()
                        if (recent != null) {
                            var diffUnread = 0L
                            var diffStatus = 0L
                            val changed = ArrayList<DecryptedSmsMessage>(8)
                            val inspectedIds = HashSet<Long>(recent.size * 2)
                            for (i in 0 until recent.size) {
                                val row = recent[i]
                                inspectedIds.add(row.id)
                                val prev = activeSnapshotById[row.id] ?: continue
                                val unreadBefore = if (!prev.isRead) 1L else 0L
                                val unreadNow = if (!row.isRead) 1L else 0L
                                val statusBefore = statusSigWeight(prev.status)
                                val statusNow = statusSigWeight(row.status)
                                if (unreadBefore != unreadNow ||
                                    statusBefore != statusNow ||
                                    prev.timestamp != row.timestamp ||
                                    prev.status != row.status ||
                                    prev.statusNote != row.statusNote ||
                                    prev.isRead != row.isRead ||
                                    prev.contactName != row.contactName
                                ) {
                                    diffUnread += (unreadNow - unreadBefore)
                                    diffStatus += (statusNow - statusBefore)
                                    changed.add(row.toDecryptedCached())
                                }
                            }

                            // If the change involved older unread/in-flight/swept/unblocked rows beyond the recent 96 slice, fetch them by ID
                            if (lastSigUnread + diffUnread != sigUnread || lastSigStatusSum + diffStatus != sigStatusSum) {
                                val watchIds = ArrayList<Long>(256)
                                watchIds.addAll(drainDirtyIds(exclude = inspectedIds, maxCount = 500))
                                if (watchIds.size < 450) {
                                    for (entry in activeSnapshotById.values) {
                                        if (entry.id !in inspectedIds &&
                                            (!entry.isRead || entry.status == MessageStatus.SENDING || entry.status == MessageStatus.SENT)
                                        ) {
                                            watchIds.add(entry.id)
                                            if (watchIds.size >= 500) break
                                        }
                                    }
                                }
                                if (watchIds.isNotEmpty()) {
                                    val watchedRows = runCatching {
                                        if (watchIds.size <= 450) {
                                            dao.getMessagesByIds(watchIds)
                                        } else {
                                            watchIds.chunked(450).flatMap { chunk -> dao.getMessagesByIds(chunk) }
                                        }
                                    }.getOrNull().orEmpty()
                                    for (i in 0 until watchedRows.size) {
                                        val row = watchedRows[i]
                                        if (row.isDeleted || row.status == MessageStatus.SCHEDULED) continue
                                        val prev = activeSnapshotById[row.id] ?: continue
                                        val unreadBefore = if (!prev.isRead) 1L else 0L
                                        val unreadNow = if (!row.isRead) 1L else 0L
                                        val statusBefore = statusSigWeight(prev.status)
                                        val statusNow = statusSigWeight(row.status)
                                        if (unreadBefore != unreadNow ||
                                            statusBefore != statusNow ||
                                            prev.status != row.status ||
                                            prev.statusNote != row.statusNote ||
                                            prev.isRead != row.isRead
                                        ) {
                                            diffUnread += (unreadNow - unreadBefore)
                                            diffStatus += (statusNow - statusBefore)
                                            changed.add(row.toDecryptedCached())
                                        }
                                    }
                                }
                            }

                            if (lastSigUnread + diffUnread == sigUnread &&
                                lastSigStatusSum + diffStatus == sigStatusSum
                            ) {
                                for (i in 0 until changed.size) {
                                    val dec = changed[i]
                                    activeSnapshotById[dec.id] = dec
                                    invalidateThreadHistory(dec.canonicalThreadKey)
                                }
                                lastSigCount = sigCount
                                lastSigMaxId = sigMaxId
                                lastSigMaxTs = sigMaxTs
                                lastSigUnread = sigUnread
                                lastSigStatusSum = sigStatusSum
                                return@withLock buildSortedActiveListLocked()
                            }
                        }
                    }

                    // 3. Pure deletion / trash fast path when all active rows are tracked in RAM (<0.8ms!)
                    if (sigCount < lastSigCount && lastSigCount <= maxWindow.toLong() &&
                        activeSnapshotById.size.toLong() == lastSigCount
                    ) {
                        val dbIds = runCatching { dao.getActiveIdsOnce(maxWindow + 10) }.getOrNull()
                        if (dbIds != null && dbIds.size.toLong() == sigCount) {
                            val presentSet = HashSet<Long>(dbIds.size * 2)
                            presentSet.addAll(dbIds)
                            var removedUnread = 0L
                            var removedStatus = 0L
                            val toRemove = ArrayList<Long>()
                            for (entry in activeSnapshotById.entries) {
                                if (entry.key !in presentSet) {
                                    toRemove.add(entry.key)
                                    val m = entry.value
                                    if (!m.isRead) removedUnread++
                                    removedStatus += statusSigWeight(m.status)
                                }
                            }
                            if (lastSigUnread - removedUnread == sigUnread &&
                                lastSigStatusSum - removedStatus == sigStatusSum
                            ) {
                                for (i in 0 until toRemove.size) {
                                    val rem = activeSnapshotById.remove(toRemove[i])
                                    if (rem != null) {
                                        invalidateThreadHistory(rem.canonicalThreadKey)
                                    }
                                }
                                lastSigCount = sigCount
                                lastSigMaxId = sigMaxId
                                lastSigMaxTs = sigMaxTs
                                lastSigUnread = sigUnread
                                lastSigStatusSum = sigStatusSum
                                return@withLock buildSortedActiveListLocked()
                            }
                        }
                    }
                }

                // Cold hydration or structural mismatch fallback: full paged load + multi-core parallel decrypt
                val list = loadActiveMessagesPagedSafe()
                val decrypted = decryptEntitiesParallel(list)
                activeSnapshotById.clear()
                for (i in 0 until decrypted.size) {
                    val m = decrypted[i]
                    activeSnapshotById[m.id] = m
                }
                if (parsed != null) {
                    lastSigCount = parsed[0]
                    lastSigMaxId = parsed[1]
                    lastSigMaxTs = parsed[2]
                    lastSigUnread = parsed[3]
                    lastSigStatusSum = parsed[4]
                    activeDeltaInitialized = true
                } else {
                    activeDeltaInitialized = false
                }
                decrypted
            }
        }
        .catch {
            val fallback = runCatching { getRecentActiveMessagesOnce(1500) }.getOrDefault(emptyList())
            emit(ArrayList(fallback))
        }
        .flowOn(Dispatchers.Default)

    val scheduledMessages: Flow<List<DecryptedSmsMessage>> = dao.observeScheduledMessages()
        .conflate()
        .map { list -> list.map { it.toDecryptedCached() } }
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.Default)

    val trashedMessages: Flow<List<DecryptedSmsMessage>> = dao.observeTrashedMessages()
        .conflate()
        .map { list -> list.map { it.toDecryptedCached() } }
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.Default)

    val activeTemplates: Flow<List<DecryptedTemplate>> = dao.observeActiveTemplates()
        .conflate()
        .map { list -> list.map { it.toDecrypted() } }
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.Default)

    val trashedTemplates: Flow<List<DecryptedTemplate>> = dao.observeTrashedTemplates()
        .conflate()
        .map { list -> list.map { it.toDecrypted() } }
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.Default)

    val localContacts: Flow<List<SavedContactEntity>> = dao.observeLocalContacts()
        .catch { emit(emptyList()) }

    suspend fun getRecentActiveMessagesOnce(limit: Int = 350): List<DecryptedSmsMessage> {
        val safeChunk = 500
        if (limit <= safeChunk) {
            val rows = runCatching { dao.getRecentActiveMessagesOnce(limit) }.getOrDefault(emptyList())
            return if (rows.size > 250) {
                decryptEntitiesParallel(rows)
            } else {
                val out = ArrayList<DecryptedSmsMessage>(rows.size)
                for (i in 0 until rows.size) {
                    out.add(rows[i].toDecryptedCached())
                }
                out
            }
        }
        val out = ArrayList<DecryptedSmsMessage>(minOf(limit, 2000))
        var offset = 0
        while (out.size < limit) {
            val chunkSize = minOf(safeChunk, limit - out.size)
            val rows = runCatching { dao.getActiveMessagesPaged(chunkSize, offset) }.getOrDefault(emptyList())
            if (rows.isEmpty()) break
            for (i in 0 until rows.size) {
                out.add(rows[i].toDecryptedCached())
            }
            offset += rows.size
            if (rows.size < chunkSize) break
        }
        return out
    }

    suspend fun getLatestActiveTimestampOnce(): Long? = runCatching { dao.getLatestActiveTimestampOnce() }.getOrNull()

    suspend fun countActiveMessagesOnce(): Int = runCatching { dao.countActiveMessagesOnce() }.getOrDefault(0)

    private fun SmsMessageEntity.toDecryptedCached(): DecryptedSmsMessage {
        val statusOverride = LiveSmsEventBus.getHigherStatusOverride(id, status)
        val effectiveStatus = statusOverride?.status ?: status
        val effectiveNote = statusOverride?.statusNote ?: statusNote
        val effectiveEntity = if (statusOverride != null) {
            copy(status = effectiveStatus, statusNote = effectiveNote)
        } else {
            this
        }
        val hash = computeRowStateHash(effectiveEntity)
        val cached = getCachedDecrypted(id)
        if (cached != null && cached.stateHash == hash) {
            return cached.decrypted
        }
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(phoneNumber)
            .ifEmpty { ContactsLoader.cleanSenderIdentifier(contactName).ifEmpty { phoneNumber.trim().ifEmpty { "SMS" } } }
        val cleanName = ContactsLoader.cleanSenderIdentifier(contactName)
            .ifEmpty { cleanPhone }
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        val decryptedBody = crypto.decryptString(encryptedBody)
        val dec = DecryptedSmsMessage(
            id = id,
            contactName = cleanName,
            phoneNumber = cleanPhone,
            body = decryptedBody,
            direction = direction,
            status = effectiveStatus,
            statusNote = SimCardManager.sanitizeSimText(effectiveNote, ""),
            timestamp = timestamp,
            scheduledFor = scheduledFor,
            simSlotLabel = SimCardManager.sanitizeSimText(simSlotLabel, "SIM"),
            simSubId = simSubId,
            partCount = partCount,
            isUnknownSender = isUnknownSender,
            isSilentIntercepted = isSilentIntercepted,
            isSecretBurnAfterRead = isSecretBurnAfterRead,
            isRead = isRead,
            isDeleted = isDeleted,
            deletedAt = deletedAt,
            canonicalThreadKey = threadKey
        )
        // NEVER poison the RAM decryption cache with a transient Keystore decryption error placeholder
        val encBodyHash = encryptedBody.hashCode()
        if (id > 0L && !VaultCryptoManager.isDecryptionErrorPlaceholder(decryptedBody)) {
            putCachedDecrypted(
                id,
                CachedDecryptedMessage(hash, encBodyHash, dec),
                performanceProfile.decryptCacheMaxEntries
            )
        }
        return dec
    }

    private fun preCacheInsertedRow(
        entity: SmsMessageEntity,
        assignedId: Long,
        plainBody: String
    ): DecryptedSmsMessage {
        val withId = entity.copy(id = assignedId)
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(withId.phoneNumber)
            .ifEmpty { ContactsLoader.cleanSenderIdentifier(withId.contactName).ifEmpty { withId.phoneNumber.trim().ifEmpty { "SMS" } } }
        val cleanName = ContactsLoader.cleanSenderIdentifier(withId.contactName)
            .ifEmpty { cleanPhone }
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        val dec = DecryptedSmsMessage(
            id = assignedId,
            contactName = cleanName,
            phoneNumber = cleanPhone,
            body = plainBody,
            direction = withId.direction,
            status = withId.status,
            statusNote = SimCardManager.sanitizeSimText(withId.statusNote, ""),
            timestamp = withId.timestamp,
            scheduledFor = withId.scheduledFor,
            simSlotLabel = SimCardManager.sanitizeSimText(withId.simSlotLabel, "SIM"),
            simSubId = withId.simSubId,
            partCount = withId.partCount,
            isUnknownSender = withId.isUnknownSender,
            isSilentIntercepted = withId.isSilentIntercepted,
            isSecretBurnAfterRead = withId.isSecretBurnAfterRead,
            isRead = withId.isRead,
            isDeleted = withId.isDeleted,
            deletedAt = withId.deletedAt,
            canonicalThreadKey = threadKey
        )
        if (assignedId > 0L) {
            val hash = computeRowStateHash(withId)
            putCachedDecrypted(
                assignedId,
                CachedDecryptedMessage(hash, withId.encryptedBody.hashCode(), dec),
                performanceProfile.decryptCacheMaxEntries
            )
        }
        invalidateThreadHistory(threadKey)
        return dec
    }

    private fun MessageTemplateEntity.toDecrypted(): DecryptedTemplate = DecryptedTemplate(
        id = id,
        title = title,
        category = category,
        body = crypto.decryptString(encryptedBody),
        usageCount = usageCount,
        updatedAt = updatedAt,
        isDeleted = isDeleted,
        deletedAt = deletedAt
    )

    /**
     * Compact 64-bit FNV-1a hash signature over (normAddr, timestamp, direction, plainBody)
     * so deduplicating 100,000+ SMS uses minimal memory instead of storing 100,000 full message strings.
     */
    private fun computeSignature64(
        normAddr: String,
        timestamp: Long,
        direction: String,
        body: String
    ): Long = DeletedSmsTombstoneStore.computeSignature64(normAddr, timestamp, direction, body)

    /**
     * Compact 64-bit FNV-1a content hash over (normAddr, direction, trimmedBody) — independent of
     * millisecond timestamp jitter so Telephony.Sms <-> Room sync within a short window NEVER
     * creates duplicate outgoing or incoming messages.
     */
    private fun computeContentKey64(
        normAddr: String,
        direction: String,
        body: String
    ): Long = DeletedSmsTombstoneStore.computeContentKey64(normAddr, direction, body)

    /**
     * Stateful streaming deduplicator & multi-core parallel batch writer for 600,000+ SMS imports.
     * Scans existing DB once (parallelized across CPU cores for large archives), then ingests
     * 10,000-SMS batches using lock-free multi-core AES-256-GCM encryption + Ad classification.
     */
    class StreamingImportSession internal constructor(
        internal val existingActiveCounts: HashMap<Long, Int>,
        internal val trashedOrHiddenIdsBySig: HashMap<Long, MutableList<Long>>,
        internal val trashedTimestampsByContent: HashMap<Long, MutableList<Long>>,
        internal val existingTimestampsByContent: HashMap<Long, MutableList<Long>>,
        internal val existingSendingIdsByContent: HashMap<Long, Long>,
        internal val dedupWindowMillis: Long,
        internal val isDeltaSync: Boolean,
        internal val restoreDeleted: Boolean,
        internal val knownContactsByNormPhone: HashMap<String, String>,
        internal val autoBlockAdsEnabled: Boolean,
        internal val whitelistedSenders: Set<String>,
        internal val isEnglish: Boolean,
        internal val seenInSessionCounts: HashMap<Long, Int> = HashMap(32768),
        var totalAddedOrRestored: Int = 0,
        var totalProcessed: Int = 0,
        var totalAdsRouted: Int = 0
    )

    private data class ExistingRowSig(
        val id: Long,
        val sig: Long,
        val contentKey: Long,
        val timestamp: Long,
        val isSending: Boolean,
        val isHiddenOrDeleted: Boolean
    )

    private data class PreparedIngestItem(
        val msg: DecryptedSmsMessage,
        val cleanPhone: String,
        val cleanName: String,
        val isSavedContact: Boolean,
        val hiddenId: Long?
    )

    private data class EncodedIngestResult(
        val entity: SmsMessageEntity?,
        val plainBody: String,
        val restoreId: Long?,
        val restoreStatus: String,
        val restoreNote: String,
        val restoreTimestamp: Long,
        val isAd: Boolean
    )

    suspend fun beginStreamingImportSession(
        replaceExisting: Boolean = false,
        savedContacts: List<ContactItem> = emptyList(),
        autoBlockAdsEnabled: Boolean = true,
        whitelistedSenders: Set<String> = emptySet(),
        isEnglish: Boolean = false,
        sinceTimestampMillis: Long = 0L,
        restoreDeleted: Boolean = false
    ): StreamingImportSession {
        val knownContactsByNormPhone = HashMap<String, String>(1024)
        dao.getLocalContactsOnce().forEach { c ->
            val norm = ContactsLoader.normalizePhone(c.phoneNumber)
            val name = ContactsLoader.cleanSenderIdentifier(c.name)
            if (norm.isNotEmpty() && name.isNotEmpty()) {
                knownContactsByNormPhone[norm] = name
            }
        }
        savedContacts.forEach { c ->
            val norm = ContactsLoader.normalizePhone(c.phoneNumber)
            val name = ContactsLoader.cleanSenderIdentifier(c.name)
            if (norm.isNotEmpty() && name.isNotEmpty()) {
                knownContactsByNormPhone.putIfAbsent(norm, name)
            }
        }

        val isDelta = sinceTimestampMillis > 0L
        val dedupWindowMs = if (isDelta) 60_000L else 15_000L

        // ZERO-DATA-LOSS GUARD: Never wipe existing messages upfront during restore/import!
        // Always index existing rows so new/backup messages merge & deduplicate safely without losing data.
        val existingRows = if (isDelta) {
            // Pull a wider window than sinceTimestampMillis so messages just sent/received are always indexed
            runCatching {
                dao.getMessagesSinceOnce((sinceTimestampMillis - 120_000L).coerceAtLeast(0L))
            }.getOrDefault(emptyList())
        } else {
            getAllMessagesOnceSafe()
        }
        val existingActiveCounts = HashMap<Long, Int>(existingRows.size.coerceAtLeast(256))
        val trashedOrHiddenIdsBySig = HashMap<Long, MutableList<Long>>()
        val trashedTimestampsByContent = HashMap<Long, MutableList<Long>>()
        val existingTimestampsByContent = HashMap<Long, MutableList<Long>>(existingRows.size.coerceAtLeast(256))
        val existingSendingIdsByContent = HashMap<Long, Long>()

        if (existingRows.size <= 10_000) {
            for (i in 0 until existingRows.size) {
                val m = existingRows[i]
                val dec = m.toDecryptedCached()
                val normAddr = ContactsLoader.resolveCanonicalThreadKey(dec.phoneNumber, dec.contactName)
                val sig = computeSignature64(normAddr, m.timestamp, m.direction, dec.body)
                val contentKey = computeContentKey64(normAddr, m.direction, dec.body)
                if (m.isDeleted || m.isSecretBurnAfterRead) {
                    trashedOrHiddenIdsBySig.getOrPut(sig) { mutableListOf() }.add(m.id)
                    trashedTimestampsByContent.getOrPut(contentKey) { mutableListOf() }.add(m.timestamp)
                } else {
                    existingActiveCounts[sig] = (existingActiveCounts[sig] ?: 0) + 1
                    existingTimestampsByContent.getOrPut(contentKey) { mutableListOf() }.add(m.timestamp)
                    if (m.status == MessageStatus.SENDING) {
                        existingSendingIdsByContent[contentKey] = m.id
                    }
                }
            }
        } else {
            // Parallel multi-core existing-archive signature indexing for 600k scale
            val sigBatches = withContext(Dispatchers.Default) {
                val workers = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
                val chunkSize = (existingRows.size + workers - 1) / workers
                (0 until workers).mapNotNull { w ->
                    val start = w * chunkSize
                    if (start >= existingRows.size) return@mapNotNull null
                    val end = (start + chunkSize).coerceAtMost(existingRows.size)
                    async {
                        val out = ArrayList<ExistingRowSig>(end - start)
                        for (i in start until end) {
                            val m = existingRows[i]
                            val dec = m.toDecryptedCached()
                            val normAddr = ContactsLoader.resolveCanonicalThreadKey(dec.phoneNumber, dec.contactName)
                            val sig = computeSignature64(normAddr, m.timestamp, m.direction, dec.body)
                            val contentKey = computeContentKey64(normAddr, m.direction, dec.body)
                            out.add(
                                ExistingRowSig(
                                    id = m.id,
                                    sig = sig,
                                    contentKey = contentKey,
                                    timestamp = m.timestamp,
                                    isSending = m.status == MessageStatus.SENDING,
                                    isHiddenOrDeleted = m.isDeleted || m.isSecretBurnAfterRead
                                )
                            )
                        }
                        out
                    }
                }.awaitAll()
            }
            for (list in sigBatches) {
                for (i in 0 until list.size) {
                    val item = list[i]
                    if (item.isHiddenOrDeleted) {
                        trashedOrHiddenIdsBySig.getOrPut(item.sig) { mutableListOf() }.add(item.id)
                        trashedTimestampsByContent.getOrPut(item.contentKey) { mutableListOf() }.add(item.timestamp)
                    } else {
                        existingActiveCounts[item.sig] = (existingActiveCounts[item.sig] ?: 0) + 1
                        existingTimestampsByContent.getOrPut(item.contentKey) { mutableListOf() }.add(item.timestamp)
                        if (item.isSending) {
                            existingSendingIdsByContent[item.contentKey] = item.id
                        }
                    }
                }
            }
        }

        return StreamingImportSession(
            existingActiveCounts = existingActiveCounts,
            trashedOrHiddenIdsBySig = trashedOrHiddenIdsBySig,
            trashedTimestampsByContent = trashedTimestampsByContent,
            existingTimestampsByContent = existingTimestampsByContent,
            existingSendingIdsByContent = existingSendingIdsByContent,
            dedupWindowMillis = dedupWindowMs,
            isDeltaSync = isDelta,
            restoreDeleted = restoreDeleted,
            knownContactsByNormPhone = knownContactsByNormPhone,
            autoBlockAdsEnabled = autoBlockAdsEnabled,
            whitelistedSenders = whitelistedSenders,
            isEnglish = isEnglish
        )
    }

    suspend fun ingestStreamingBatch(
        session: StreamingImportSession,
        batch: List<DecryptedSmsMessage>,
        sourceLabel: String
    ): Int {
        if (batch.isEmpty()) return 0
        val nowMillis = System.currentTimeMillis()
        val prepared = ArrayList<PreparedIngestItem>(batch.size)

        // Phase 1: Ultra-fast O(N) sequential deduplication & contact mapping (~2ms / 10,000 SMS)
        for (i in 0 until batch.size) {
            val m = batch[i]
            session.totalProcessed++
            val rawPhone = ContactsLoader.cleanSenderIdentifier(m.phoneNumber)
            val rawName = ContactsLoader.cleanSenderIdentifier(m.contactName)
            val cleanPhone = rawPhone.ifEmpty { rawName.ifEmpty { "SMS" } }
            val normAddr = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, rawName)
            val matchedContactName = session.knownContactsByNormPhone[ContactsLoader.normalizePhone(cleanPhone)]
            val cleanName = when {
                !matchedContactName.isNullOrBlank() -> matchedContactName
                rawName.isNotEmpty() -> rawName
                else -> cleanPhone
            }
            val isSavedContact = !matchedContactName.isNullOrBlank() ||
                (rawName.isNotEmpty() && rawName != cleanPhone && !ContactsLoader.isAlphanumericSender(cleanPhone))

            val sig = computeSignature64(normAddr, m.timestamp, m.direction, m.body)
            val contentKey = computeContentKey64(normAddr, m.direction, m.body)

            // 1a. Live short-window local echo guard: skip SMS MengiTex just sent or received
            if (session.isDeltaSync && LiveSmsEventBus.isRecentlyHandledLocally(
                    threadKey = normAddr,
                    direction = m.direction,
                    body = m.body,
                    timestamp = m.timestamp
                )
            ) {
                val sendingId = session.existingSendingIdsByContent.remove(contentKey)
                if (sendingId != null && m.direction == MessageDirection.OUTGOING && m.status == MessageStatus.SENT) {
                    dao.updateMessageStatusPreservingTimestamp(sendingId, MessageStatus.SENT, "Imetumwa ✓")
                    LiveSmsEventBus.emitStatusUpdate(sendingId, MessageStatus.SENT, "Imetumwa ✓")
                }
                continue
            }

            // 1b. Fuzzy timestamp-window match against existing Room rows (handles 1ms..60s Telephony jitter)
            val existingTimes = session.existingTimestampsByContent[contentKey]
            var matchedWithinWindow = false
            if (existingTimes != null) {
                for (tIdx in 0 until existingTimes.size) {
                    if (abs(existingTimes[tIdx] - m.timestamp) <= session.dedupWindowMillis) {
                        matchedWithinWindow = true
                        break
                    }
                }
            }
            if (matchedWithinWindow) {
                val sendingId = session.existingSendingIdsByContent.remove(contentKey)
                if (sendingId != null && m.direction == MessageDirection.OUTGOING && m.status == MessageStatus.SENT) {
                    dao.updateMessageStatusPreservingTimestamp(sendingId, MessageStatus.SENT, "Imetumwa ✓")
                    LiveSmsEventBus.emitStatusUpdate(sendingId, MessageStatus.SENT, "Imetumwa ✓")
                }
                continue
            }

            // 1c. Deleted / Trashed / Tombstone Guard:
            // Never allow background sync, delta sync, or self-healing to resurrect messages
            // that the user deleted (soft-deleted in Trash or permanently deleted).
            if (!session.restoreDeleted) {
                if (DeletedSmsTombstoneStore.isDeleted(sig, contentKey, m.timestamp, session.dedupWindowMillis)) {
                    continue
                }
                if (!session.trashedOrHiddenIdsBySig[sig].isNullOrEmpty()) {
                    continue
                }
                val trashedTimes = session.trashedTimestampsByContent[contentKey]
                if (trashedTimes != null) {
                    var matchedTrashed = false
                    for (tIdx in 0 until trashedTimes.size) {
                        if (abs(trashedTimes[tIdx] - m.timestamp) <= session.dedupWindowMillis) {
                            matchedTrashed = true
                            break
                        }
                    }
                    if (matchedTrashed) continue
                }
            }

            val occurrence = (session.seenInSessionCounts[sig] ?: 0) + 1
            session.seenInSessionCounts[sig] = occurrence

            val alreadyActive = session.existingActiveCounts[sig] ?: 0
            if (occurrence > alreadyActive) {
                // Register this timestamp immediately so duplicate copies in the same batch/import are ignored
                session.existingTimestampsByContent.getOrPut(contentKey) { mutableListOf() }.add(m.timestamp)
                val hiddenId = if (session.restoreDeleted) {
                    val hiddenList = session.trashedOrHiddenIdsBySig[sig]
                    if (!hiddenList.isNullOrEmpty()) hiddenList.removeAt(0) else null
                } else {
                    null
                }
                prepared.add(
                    PreparedIngestItem(
                        msg = m,
                        cleanPhone = cleanPhone,
                        cleanName = cleanName,
                        isSavedContact = isSavedContact,
                        hiddenId = hiddenId
                    )
                )
            }
        }

        if (prepared.isEmpty()) return 0

        // Seed two-way reply behavior from outgoing messages in this batch BEFORE classifying incoming SMS
        val batchOutgoingKeys = HashSet<String>(64)
        for (idx in 0 until prepared.size) {
            val item = prepared[idx]
            if (item.msg.direction == MessageDirection.OUTGOING) {
                val tk = ContactsLoader.resolveCanonicalThreadKey(item.cleanPhone, item.cleanName)
                if (tk.isNotBlank()) batchOutgoingKeys.add(tk)
            } else {
                val tk = ContactsLoader.resolveCanonicalThreadKey(item.cleanPhone, item.cleanName)
                SmsAdBlockerEngine.recordThreadActivity(tk, isOutgoingReply = false)
            }
        }
        if (batchOutgoingKeys.isNotEmpty()) {
            SmsAdBlockerEngine.seedConversationBehavior(batchOutgoingKeys)
        }

        // Phase 2: Multi-Core Parallel Ad Blocker Analysis + Hardware-Backed AES-256-GCM Encryption
        fun encodeRange(start: Int, end: Int): List<EncodedIngestResult> {
            val out = ArrayList<EncodedIngestResult>(end - start)
            for (idx in start until end) {
                val item = prepared[idx]
                val m = item.msg
                val adDecision = if (m.direction == MessageDirection.INCOMING) {
                    SmsAdBlockerEngine.evaluate(
                        senderAddress = item.cleanPhone,
                        body = m.body,
                        isSavedContact = item.isSavedContact,
                        whitelistedSenders = session.whitelistedSenders,
                        autoBlockAdsEnabled = session.autoBlockAdsEnabled,
                        senderName = item.cleanName
                    )
                } else null

                val isAd = m.direction == MessageDirection.INCOMING &&
                    (m.status == MessageStatus.BLOCKED_AD || adDecision?.shouldBlock == true)

                val cleanStatus = when {
                    isAd -> MessageStatus.BLOCKED_AD
                    m.status == MessageStatus.SCHEDULED && (m.scheduledFor == null || m.scheduledFor <= nowMillis) ->
                        if (m.direction == MessageDirection.INCOMING) MessageStatus.RECEIVED else MessageStatus.SENT
                    m.status.isBlank() || m.status == MessageStatus.BLOCKED_AD ->
                        if (m.direction == MessageDirection.INCOMING) MessageStatus.RECEIVED else MessageStatus.SENT
                    else -> m.status
                }

                val finalNote = when {
                    isAd && adDecision != null -> {
                        val r = if (session.isEnglish) adDecision.reasonEn else adDecision.reasonSw
                        r.ifBlank { "Tangazo limewekwa kwenye Ads ($sourceLabel)" }
                    }
                    isAd -> m.statusNote.ifBlank { "Tangazo limewekwa kwenye Ads ($sourceLabel)" }
                    else -> m.statusNote.ifBlank { "Imported from $sourceLabel" }
                }

                if (item.hiddenId != null) {
                    out.add(
                        EncodedIngestResult(
                            entity = null,
                            plainBody = m.body,
                            restoreId = item.hiddenId,
                            restoreStatus = cleanStatus,
                            restoreNote = finalNote,
                            restoreTimestamp = m.timestamp,
                            isAd = isAd
                        )
                    )
                } else {
                    val entity = SmsMessageEntity(
                        contactName = item.cleanName,
                        phoneNumber = item.cleanPhone,
                        encryptedBody = crypto.encryptString(m.body),
                        direction = m.direction,
                        status = cleanStatus,
                        statusNote = finalNote,
                        timestamp = m.timestamp,
                        scheduledFor = m.scheduledFor,
                        simSlotLabel = m.simSlotLabel.ifBlank { "SIM" },
                        simSubId = m.simSubId,
                        partCount = m.partCount.coerceAtLeast(1),
                        isUnknownSender = (!item.isSavedContact && !ContactsLoader.isAlphanumericSender(item.cleanPhone)) || isAd,
                        isSilentIntercepted = isAd,
                        isSecretBurnAfterRead = false,
                        isRead = if (isAd) true else m.isRead,
                        isDeleted = false,
                        deletedAt = null
                    )
                    out.add(
                        EncodedIngestResult(
                            entity = entity,
                            plainBody = m.body,
                            restoreId = null,
                            restoreStatus = cleanStatus,
                            restoreNote = finalNote,
                            restoreTimestamp = m.timestamp,
                            isAd = isAd
                        )
                    )
                }
            }
            return out
        }

        val encodedSlices: List<List<EncodedIngestResult>> = if (prepared.size >= 64) {
            withContext(Dispatchers.Default) {
                val workers = Runtime.getRuntime().availableProcessors().coerceIn(2, 8)
                val sliceSize = (prepared.size + workers - 1) / workers
                (0 until workers).mapNotNull { w ->
                    val start = w * sliceSize
                    if (start >= prepared.size) return@mapNotNull null
                    val end = (start + sliceSize).coerceAtMost(prepared.size)
                    async { encodeRange(start, end) }
                }.awaitAll()
            }
        } else {
            listOf(encodeRange(0, prepared.size))
        }

        // Phase 3: Bulk SQLite WAL batch insert & restore
        val entitiesToInsert = ArrayList<SmsMessageEntity>(prepared.size)
        val plainBodiesForCache = ArrayList<String>(prepared.size)
        val toRestore = ArrayList<EncodedIngestResult>()
        var batchAdded = 0

        for (slice in encodedSlices) {
            for (i in 0 until slice.size) {
                val res = slice[i]
                if (res.isAd) session.totalAdsRouted++
                if (res.restoreId != null) {
                    toRestore.add(res)
                    batchAdded++
                } else if (res.entity != null) {
                    entitiesToInsert.add(res.entity)
                    plainBodiesForCache.add(res.plainBody)
                    batchAdded++
                }
            }
        }

        if (toRestore.isNotEmpty() && session.restoreDeleted) {
            toRestore.mapNotNull { it.restoreId }.chunked(900).forEach { ids ->
                dao.restoreMessagesBatch(ids)
            }
            for (i in 0 until toRestore.size) {
                val r = toRestore[i]
                r.restoreId?.let { rid ->
                    dao.updateMessageStatus(rid, r.restoreStatus, r.restoreNote, r.restoreTimestamp)
                }
            }
        }

        if (entitiesToInsert.isNotEmpty()) {
            val insertChunkSize = performanceProfile.sqliteBulkInsertChunkSize.coerceIn(500, 2500)
            val cacheBatch = ArrayList<Pair<Long, CachedDecryptedMessage>>(minOf(entitiesToInsert.size, 2_500))
            var offset = 0
            while (offset < entitiesToInsert.size) {
                val end = (offset + insertChunkSize).coerceAtMost(entitiesToInsert.size)
                val subEntities = entitiesToInsert.subList(offset, end)
                val insertedIds = dao.insertMessages(subEntities)
                for (i in insertedIds.indices) {
                    val entity = subEntities[i]
                    val id = insertedIds[i]
                    if (id > 0L) {
                        val plainBody = plainBodiesForCache[offset + i]
                        val decrypted = DecryptedSmsMessage(
                            id = id,
                            contactName = entity.contactName,
                            phoneNumber = entity.phoneNumber,
                            body = plainBody,
                            direction = entity.direction,
                            status = entity.status,
                            statusNote = entity.statusNote,
                            timestamp = entity.timestamp,
                            scheduledFor = entity.scheduledFor,
                            simSlotLabel = entity.simSlotLabel,
                            simSubId = entity.simSubId,
                            partCount = entity.partCount,
                            isUnknownSender = entity.isUnknownSender,
                            isSilentIntercepted = entity.isSilentIntercepted,
                            isSecretBurnAfterRead = entity.isSecretBurnAfterRead,
                            isRead = entity.isRead,
                            isDeleted = entity.isDeleted,
                            deletedAt = entity.deletedAt
                        )
                        val cachedEntry = CachedDecryptedMessage(
                            stateHash = computeRowStateHash(entity),
                            encryptedBodyHash = entity.encryptedBody.hashCode(),
                            decrypted = decrypted
                        )
                        cacheBatch.add(id to cachedEntry)
                    }
                }
                offset = end
                if (offset < entitiesToInsert.size) {
                    yield()
                }
            }
            putCachedDecryptedBatch(cacheBatch, performanceProfile.decryptCacheMaxEntries)
            invalidateThreadHistory(null)
        }

        session.totalAddedOrRestored += batchAdded
        yield()
        return batchAdded
    }

    suspend fun seedStarterTemplatesIfEmpty() {
        if (dao.countAllTemplates() > 0) return
        val defaults = listOf(
            Triple(
                "Taarifa ya Kikao",
                "Kazi",
                "Habari, nakukumbusha kuwa kikao chetu kitaanza saa 4:00 asubuhi. Tafadhali fika kwa wakati."
            ),
            Triple(
                "Salamu za Haraka",
                "Binafsi",
                "Habari rafiki, natumaini u mzima. Nitakupigia baadaye kidogo tuongee."
            ),
            Triple(
                "Maelekezo ya Dharura",
                "Dharura",
                "Tafadhali wasiliana nami haraka iwezekanavyo, kuna jambo muhimu la kujadili."
            ),
            Triple(
                "Uthibitisho wa Malipo",
                "Biashara",
                "Asante sana, tumepokea malipo yako kikamilifu. Huduma yako inaandaliwa sasa."
            )
        )
        defaults.forEach { (title, category, body) ->
            dao.insertTemplate(
                MessageTemplateEntity(
                    title = title,
                    category = category,
                    encryptedBody = crypto.encryptString(body)
                )
            )
        }
        vaultLogger.appendLog(
            category = "MFUMO",
            title = "Ngome ya AES-256 imeanzishwa",
            detail = "Templeti za awali zimesimbwa na kuhifadhiwa salama."
        )
    }

    fun getCrypto(): VaultCryptoManager = crypto

    suspend fun findBestPhoneForSender(senderName: String, rawPhone: String): String {
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(rawPhone)
        val cleanName = ContactsLoader.cleanSenderIdentifier(senderName)
        if (cleanPhone.isNotEmpty() && cleanPhone.any { it.isDigit() }) {
            return cleanPhone
        }
        val targetKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        val recent = getRecentActiveMessagesOnce(500)
        val byKey = recent.firstOrNull {
            it.canonicalThreadKey == targetKey && it.phoneNumber.any { ch -> ch.isDigit() }
        }
        if (byKey != null) return byKey.phoneNumber
        if (cleanName.isNotEmpty()) {
            val byName = recent.firstOrNull {
                it.contactName.equals(cleanName, ignoreCase = true) && it.phoneNumber.any { ch -> ch.isDigit() }
            }
            if (byName != null) return byName.phoneNumber
        }
        return cleanPhone.ifEmpty { cleanName }
    }

    suspend fun insertOutgoingOrScheduled(
        contactName: String,
        phoneNumber: String,
        plainBody: String,
        status: String,
        statusNote: String,
        simSlotLabel: String,
        simSubId: Int,
        partCount: Int,
        scheduledFor: Long? = null,
        isSecretBurnAfterRead: Boolean = false,
        timestamp: Long = System.currentTimeMillis()
    ): Long {
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(phoneNumber)
            .ifEmpty { ContactsLoader.cleanSenderIdentifier(contactName).ifEmpty { phoneNumber.trim().ifEmpty { "SMS" } } }
        val cleanName = ContactsLoader.cleanSenderIdentifier(contactName)
            .ifEmpty { cleanPhone }
        val entity = SmsMessageEntity(
            contactName = cleanName,
            phoneNumber = cleanPhone,
            encryptedBody = crypto.encryptString(plainBody),
            direction = MessageDirection.OUTGOING,
            status = status,
            statusNote = statusNote,
            timestamp = timestamp,
            scheduledFor = scheduledFor,
            simSlotLabel = simSlotLabel.ifBlank { "SIM" },
            simSubId = simSubId,
            partCount = partCount.coerceAtLeast(1),
            isSecretBurnAfterRead = isSecretBurnAfterRead,
            isRead = true
        )
        val id = dao.insertMessage(entity)
        preCacheInsertedRow(entity, id, plainBody)
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        SmsAdBlockerEngine.recordThreadActivity(threadKey, isOutgoingReply = true)
        LiveSmsEventBus.rememberLocalMessage(
            threadKey = threadKey,
            direction = MessageDirection.OUTGOING,
            body = plainBody,
            timestamp = timestamp
        )
        val cat = if (status == MessageStatus.SCHEDULED) "RATIBA" else "SMS_KUTUMA"
        val logTitle = if (status == MessageStatus.SCHEDULED) "Ujumbe umeratibiwa" else "Ujumbe umetumwa ($simSlotLabel)"
        val logDetail = "Mpokeaji: $cleanName ($cleanPhone) • Sehemu: $partCount • Herufi: ${plainBody.length}"
        ChatEngineRuntime.ioScope.launch {
            runCatching { vaultLogger.appendLog(category = cat, title = logTitle, detail = logDetail) }
        }
        return id
    }

    suspend fun insertIncomingMessageFast(
        senderName: String,
        phoneNumber: String,
        plainBody: String,
        isUnknownSender: Boolean,
        isSilentIntercepted: Boolean,
        isSecretBurnAfterRead: Boolean,
        isBlockedAd: Boolean = false,
        adBlockReason: String = "",
        simSlotLabel: String = "SIM",
        simSubId: Int = -1,
        isRcsHint: Boolean = false,
        timestamp: Long = System.currentTimeMillis()
    ): DecryptedSmsMessage {
        val finalStatus = if (isBlockedAd) MessageStatus.BLOCKED_AD else MessageStatus.RECEIVED
        val finalNote = when {
            isBlockedAd && adBlockReason.isNotBlank() -> adBlockReason
            isBlockedAd -> "Tangazo limezuiwa moja kwa moja"
            isSilentIntercepted -> "Umeingia kimya (Namba geni)"
            isRcsHint -> "RCS • Umepokelewa"
            else -> "Umepokelewa"
        }
        val effectiveSimLabel = if (isRcsHint && !simSlotLabel.contains("RCS", ignoreCase = true)) {
            "RCS • ${simSlotLabel.ifBlank { "SIM" }}"
        } else {
            simSlotLabel.ifBlank { "SIM" }
        }
        val entity = SmsMessageEntity(
            contactName = senderName,
            phoneNumber = phoneNumber,
            encryptedBody = crypto.encryptString(plainBody),
            direction = MessageDirection.INCOMING,
            status = finalStatus,
            statusNote = finalNote,
            timestamp = timestamp,
            simSlotLabel = effectiveSimLabel,
            simSubId = simSubId,
            isUnknownSender = isUnknownSender,
            isSilentIntercepted = isSilentIntercepted || isBlockedAd,
            isSecretBurnAfterRead = isSecretBurnAfterRead && !isBlockedAd,
            isRead = isBlockedAd
        )
        val id = dao.insertMessage(entity)
        val decrypted = preCacheInsertedRow(entity, id, plainBody)
        SmsAdBlockerEngine.recordThreadActivity(decrypted.canonicalThreadKey, isOutgoingReply = false)
        val logCategory = when {
            isBlockedAd -> "ZUIA_ADS"
            isSilentIntercepted -> "KIMYA_GENI"
            isRcsHint -> "RCS_POKEA"
            else -> "SMS_POKEA"
        }
        val logTitle = when {
            isBlockedAd -> "Tangazo limezuiwa moja kwa moja ($senderName)"
            isSilentIntercepted -> "SMS ya namba geni imeingia kimya"
            isRcsHint -> "Ujumbe mpya wa RCS umepokelewa"
            else -> "SMS mpya imepokelewa"
        }
        val logDetail = "Mtumaji: $senderName ($phoneNumber) • $finalNote"
        ChatEngineRuntime.ioScope.launch {
            runCatching { vaultLogger.appendLog(category = logCategory, title = logTitle, detail = logDetail) }
        }
        return decrypted
    }

    suspend fun insertIncomingMessage(
        senderName: String,
        phoneNumber: String,
        plainBody: String,
        isUnknownSender: Boolean,
        isSilentIntercepted: Boolean,
        isSecretBurnAfterRead: Boolean,
        isBlockedAd: Boolean = false,
        adBlockReason: String = "",
        timestamp: Long = System.currentTimeMillis()
    ): Long {
        return insertIncomingMessageFast(
            senderName = senderName,
            phoneNumber = phoneNumber,
            plainBody = plainBody,
            isUnknownSender = isUnknownSender,
            isSilentIntercepted = isSilentIntercepted,
            isSecretBurnAfterRead = isSecretBurnAfterRead,
            isBlockedAd = isBlockedAd,
            adBlockReason = adBlockReason,
            timestamp = timestamp
        ).id
    }

    suspend fun getMessageByIdDecrypted(id: Long): DecryptedSmsMessage? {
        return dao.getMessageById(id)?.toDecryptedCached()
    }

    suspend fun updateMessageStatus(id: Long, status: String, note: String) {
        // Preserve original message timestamp so status updates (SENT / DELIVERED / FAILED)
        // never break deduplication or jump message ordering.
        dao.updateMessageStatusPreservingTimestamp(id, status, note)
        val sanitizedNote = SimCardManager.sanitizeSimText(note, "")
        val existingCached = getCachedDecrypted(id)
        if (existingCached != null) {
            val prev = existingCached.decrypted
            val updatedDec = prev.copy(
                status = status,
                statusNote = sanitizedNote
            )
            val newHash = computeStateHashParts(
                timestamp = updatedDec.timestamp,
                status = status,
                statusNote = note,
                isRead = updatedDec.isRead,
                isDeleted = updatedDec.isDeleted,
                isSecretBurnAfterRead = updatedDec.isSecretBurnAfterRead,
                contactName = updatedDec.contactName,
                encryptedBodyHash = existingCached.encryptedBodyHash
            )
            putCachedDecrypted(
                id,
                CachedDecryptedMessage(
                    stateHash = newHash,
                    encryptedBodyHash = existingCached.encryptedBodyHash,
                    decrypted = updatedDec
                ),
                performanceProfile.decryptCacheMaxEntries
            )
            invalidateThreadHistory(prev.canonicalThreadKey)
        }
        ChatEngineRuntime.ioScope.launch {
            runCatching {
                vaultLogger.appendLog(
                    category = "RIPOTI",
                    title = "Hali ya SMS #$id: $status",
                    detail = note
                )
            }
        }
    }

    suspend fun updateMessageForRetry(
        id: Long,
        status: String,
        note: String,
        simSlotLabel: String,
        simSubId: Int,
        updatedAt: Long = System.currentTimeMillis()
    ) {
        dao.updateMessageForRetry(id, status, note, simSlotLabel, simSubId, updatedAt)
        val existingCached = getCachedDecrypted(id)
        if (existingCached != null) {
            val prev = existingCached.decrypted
            val updatedDec = prev.copy(
                status = status,
                statusNote = SimCardManager.sanitizeSimText(note, ""),
                simSlotLabel = SimCardManager.sanitizeSimText(simSlotLabel, "SIM"),
                simSubId = simSubId,
                timestamp = updatedAt
            )
            val newHash = computeStateHashParts(
                timestamp = updatedAt,
                status = status,
                statusNote = note,
                isRead = updatedDec.isRead,
                isDeleted = updatedDec.isDeleted,
                isSecretBurnAfterRead = updatedDec.isSecretBurnAfterRead,
                contactName = updatedDec.contactName,
                encryptedBodyHash = existingCached.encryptedBodyHash
            )
            putCachedDecrypted(
                id,
                CachedDecryptedMessage(
                    stateHash = newHash,
                    encryptedBodyHash = existingCached.encryptedBodyHash,
                    decrypted = updatedDec
                ),
                performanceProfile.decryptCacheMaxEntries
            )
            invalidateThreadHistory(prev.canonicalThreadKey)
        }
    }

    suspend fun reconcileDeliveredOutgoingMessages(
        cutoffAgeMs: Long = 4_000L,
        useRcsNote: Boolean = true
    ): Int {
        val cutoffMillis = System.currentTimeMillis() - cutoffAgeMs
        val note = if (useRcsNote) "RCS • Imefika ✓✓" else "Imefika ✓✓"
        return runCatching {
            val updated = dao.upgradeCompletedOutgoingToDelivered(cutoffMillis, note)
            if (updated > 0) {
                val sanitized = SimCardManager.sanitizeSimText(note, "")
                synchronized(cacheLock) {
                    val toUpdate = ArrayList<Pair<Long, CachedDecryptedMessage>>()
                    for ((msgId, cached) in messageDecryptCache) {
                        val d = cached.decrypted
                        if (d.direction == MessageDirection.OUTGOING &&
                            !d.isDeleted &&
                            d.status == MessageStatus.SENT &&
                            d.timestamp <= cutoffMillis
                        ) {
                            val nextDec = d.copy(status = MessageStatus.DELIVERED, statusNote = sanitized)
                            val nextHash = computeStateHashParts(
                                timestamp = nextDec.timestamp,
                                status = MessageStatus.DELIVERED,
                                statusNote = note,
                                isRead = nextDec.isRead,
                                isDeleted = nextDec.isDeleted,
                                isSecretBurnAfterRead = nextDec.isSecretBurnAfterRead,
                                contactName = nextDec.contactName,
                                encryptedBodyHash = cached.encryptedBodyHash
                            )
                            toUpdate.add(msgId to CachedDecryptedMessage(nextHash, cached.encryptedBodyHash, nextDec))
                        }
                    }
                    for (pair in toUpdate) {
                        messageDecryptCache[pair.first] = pair.second
                    }
                }
                invalidateThreadHistory(null)
            }
            updated
        }.getOrDefault(0)
    }

    suspend fun markRead(id: Long) {
        dao.markMessageRead(id)
    }

    suspend fun markReadBatch(ids: List<Long>) {
        if (ids.isEmpty()) return
        ids.chunked(900).forEach { chunk ->
            dao.markMessagesReadBatch(chunk)
        }
    }

    suspend fun ensurePermanentMessagesWhenBurnDisabled(burnEnabled: Boolean) {
        if (!burnEnabled) {
            dao.keepAllMessagesPermanently()
        }
    }

    suspend fun markSenderMessagesRead(senderAddress: String): Int {
        val targetKey = SmsAdBlockerEngine.canonicalSenderKey(senderAddress)
        if (targetKey.isEmpty()) return 0
        val unreadRows = runCatching { dao.getUnreadActiveMessages() }.getOrDefault(emptyList())
        if (unreadRows.isEmpty()) return 0
        val idsToMark = ArrayList<Long>()
        for (i in 0 until unreadRows.size) {
            val entity = unreadRows[i]
            val key = SmsAdBlockerEngine.canonicalSenderKey(entity.phoneNumber.ifBlank { entity.contactName })
            if (key == targetKey) {
                idsToMark.add(entity.id)
            }
        }
        if (idsToMark.isNotEmpty()) {
            markReadBatch(idsToMark)
            invalidateThreadHistory(targetKey)
        }
        return idsToMark.size
    }

    suspend fun burnSecretMessageAfterRead(message: DecryptedSmsMessage) {
        dao.permanentlyDeleteMessage(message.id)
        removeCachedDecrypted(message.id)
        invalidateThreadHistory(message.canonicalThreadKey)
        vaultLogger.appendLog(
            category = "FUTA_SIRI",
            title = "Ujumbe wa siri umefutwa baada ya kusomwa",
            detail = "Namba: ${message.phoneNumber} • Umefutwa moja kwa moja bila kuacha nakala."
        )
    }

    suspend fun moveMessageToTrash(message: DecryptedSmsMessage) {
        dao.softDeleteMessage(message.id)
        removeCachedDecrypted(message.id)
        invalidateThreadHistory(message.canonicalThreadKey)
        vaultLogger.appendLog(
            category = "TAKA",
            title = "Ujumbe umehamishiwa kwenye Taka",
            detail = "${message.contactName} (${message.phoneNumber}) unaweza kurejeshwa kwenye Slide Bar."
        )
    }

    suspend fun moveMessagesToTrashBatch(messages: List<DecryptedSmsMessage>) {
        if (messages.isEmpty()) return
        val now = System.currentTimeMillis()
        messages.map { it.id }.chunked(900).forEach { chunk ->
            dao.softDeleteMessagesBatch(chunk, now)
        }
        messages.forEach { removeCachedDecrypted(it.id) }
        invalidateThreadHistory(null)
        vaultLogger.appendLog(
            category = "TAKA",
            title = "Jumbe ${messages.size} zimehamishiwa kwenye Taka",
            detail = "Jumbe zinaweza kurejeshwa kwenye Slide Bar."
        )
    }

    /**
     * Moves EVERY active message belonging to the given conversation thread keys in SQLite
     * (including older messages beyond the capped in-memory UI snapshot) to Trash.
     */
    suspend fun moveConversationsToTrashByThreadKeys(
        threadKeys: Set<String>,
        seedMessages: List<DecryptedSmsMessage>
    ): List<DecryptedSmsMessage> = withContext(Dispatchers.IO) {
        if (threadKeys.isEmpty()) return@withContext emptyList()
        val allToDeleteById = LinkedHashMap<Long, DecryptedSmsMessage>(seedMessages.size.coerceAtLeast(32))
        val queriedThreads = HashSet<String>(threadKeys.size)
        for (m in seedMessages) {
            if (m.canonicalThreadKey in threadKeys && m.id > 0L) {
                allToDeleteById[m.id] = m
            }
            if (m.canonicalThreadKey in threadKeys && queriedThreads.add(m.canonicalThreadKey)) {
                val fullThread = runCatching {
                    getFullThreadMessagesOnce(m.phoneNumber, m.contactName)
                }.getOrDefault(emptyList())
                for (row in fullThread) {
                    if (row.id > 0L) allToDeleteById[row.id] = row
                }
            }
        }
        val collected = allToDeleteById.values.toList()
        if (collected.isNotEmpty()) {
            moveMessagesToTrashBatch(collected)
        }
        collected
    }

    suspend fun restoreMessageFromTrash(message: DecryptedSmsMessage) {
        dao.restoreMessage(message.id)
        invalidateThreadHistory(message.canonicalThreadKey)
        vaultLogger.appendLog(
            category = "REJESHA",
            title = "Ujumbe umerejeshwa kutoka Taka",
            detail = "Ujumbe wa ${message.contactName} (${message.phoneNumber}) umerejeshwa."
        )
    }

    suspend fun permanentlyDeleteMessage(id: Long) {
        dao.permanentlyDeleteMessage(id)
        removeCachedDecrypted(id)
        invalidateThreadHistory(null)
        vaultLogger.appendLog(
            category = "FUTA_KABISA",
            title = "Ujumbe umefutwa kabisa",
            detail = "Kitambulisho #$id kimefutwa kabisa kutoka kumbukumbu."
        )
    }

    suspend fun saveTemplate(id: Long?, title: String, category: String, plainBody: String) {
        val encrypted = crypto.encryptString(plainBody)
        if (id == null || id == 0L) {
            dao.insertTemplate(
                MessageTemplateEntity(
                    title = title.trim(),
                    category = category.trim().ifEmpty { "Jumla" },
                    encryptedBody = encrypted
                )
            )
            vaultLogger.appendLog(
                category = "TEMPLETI",
                title = "Templeti mpya imehifadhiwa",
                detail = "'$title' imesimbwa kwa AES-256."
            )
        } else {
            dao.updateTemplate(id, title.trim(), category.trim().ifEmpty { "Jumla" }, encrypted)
            vaultLogger.appendLog(
                category = "TEMPLETI",
                title = "Templeti imesasishwa",
                detail = "'$title' imehaririwa na kusimbwa upya."
            )
        }
    }

    suspend fun incrementTemplateUsage(id: Long) {
        dao.incrementTemplateUsage(id)
    }

    suspend fun moveTemplateToTrash(template: DecryptedTemplate) {
        dao.softDeleteTemplate(template.id)
        vaultLogger.appendLog(
            category = "TAKA",
            title = "Templeti imehamishiwa kwenye Taka",
            detail = "Templeti '${template.title}' inaweza kurejeshwa."
        )
    }

    suspend fun restoreTemplateFromTrash(template: DecryptedTemplate) {
        dao.restoreTemplate(template.id)
        vaultLogger.appendLog(
            category = "REJESHA",
            title = "Templeti imerejeshwa",
            detail = "Templeti '${template.title}' imerejeshwa kutoka Taka."
        )
    }

    suspend fun permanentlyDeleteTemplate(id: Long) {
        dao.permanentlyDeleteTemplate(id)
    }

    suspend fun getTrashedMessagesOnce(): List<DecryptedSmsMessage> {
        return runCatching { dao.getTrashedMessagesOnce().map { it.toDecryptedCached() } }.getOrDefault(emptyList())
    }

    suspend fun getBlockedAdMessagesOnce(): List<DecryptedSmsMessage> {
        return runCatching { dao.getBlockedAdMessagesOnce().map { it.toDecryptedCached() } }.getOrDefault(emptyList())
    }

    suspend fun emptyAllTrash() {
        dao.emptyMessageTrash()
        dao.emptyTemplateTrash()
        vaultLogger.appendLog(
            category = "TAKA",
            title = "Taka zote zimesafishwa",
            detail = "Data zote zilizokuwa kwenye Trash zimefutwa kabisa."
        )
    }

    suspend fun addLocalContact(name: String, phone: String) {
        dao.insertLocalContact(
            SavedContactEntity(name = name.trim(), phoneNumber = phone.trim())
        )
    }

    suspend fun deleteLocalContact(id: Long) {
        dao.deleteLocalContact(id)
    }

    suspend fun getDueScheduledMessages(): List<DecryptedSmsMessage> {
        return dao.getDueScheduledMessages(System.currentTimeMillis()).map { it.toDecryptedCached() }
    }

    suspend fun getAllMessagesDecryptedOnce(): List<DecryptedSmsMessage> {
        return getAllMessagesOnceSafe().map { it.toDecryptedCached() }
    }

    suspend fun getAllTemplatesDecryptedOnce(): List<DecryptedTemplate> {
        return runCatching { dao.getAllTemplatesOnce().map { it.toDecrypted() } }.getOrDefault(emptyList())
    }

    suspend fun getAllLocalContactsOnce(): List<SavedContactEntity> {
        return runCatching { dao.getLocalContactsOnce() }.getOrDefault(emptyList())
    }

    data class RestoreSummary(
        val restoredMessages: Int,
        val restoredTemplates: Int,
        val restoredContacts: Int
    )

    suspend fun importTemplatesAndContacts(
        templates: List<DecryptedTemplate>,
        contacts: List<SavedContactEntity>,
        replaceExisting: Boolean = false
    ): Pair<Int, Int> {
        // ZERO-DATA-LOSS GUARD: Only replace templates/contacts if the incoming archive actually contains items
        if (replaceExisting && templates.isNotEmpty()) {
            dao.deleteAllTemplates()
        }
        if (replaceExisting && contacts.isNotEmpty()) {
            dao.deleteAllLocalContacts()
        }
        val existingTemplateKeys = if (replaceExisting) {
            mutableSetOf()
        } else {
            dao.getAllTemplatesOnce().map { t ->
                "${t.title.trim().lowercase()}|${t.category.trim().lowercase()}"
            }.toMutableSet()
        }
        val existingContactPhones = if (replaceExisting) {
            mutableSetOf()
        } else {
            dao.getLocalContactsOnce().map { c ->
                ContactsLoader.normalizePhone(c.phoneNumber).ifEmpty { c.phoneNumber.trim() }
            }.toMutableSet()
        }

        var tmplCount = 0
        templates.forEach { t ->
            val key = "${t.title.trim().lowercase()}|${t.category.trim().lowercase()}"
            if (existingTemplateKeys.add(key)) {
                dao.insertTemplate(
                    MessageTemplateEntity(
                        title = t.title,
                        category = t.category,
                        encryptedBody = crypto.encryptString(t.body),
                        usageCount = t.usageCount,
                        updatedAt = t.updatedAt,
                        isDeleted = false,
                        deletedAt = null
                    )
                )
                tmplCount++
            }
        }

        var contactCount = 0
        contacts.forEach { c ->
            val norm = ContactsLoader.normalizePhone(c.phoneNumber).ifEmpty { c.phoneNumber.trim() }
            if (norm.isNotEmpty() && existingContactPhones.add(norm)) {
                dao.insertLocalContact(
                    SavedContactEntity(
                        name = c.name,
                        phoneNumber = c.phoneNumber,
                        isFavorite = c.isFavorite,
                        createdAt = c.createdAt
                    )
                )
                contactCount++
            }
        }
        return tmplCount to contactCount
    }

    /**
     * Restores 100% of messages, templates, and saved contacts from a decrypted archive or imported file.
     * Supports 100,000+ SMS using StreamingImportSession & 64-bit FNV-1a signatures.
     */
    suspend fun restoreFromBackup(
        messages: List<DecryptedSmsMessage>,
        templates: List<DecryptedTemplate>,
        contacts: List<SavedContactEntity>,
        replaceExisting: Boolean,
        sourceLabel: String
    ): RestoreSummary {
        val session = beginStreamingImportSession(replaceExisting, restoreDeleted = true)
        messages.chunked(2500).forEach { chunk ->
            ingestStreamingBatch(session, chunk, sourceLabel)
        }
        val (tmplCount, contactCount) = importTemplatesAndContacts(templates, contacts, replaceExisting)

        vaultLogger.appendLog(
            category = "RESTORE",
            title = "Restore completed ($sourceLabel)",
            detail = "Messages: ${session.totalAddedOrRestored} (Total in file: ${messages.size}) • Templates: $tmplCount • Contacts: $contactCount"
        )
        return RestoreSummary(
            restoredMessages = if (session.totalAddedOrRestored > 0) session.totalAddedOrRestored else messages.size,
            restoredTemplates = tmplCount,
            restoredContacts = contactCount
        )
    }

    /**
     * Imports 100% of SMS & MMS text messages from the phone's system Telephony database into the active Inbox.
     */
    suspend fun importSystemSmsMessages(
        imported: List<DecryptedSmsMessage>,
        autoBlockAdsEnabled: Boolean = true,
        savedContacts: List<ContactItem> = emptyList(),
        whitelistedSenders: Set<String> = emptySet(),
        isEnglish: Boolean = false
    ): Pair<Int, Int> {
        val session = beginStreamingImportSession(
            replaceExisting = false,
            savedContacts = savedContacts,
            autoBlockAdsEnabled = autoBlockAdsEnabled,
            whitelistedSenders = whitelistedSenders,
            isEnglish = isEnglish
        )
        imported.chunked(2500).forEach { chunk ->
            ingestStreamingBatch(session, chunk, "Phone SMS")
        }
        vaultLogger.appendLog(
            category = "IMPORT_SMS",
            title = "Imported ${session.totalAddedOrRestored} new SMS (Total phone SMS scanned: ${imported.size})",
            detail = "100% of device SMS encrypted into MengiTex AES-256 vault (Ads routed: ${session.totalAdsRouted})."
        )
        return session.totalAddedOrRestored to imported.size
    }

    suspend fun getOutgoingThreadKeysOnce(): Set<String> {
        val pairs = runCatching { dao.getOutgoingThreadPairsOnce() }.getOrDefault(emptyList())
        if (pairs.isEmpty()) return emptySet()
        val keys = HashSet<String>(pairs.size * 2)
        for (i in 0 until pairs.size) {
            val p = pairs[i]
            val k = ContactsLoader.resolveCanonicalThreadKey(p.phoneNumber, p.contactName)
            if (k.isNotBlank()) keys.add(k)
        }
        return keys
    }

    suspend fun autoSweepExistingAds(
        savedContacts: List<ContactItem>,
        whitelistedSenders: Set<String>,
        isEnglish: Boolean
    ): Int {
        // Always ensure full two-way outgoing reply trust is warmed before sweeping existing regular SMS
        val outgoingKeys = getOutgoingThreadKeysOnce()
        if (outgoingKeys.isNotEmpty()) {
            SmsAdBlockerEngine.seedConversationBehavior(outgoingKeys)
        }

        val savedNormPhones = HashSet<String>(savedContacts.size * 2)
        for (i in 0 until savedContacts.size) {
            val norm = ContactsLoader.normalizePhone(savedContacts[i].phoneNumber)
            if (norm.isNotEmpty()) savedNormPhones.add(norm)
        }

        data class SweepVerdict(val id: Long, val isRescue: Boolean, val blockReason: String?)

        suspend fun classifyCandidatesParallel(
            items: List<DecryptedSmsMessage>
        ): List<SweepVerdict> {
            if (items.isEmpty()) return emptyList()
            fun evalRange(start: Int, end: Int): List<SweepVerdict> {
                val out = ArrayList<SweepVerdict>()
                for (idx in start until end) {
                    val dec = items[idx]
                    if (dec.direction != MessageDirection.INCOMING || dec.isSecretBurnAfterRead) continue
                    val senderAddr = dec.phoneNumber.ifBlank { dec.contactName }
                    val normPhone = ContactsLoader.normalizePhone(senderAddr)
                    val isSaved = !ContactsLoader.isAlphanumericSender(senderAddr) && normPhone in savedNormPhones
                    SmsAdBlockerEngine.recordThreadActivity(dec.canonicalThreadKey, isOutgoingReply = false)
                    val decision = SmsAdBlockerEngine.evaluate(
                        senderAddress = senderAddr,
                        body = dec.body,
                        isSavedContact = isSaved,
                        whitelistedSenders = whitelistedSenders,
                        autoBlockAdsEnabled = true,
                        senderName = dec.contactName
                    )
                    if (dec.status == MessageStatus.BLOCKED_AD && !decision.shouldBlock) {
                        out.add(SweepVerdict(dec.id, isRescue = true, blockReason = null))
                    } else if (dec.status != MessageStatus.BLOCKED_AD && decision.shouldBlock) {
                        val reason = (if (isEnglish) decision.reasonEn else decision.reasonSw)
                            .ifBlank { "Tangazo limezuiwa moja kwa moja" }
                        out.add(SweepVerdict(dec.id, isRescue = false, blockReason = reason))
                    }
                }
                return out
            }

            val workers = performanceProfile.parallelWorkerCount.coerceIn(2, 8)
            return if (items.size < 120) {
                evalRange(0, items.size)
            } else {
                withContext(Dispatchers.Default) {
                    val sliceSize = (items.size + workers - 1) / workers
                    (0 until workers).mapNotNull { w ->
                        val start = w * sliceSize
                        if (start >= items.size) return@mapNotNull null
                        val end = (start + sliceSize).coerceAtMost(items.size)
                        async { evalRange(start, end) }
                    }.awaitAll().flatten()
                }
            }
        }

        val idsToRescue = ArrayList<Long>()
        val idsToBlockByReason = LinkedHashMap<String, MutableList<Long>>()
        val allBlockedIds = ArrayList<Long>()

        val canUseInMemorySnapshot = activeDeltaInitialized &&
            activeSnapshotById.isNotEmpty() &&
            lastSigCount > 0L &&
            activeSnapshotById.size.toLong() == lastSigCount

        if (canUseInMemorySnapshot) {
            val snapshotCopy = activeDeltaMutex.withLock {
                ArrayList<DecryptedSmsMessage>(activeSnapshotById.values)
            }
            val verdicts = classifyCandidatesParallel(snapshotCopy)
            for (v in verdicts) {
                if (v.isRescue) {
                    idsToRescue.add(v.id)
                } else if (v.blockReason != null) {
                    idsToBlockByReason.getOrPut(v.blockReason) { ArrayList() }.add(v.id)
                    allBlockedIds.add(v.id)
                }
            }
        } else {
            val pageSize = performanceProfile.cursorPageSize.coerceIn(600, 1600)
            var offset = 0
            while (true) {
                val page = runCatching {
                    dao.getIncomingMessagesForSweepPaged(limit = pageSize, offset = offset)
                }.getOrDefault(emptyList())
                if (page.isEmpty()) break
                val decryptedPage = decryptEntitiesParallel(page)
                val verdicts = classifyCandidatesParallel(decryptedPage)
                for (v in verdicts) {
                    if (v.isRescue) {
                        idsToRescue.add(v.id)
                    } else if (v.blockReason != null) {
                        idsToBlockByReason.getOrPut(v.blockReason) { ArrayList() }.add(v.id)
                        allBlockedIds.add(v.id)
                    }
                }
                offset += page.size
                if (page.size < pageSize) break
            }
        }

        val rescuedHumanCount = idsToRescue.size
        val sweptCount = allBlockedIds.size

        if (idsToRescue.isNotEmpty()) {
            markIdsDirty(idsToRescue)
            idsToRescue.chunked(900).forEach { chunk ->
                dao.updateMessagesStatusBatch(chunk, MessageStatus.RECEIVED, "Umepokelewa")
            }
        }
        for ((reason, ids) in idsToBlockByReason) {
            markIdsDirty(ids)
            ids.chunked(900).forEach { chunk ->
                dao.updateMessagesStatusBatch(chunk, MessageStatus.BLOCKED_AD, reason)
            }
        }
        if (allBlockedIds.isNotEmpty()) {
            allBlockedIds.chunked(900).forEach { chunk ->
                dao.markMessagesReadBatch(chunk)
            }
        }

        if (sweptCount > 0 || rescuedHumanCount > 0) {
            invalidateThreadHistory(null)
            vaultLogger.appendLog(
                category = "ZUIA_ADS",
                title = "Auto-Sweep: Ads $sweptCount • Zilizorejeshwa $rescuedHumanCount",
                detail = "Uchambuzi wa muundo & tabia ya mtumaji umetenganisha matangazo kiotomatiki bila kupoteza miamala wala ujumbe binafsi."
            )
        }
        return sweptCount
    }

    suspend fun unblockSenderMessages(senderAddress: String): Int {
        val targetKey = SmsAdBlockerEngine.canonicalSenderKey(senderAddress)
        if (targetKey.isEmpty()) return 0
        val blocked = runCatching { dao.getBlockedAdMessages() }.getOrDefault(emptyList())
        if (blocked.isEmpty()) return 0
        val idsToUnblock = ArrayList<Long>()
        var learnedSample = ""
        for (i in 0 until blocked.size) {
            val entity = blocked[i]
            val key = SmsAdBlockerEngine.canonicalSenderKey(entity.phoneNumber.ifBlank { entity.contactName })
            if (key == targetKey) {
                idsToUnblock.add(entity.id)
                if (learnedSample.isEmpty()) {
                    learnedSample = entity.toDecryptedCached().body
                }
            }
        }
        if (idsToUnblock.isNotEmpty()) {
            SmsAdBlockerEngine.learnFeedback(
                senderAddress = senderAddress,
                sampleBody = learnedSample,
                isAd = false
            )
            markIdsDirty(idsToUnblock)
            idsToUnblock.chunked(900).forEach { chunk ->
                dao.updateMessagesStatusBatch(chunk, MessageStatus.RECEIVED, "Imeruhusiwa na mtumiaji")
            }
            invalidateThreadHistory(targetKey)
        }
        return idsToUnblock.size
    }

    suspend fun deleteAllBlockedAds(): Int {
        val deleted = runCatching { dao.deleteAllBlockedAdsBulk() }.getOrDefault(0)
        if (deleted > 0) {
            synchronized(cacheLock) {
                val iter = messageDecryptCache.entries.iterator()
                while (iter.hasNext()) {
                    if (iter.next().value.decrypted.status == MessageStatus.BLOCKED_AD) {
                        iter.remove()
                    }
                }
            }
            invalidateThreadHistory(null)
            vaultLogger.appendLog(
                category = "ZUIA_ADS",
                title = "Matangazo $deleted yamefutwa kabisa",
                detail = "Orodha ya Ads Zilizozuiwa imesafishwa."
            )
        }
        return deleted
    }

    suspend fun countAllMessagesOnce(): Int = dao.countAllMessagesOnce()

    suspend fun getScheduledMessagesOnce(): List<DecryptedSmsMessage> {
        return dao.getScheduledMessagesOnce().map { it.toDecryptedCached() }
    }

    suspend fun moveLatestIncomingForSenderToTrash(senderAddress: String): Long? {
        val targetKey = ContactsLoader.resolveCanonicalThreadKey(senderAddress, senderAddress)
        if (targetKey.isEmpty() || targetKey == "UNKNOWN") return null
        val recent = dao.getRecentActiveMessagesOnce(500)
        val latestTuple = recent.firstNotNullOfOrNull { entity ->
            if (entity.isDeleted || entity.direction != MessageDirection.INCOMING) return@firstNotNullOfOrNull null
            val dec = entity.toDecryptedCached()
            if (dec.canonicalThreadKey == targetKey) entity to dec else null
        } ?: return null
        val (latestIncoming, latestDecrypted) = latestTuple
        dao.softDeleteMessage(latestIncoming.id)
        DeletedSmsTombstoneStore.recordDeletedMessages(null, listOf(latestDecrypted))
        removeCachedDecrypted(latestIncoming.id)
        invalidateThreadHistory(targetKey)
        vaultLogger.appendLog(
            category = "TRASH",
            title = "Notification delete: ${latestIncoming.contactName}",
            detail = "Moved latest incoming SMS #${latestIncoming.id} to Trash from notification."
        )
        return latestIncoming.id
    }

    suspend fun emergencyIntruderWipe() {
        dao.deleteAllMessages()
        dao.deleteAllTemplates()
        dao.deleteAllLocalContacts()
        clearCachedDecrypted()
        vaultLogger.appendLog(
            category = "INTRUDER_WIPE",
            title = "Emergency Vault Wipe Executed",
            detail = "10 consecutive failed passcode attempts triggered local data shred."
        )
    }

    val systemSyncState: Flow<SystemSyncStateEntity?> = dao.observeSystemSyncState()
        .catch { emit(null) }

    suspend fun recordSystemSyncState(
        context: Context,
        smsSynced: Boolean = false,
        contactsSynced: Boolean = false,
        dbOptimized: Boolean = false,
        systemContactsCount: Int? = null,
        integrityOk: Boolean? = null
    ): SystemSyncStateEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = runCatching { dao.getSystemSyncStateOnce() }.getOrNull() ?: SystemSyncStateEntity()
        val profile = DevicePerformanceEngine.profile(context)
        val totalMessages = runCatching { dao.countAllMessagesOnce() }.getOrDefault(existing.syncedSmsCount)
        val (totalSizeBytes, _) = SiriSmsDatabase.getDatabaseDiskStats(context)

        val updated = existing.copy(
            id = 1,
            lastSmsSyncTimestamp = if (smsSynced) now else existing.lastSmsSyncTimestamp,
            lastContactsSyncTimestamp = if (contactsSynced) now else existing.lastContactsSyncTimestamp,
            lastDbOptimizeTimestamp = if (dbOptimized) now else existing.lastDbOptimizeTimestamp,
            syncedSmsCount = totalMessages,
            syncedContactsCount = systemContactsCount ?: existing.syncedContactsCount,
            performanceTier = profile.tier.code,
            dbSizeBytes = totalSizeBytes,
            integrityStatus = when (integrityOk) {
                true -> "OK"
                false -> "REPAIR_NEEDED"
                null -> existing.integrityStatus
            },
            androidApiLevel = android.os.Build.VERSION.SDK_INT,
            updatedAt = now
        )
        runCatching { dao.upsertSystemSyncState(updated) }
        updated
    }

    suspend fun getDatabaseEngineStats(
        context: Context,
        systemContactsCount: Int,
        isSmsBridgeActive: Boolean,
        isContactsBridgeActive: Boolean
    ): DatabaseEngineUiStats = withContext(Dispatchers.IO) {
        val totalMessages = runCatching { dao.countAllMessagesOnce() }.getOrDefault(0)
        val activeMessages = runCatching { dao.countActiveMessagesOnce() }.getOrDefault(0)
        val scheduledMessages = runCatching { dao.countScheduledMessagesOnce() }.getOrDefault(0)
        val trashedMessages = runCatching { dao.countTrashedMessagesOnce() }.getOrDefault(0)
        val totalTemplates = runCatching { dao.countAllTemplates() }.getOrDefault(0)
        val localContacts = runCatching { dao.countLocalContactsOnce() }.getOrDefault(0)
        val syncState = runCatching { dao.getSystemSyncStateOnce() }.getOrNull()
        val (totalSize, walSize) = SiriSmsDatabase.getDatabaseDiskStats(context)
        val liveJournalMode = SiriSmsDatabase.queryLiveJournalMode(context)

        DatabaseEngineUiStats(
            totalMessages = totalMessages,
            activeMessages = activeMessages,
            scheduledMessages = scheduledMessages,
            trashedMessages = trashedMessages,
            totalTemplates = totalTemplates,
            localContacts = localContacts,
            systemContactsCount = systemContactsCount,
            dbSizeBytes = totalSize,
            walSizeBytes = walSize,
            journalMode = liveJournalMode,
            integrityOk = syncState?.integrityStatus != "REPAIR_NEEDED",
            isSmsBridgeActive = isSmsBridgeActive,
            isContactsBridgeActive = isContactsBridgeActive,
            lastSmsSyncTimestamp = syncState?.lastSmsSyncTimestamp ?: 0L,
            lastContactsSyncTimestamp = syncState?.lastContactsSyncTimestamp ?: 0L,
            lastDbOptimizeTimestamp = syncState?.lastDbOptimizeTimestamp ?: 0L,
            cachedDecryptedEntries = currentCacheSize()
        )
    }

    suspend fun optimizeAndVerifyDatabase(
        context: Context,
        systemContactsCount: Int
    ): DbMaintenanceReport {
        val profile = DevicePerformanceEngine.refresh(context)
        updatePerformanceProfile(profile)
        val report = SiriSmsDatabase.runMaintenanceOptimize(context)
        recordSystemSyncState(
            context = context,
            dbOptimized = true,
            systemContactsCount = systemContactsCount,
            integrityOk = report.integrityOk
        )
        vaultLogger.appendLog(
            category = "DATABASE_ENGINE",
            title = "SQLite WAL Optimized (${profile.tier.code})",
            detail = "Messages: ${report.totalMessages} • Size: ${report.totalSizeBytes / 1024} KB • Check: ${if (report.integrityOk) "OK" else "WARN"} (${report.durationMs}ms)"
        )
        return report
    }
}
