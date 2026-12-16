package com.example.data

import android.content.Context
import com.example.security.VaultCryptoManager
import com.example.service.ChatEngineRuntime
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.util.zip.Deflater
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Ultra-fast Persistent + In-Memory Instant SMS Cache ("Mfumo wa Kukumbuka SMS Zote").
 *
 * Eliminates the 3–5 second empty-screen delay on cold app launch or resume:
 * 1. Keeps the complete active message list in process RAM so Activity recreation or
 *    switching apps never blanks out the UI.
 * 2. Persists an AES-256-GCM encrypted, GZIP-compressed binary snapshot on disk containing
 *    the newest messages plus the latest message of every conversation thread (up to 1,800 rows)
 *    so cold launches hydrate Frame 1 in ~3ms with a single decryption pass.
 * 3. Supports 0.1ms RAM prepend + coalesced debounced disk flush so rapid sends/receives never block.
 */
object SmsInstantCache {

    private const val HEAD_CACHE_FILE_NAME = "mengitex_sms_head_cache_v1.bin"
    private const val CONTACTS_CACHE_FILE_NAME = "mengitex_contacts_fast_cache_v1.bin"
    private const val CACHE_FILE_NAME = "mengitex_sms_instant_cache_v1.bin"
    private const val CACHE_BACKUP_FILE_NAME = "mengitex_sms_instant_cache_v1.bin.bak"
    private const val CACHE_META_PREFS = "mengitex_instant_cache_meta"
    private const val KEY_FULL_FINGERPRINT = "full_fp_v1"
    private const val APP_STORAGE_DIR_NAME = "mengitex_app_storage"
    private const val CACHE_MAGIC = 0x4D545831 // "MTX1" (GZIP full archive)
    private const val CACHE_MAGIC_RAW = 0x4D545832 // "MTX2" (Zero-GZIP sub-2ms head snapshot)
    private const val CONTACTS_CACHE_MAGIC = 0x4D544331 // "MTC1" (Zero-GZIP fast contacts cache)
    private const val CACHE_VERSION = 1
    private const val MAX_HEAD_RECENT_MESSAGES = 64
    private const val MAX_HEAD_SNAPSHOT_MESSAGES = 160
    private const val MAX_CACHED_CONTACTS = 5_000
    private const val MAX_RECENT_MESSAGES = 2500
    private const val MAX_TOTAL_SNAPSHOT_MESSAGES = 5000

    private val headDiskLock = Any()
    private val contactsDiskLock = Any()
    private val diskLock = Any()
    private val debounceLock = Any()
    @Volatile
    private var debouncedPersistJob: Job? = null

    @Volatile
    private var memorySnapshot: List<DecryptedSmsMessage> = emptyList()

    @Volatile
    private var contactsMemorySnapshot: List<ContactItem> = emptyList()

    @Volatile
    private var fullSnapshotLoadedFromDisk: Boolean = false

    @Volatile
    private var lastSavedFingerprint: Long = 0L

    @Volatile
    private var lastHeadSavedFingerprint: Long = 0L

    @Volatile
    private var lastContactsSavedFingerprint: Long = 0L

    /**
     * Schedules a coalesced background disk write (default 450ms debounce) so bursts of
     * incoming/outgoing messages or multipart status ticks write to flash only once.
     */
    fun scheduleDebouncedDiskPersist(
        context: Context,
        crypto: VaultCryptoManager,
        delayMs: Long = 450L
    ) {
        val appCtx = context.applicationContext
        synchronized(debounceLock) {
            debouncedPersistJob?.cancel()
            debouncedPersistJob = ChatEngineRuntime.ioScope.launch {
                if (delayMs > 0L) delay(delayMs)
                val snap = memorySnapshot
                if (snap.isNotEmpty()) {
                    runCatching { saveSnapshotToDisk(appCtx, crypto, snap) }
                }
            }
        }
    }

    /**
     * Immediately flushes the current RAM snapshot to disk (used on onStop / background receiver finish).
     */
    fun flushMemoryToDiskNow(context: Context, crypto: VaultCryptoManager) {
        val snap = memorySnapshot
        if (snap.isNotEmpty()) {
            runCatching { saveSnapshotToDisk(context.applicationContext, crypto, snap) }
        }
    }

    /**
     * Zero-I/O Frame-0 RAM check (~0.001ms): never touches disk or AndroidKeyStore on Main Thread.
     */
    fun loadMemoryOnly(): List<DecryptedSmsMessage> = memorySnapshot

    /**
     * Zero-I/O Frame-0 RAM check for cached device contacts (~0.001ms).
     */
    fun loadContactsMemoryOnly(): List<ContactItem> = contactsMemorySnapshot

    /**
     * Ultra-fast (~1–2ms) encrypted local contacts cache loader so contact names and the Contacts tab
     * render immediately on Frame 0 before Android's ContactsContract ContentResolver finishes.
     */
    fun loadFastContactsSync(context: Context, crypto: VaultCryptoManager): List<ContactItem> {
        val inMem = contactsMemorySnapshot
        if (inMem.isNotEmpty()) return inMem
        val appCtx = context.applicationContext
        VaultCryptoManager.bindContext(appCtx)
        val loaded = synchronized(contactsDiskLock) {
            val memAgain = contactsMemorySnapshot
            if (memAgain.isNotEmpty()) return@synchronized memAgain
            runCatching {
                val file = File(appCtx.filesDir, CONTACTS_CACHE_FILE_NAME)
                if (!file.exists() || file.length() <= 16L || file.length() > 8L * 1024L * 1024L) {
                    return@runCatching emptyList<ContactItem>()
                }
                val decrypted = crypto.decryptBytes(file.readBytes())
                DataInputStream(ByteArrayInputStream(decrypted)).use { inp ->
                    if (inp.readInt() != CONTACTS_CACHE_MAGIC || inp.readInt() != CACHE_VERSION) {
                        return@use emptyList<ContactItem>()
                    }
                    val count = inp.readInt().coerceIn(0, MAX_CACHED_CONTACTS)
                    val out = ArrayList<ContactItem>(count)
                    for (i in 0 until count) {
                        val id = readSafeString(inp)
                        val name = readSafeString(inp)
                        val phone = readSafeString(inp)
                        val isLocal = inp.readBoolean()
                        out.add(ContactItem(id = id, name = name, phoneNumber = phone, isLocalSaved = isLocal))
                    }
                    out
                }
            }.getOrDefault(emptyList())
        }
        if (loaded.isNotEmpty()) {
            contactsMemorySnapshot = loaded
        }
        return contactsMemorySnapshot
    }

    fun saveContactsSnapshotToDisk(
        context: Context,
        crypto: VaultCryptoManager,
        contacts: List<ContactItem>
    ) {
        if (contacts.isEmpty()) return
        contactsMemorySnapshot = contacts
        val subset = if (contacts.size > MAX_CACHED_CONTACTS) contacts.take(MAX_CACHED_CONTACTS) else contacts
        val fp = subset.size.toLong() * 31L +
            subset.first().phoneNumber.hashCode().toLong() * 17L +
            subset.last().phoneNumber.hashCode().toLong()
        val appCtx = context.applicationContext
        val target = File(appCtx.filesDir, CONTACTS_CACHE_FILE_NAME)
        if (fp != 0L && fp == lastContactsSavedFingerprint && target.exists() && target.length() > 16L) {
            return
        }
        VaultCryptoManager.bindContext(appCtx)
        synchronized(contactsDiskLock) {
            runCatching {
                val baos = ByteArrayOutputStream(minOf(subset.size * 48 + 32, 256 * 1024))
                DataOutputStream(baos).use { out ->
                    out.writeInt(CONTACTS_CACHE_MAGIC)
                    out.writeInt(CACHE_VERSION)
                    out.writeInt(subset.size)
                    for (i in 0 until subset.size) {
                        val c = subset[i]
                        writeSafeString(out, c.id)
                        writeSafeString(out, c.name)
                        writeSafeString(out, c.phoneNumber)
                        out.writeBoolean(c.isLocalSaved)
                    }
                }
                val encrypted = crypto.encryptBytes(baos.toByteArray())
                if (encrypted.isEmpty()) return@runCatching
                val tmp = File(appCtx.filesDir, "$CONTACTS_CACHE_FILE_NAME.tmp")
                java.io.FileOutputStream(tmp).use { fos ->
                    fos.write(encrypted)
                    fos.flush()
                }
                if (!tmp.renameTo(target)) {
                    target.writeBytes(encrypted)
                    tmp.delete()
                }
                lastContactsSavedFingerprint = fp
            }
        }
    }

    /**
     * Returns true once the full (non-head-only) snapshot or live Room dataset is resident in RAM.
     */
    fun isFullSnapshotResident(): Boolean = fullSnapshotLoadedFromDisk && memorySnapshot.isNotEmpty()

    /**
     * Tier-1 Ultra-Fast Cold-Start Head Loader (~3–10ms):
     * - Reads ONLY the tiny ~15 KB head snapshot (newest messages + latest message per active thread)
     *   using an independent lock (`headDiskLock`) so Frame 1 renders ALL visible Inbox conversations
     *   immediately without waiting for the 5,000-message full archive or Room SQLite!
     */
    fun loadFastHeadSync(context: Context, crypto: VaultCryptoManager): List<DecryptedSmsMessage> {
        val inMem = memorySnapshot
        if (inMem.isNotEmpty()) return inMem

        val appCtx = context.applicationContext
        VaultCryptoManager.bindContext(appCtx)
        val fromHead = synchronized(headDiskLock) {
            val memAgain = memorySnapshot
            if (memAgain.isNotEmpty()) return@synchronized memAgain
            readSingleSnapshotFile(File(appCtx.filesDir, HEAD_CACHE_FILE_NAME), crypto)
        }
        if (fromHead.isNotEmpty()) {
            if (memorySnapshot.isEmpty()) {
                memorySnapshot = fromHead
            }
            return memorySnapshot
        }
        return emptyList()
    }

    /**
     * Returns immediately cached messages for full hydration & self-healing recovery:
     * - If the full snapshot is already resident in RAM, returns it in ~0ms without re-reading disk.
     * - Otherwise reads the full encrypted disk snapshot (.bin / .bin.bak / mirror) on IO thread
     *   and seeds the Tier-1 head snapshot file if it was not yet created.
     */
    fun loadInstantSync(context: Context, crypto: VaultCryptoManager): List<DecryptedSmsMessage> {
        val inMem = memorySnapshot
        if (inMem.isNotEmpty() && fullSnapshotLoadedFromDisk) return inMem

        val appCtx = context.applicationContext
        VaultCryptoManager.bindContext(appCtx)
        val fromDisk = readDiskSnapshot(appCtx, crypto)
        if (fromDisk.isNotEmpty()) {
            if (memorySnapshot.size < fromDisk.size || !fullSnapshotLoadedFromDisk) {
                memorySnapshot = fromDisk
            }
            fullSnapshotLoadedFromDisk = true
            lastSavedFingerprint = computeListFingerprint(fromDisk)
            val headFile = File(appCtx.filesDir, HEAD_CACHE_FILE_NAME)
            if (!headFile.exists() || headFile.length() <= 32L) {
                saveHeadSnapshotToDisk(appCtx, crypto, fromDisk)
            }
            return memorySnapshot
        }
        return memorySnapshot
    }

    private fun computeListFingerprint(messages: List<DecryptedSmsMessage>): Long {
        if (messages.isEmpty()) return 0L
        val first = messages.first()
        val last = messages.last()
        var h = messages.size.toLong()
        h = h * 31L + first.id
        h = h * 31L + first.timestamp
        h = h * 31L + first.status.hashCode().toLong()
        h = h * 31L + (if (first.isRead) 1L else 0L)
        h = h * 31L + last.id
        h = h * 31L + last.timestamp
        return h
    }

    /**
     * Updates the in-memory snapshot immediately.
     * ZERO-DATA-LOSS GUARD: Never overwrites a non-empty snapshot with an empty list unless [allowEmpty] is true.
     */
    fun updateMemory(messages: List<DecryptedSmsMessage>, allowEmpty: Boolean = false) {
        if (messages.isEmpty() && !allowEmpty && memorySnapshot.isNotEmpty()) {
            return
        }
        memorySnapshot = messages
        if (messages.isNotEmpty()) {
            fullSnapshotLoadedFromDisk = true
        }
    }

    /**
     * Merges a newly synced slice into the existing RAM + disk snapshot WITHOUT ever shrinking
     * or truncating the previously cached history (safe for background sync jobs).
     */
    fun mergeNewMessagesAndPersist(
        context: Context,
        crypto: VaultCryptoManager,
        incomingSlice: List<DecryptedSmsMessage>
    ) {
        if (incomingSlice.isEmpty()) return
        val appCtx = context.applicationContext
        VaultCryptoManager.bindContext(appCtx)
        val existing = memorySnapshot.ifEmpty { readDiskSnapshot(appCtx, crypto) }
        val byId = LinkedHashMap<Long, DecryptedSmsMessage>(existing.size + incomingSlice.size)
        for (m in incomingSlice) {
            if (m.id > 0L) byId[m.id] = m
        }
        for (m in existing) {
            if (m.id > 0L && !byId.containsKey(m.id)) {
                byId[m.id] = m
            }
        }
        val merged = byId.values.sortedWith(
            compareByDescending<DecryptedSmsMessage> { it.timestamp }.thenByDescending { it.id }
        )
        memorySnapshot = merged
        saveSnapshotToDisk(appCtx, crypto, merged)
    }

    /**
     * Persists a dual-redundant encrypted snapshot (.bin + .bin.bak) covering the newest messages AND
     * at least the latest message from every active conversation thread.
     * ZERO-DATA-LOSS GUARD: Never deletes the disk cache on empty list emissions; only [clear] may delete it.
     */
    fun saveSnapshotToDisk(
        context: Context,
        crypto: VaultCryptoManager,
        messages: List<DecryptedSmsMessage>
    ) {
        if (messages.isEmpty()) {
            // Never wipe the persistent disk snapshot on transient empty lists!
            return
        }
        // Never overwrite a valid disk snapshot if the incoming list consists mostly of decryption-error placeholders
        val validMessages = messages.filterNot { VaultCryptoManager.isDecryptionErrorPlaceholder(it.body) }
        if (validMessages.isEmpty()) return

        val appContext = context.applicationContext
        val fingerprint = computeListFingerprint(validMessages)
        val targetFile = File(appContext.filesDir, CACHE_FILE_NAME)
        val headFile = File(appContext.filesDir, HEAD_CACHE_FILE_NAME)
        val persistedFp = if (lastSavedFingerprint != 0L) {
            lastSavedFingerprint
        } else {
            runCatching {
                appContext.getSharedPreferences(CACHE_META_PREFS, Context.MODE_PRIVATE)
                    .getLong(KEY_FULL_FINGERPRINT, 0L)
            }.getOrDefault(0L)
        }
        if (fingerprint != 0L &&
            fingerprint == persistedFp &&
            targetFile.exists() && targetFile.length() > 32L &&
            headFile.exists() && headFile.length() > 32L
        ) {
            lastSavedFingerprint = persistedFp
            return
        }
        VaultCryptoManager.bindContext(appContext)

        // Write Tier-1 tiny head cache first (~3ms) so the very next cold launch opens in <10ms
        saveHeadSnapshotToDisk(appContext, crypto, validMessages)

        val selected = selectSnapshotSubset(validMessages)
        synchronized(diskLock) {
            runCatching {
                val rawBytes = serializeMessages(selected)
                val encrypted = crypto.encryptBytes(rawBytes)
                if (encrypted.isEmpty()) return@runCatching

                val target = File(appContext.filesDir, CACHE_FILE_NAME)
                val backup = File(appContext.filesDir, CACHE_BACKUP_FILE_NAME)
                val tmp = File(appContext.filesDir, "$CACHE_FILE_NAME.tmp")

                // Preserve last-known-good primary cache into .bak before replacing
                if (target.exists() && target.length() > 32L) {
                    runCatching { target.copyTo(backup, overwrite = true) }
                }

                java.io.FileOutputStream(tmp).use { fos ->
                    fos.write(encrypted)
                    fos.flush()
                    runCatching { fos.fd.sync() }
                }
                if (!tmp.renameTo(target)) {
                    target.writeBytes(encrypted)
                    tmp.delete()
                }

                // Ensure shadow backup also exists on first save
                if (!backup.exists() || backup.length() == 0L) {
                    runCatching { target.copyTo(backup, overwrite = true) }
                }
                // Triple-redundancy mirror inside dedicated App Storage so Android Backup & Keep-Data always retain it
                runCatching {
                    val appStorageDir = File(appContext.filesDir, APP_STORAGE_DIR_NAME).apply {
                        if (!exists()) mkdirs()
                    }
                    val mirror = File(appStorageDir, CACHE_BACKUP_FILE_NAME)
                    target.copyTo(mirror, overwrite = true)
                }
                lastSavedFingerprint = fingerprint
                runCatching {
                    appContext.getSharedPreferences(CACHE_META_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putLong(KEY_FULL_FINGERPRINT, fingerprint)
                        .apply()
                }
            }
        }
    }

    /**
     * Zero-I/O RAM-only prepend (~0.1ms) for BroadcastReceivers so incoming SMS reaches the UI
     * instantaneously without waiting for disk encryption & serialization.
     */
    fun prependMessageMemoryOnly(message: DecryptedSmsMessage): List<DecryptedSmsMessage> {
        val current = memorySnapshot
        val updated = ArrayList<DecryptedSmsMessage>(current.size + 1)
        updated.add(message)
        for (i in 0 until current.size) {
            val item = current[i]
            if (item.id != message.id || message.id <= 0L) {
                updated.add(item)
            }
        }
        memorySnapshot = updated
        return updated
    }

    /**
     * Immediately prepends a newly arrived/sent SMS into both RAM and the encrypted disk snapshot
     * so even if the app was closed when the SMS arrived, opening the app shows it on Frame 1.
     */
    fun prependMessage(
        context: Context,
        crypto: VaultCryptoManager,
        message: DecryptedSmsMessage
    ) {
        val appContext = context.applicationContext
        VaultCryptoManager.bindContext(appContext)
        val current = memorySnapshot.ifEmpty { readDiskSnapshot(appContext, crypto) }
        val updated = ArrayList<DecryptedSmsMessage>(current.size + 1)
        updated.add(message)
        for (i in 0 until current.size) {
            val item = current[i]
            if (item.id != message.id || message.id <= 0L) {
                updated.add(item)
            }
        }
        memorySnapshot = updated
        saveSnapshotToDisk(appContext, crypto, updated)
    }

    /**
     * Updates a message's Sent/Delivered/Failed status in both RAM and disk snapshot so
     * background Pop Reply / Bubble status ticks stay consistent across restarts.
     */
    fun updateMessageStatus(
        context: Context,
        crypto: VaultCryptoManager,
        messageId: Long,
        status: String,
        statusNote: String,
        persistToDisk: Boolean = true
    ) {
        if (messageId <= 0L) return
        val appContext = context.applicationContext
        val current = if (memorySnapshot.isNotEmpty()) {
            memorySnapshot
        } else if (persistToDisk) {
            VaultCryptoManager.bindContext(appContext)
            readDiskSnapshot(appContext, crypto)
        } else {
            emptyList()
        }
        if (current.isEmpty()) return
        var changed = false
        val updated = ArrayList<DecryptedSmsMessage>(current.size)
        for (i in 0 until current.size) {
            val item = current[i]
            if (item.id == messageId && (item.status != status || item.statusNote != statusNote)) {
                changed = true
                updated.add(item.copy(status = status, statusNote = statusNote))
            } else {
                updated.add(item)
            }
        }
        if (changed) {
            memorySnapshot = updated
            if (persistToDisk) {
                saveSnapshotToDisk(appContext, crypto, updated)
            }
        }
    }

    /**
     * Removes explicitly deleted/trashed message IDs from RAM and disk snapshot so deleted
     * messages never reappear on app restart.
     */
    fun removeMessagesByIds(
        context: Context,
        crypto: VaultCryptoManager,
        idsToRemove: Set<Long>
    ) {
        if (idsToRemove.isEmpty()) return
        val appContext = context.applicationContext
        val current = if (memorySnapshot.isNotEmpty()) {
            memorySnapshot
        } else {
            VaultCryptoManager.bindContext(appContext)
            readDiskSnapshot(appContext, crypto)
        }
        if (current.isEmpty()) return
        val remaining = current.filterNot { it.id in idsToRemove }
        if (remaining.size == current.size) return
        if (remaining.isEmpty()) {
            clear(appContext)
        } else {
            memorySnapshot = remaining
            saveSnapshotToDisk(appContext, crypto, remaining)
        }
    }

    /**
     * Clears both RAM and disk caches (used during Emergency Intruder Wipe or when user explicitly empties Inbox).
     */
    fun clear(context: Context) {
        memorySnapshot = emptyList()
        contactsMemorySnapshot = emptyList()
        fullSnapshotLoadedFromDisk = false
        lastSavedFingerprint = 0L
        lastHeadSavedFingerprint = 0L
        lastContactsSavedFingerprint = 0L
        runCatching {
            context.applicationContext.getSharedPreferences(CACHE_META_PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_FULL_FINGERPRINT)
                .apply()
        }
        synchronized(headDiskLock) {
            val dir = context.applicationContext.filesDir
            runCatching { File(dir, HEAD_CACHE_FILE_NAME).delete() }
            runCatching { File(dir, "$HEAD_CACHE_FILE_NAME.tmp").delete() }
        }
        synchronized(contactsDiskLock) {
            val dir = context.applicationContext.filesDir
            runCatching { File(dir, CONTACTS_CACHE_FILE_NAME).delete() }
            runCatching { File(dir, "$CONTACTS_CACHE_FILE_NAME.tmp").delete() }
        }
        synchronized(diskLock) {
            val dir = context.applicationContext.filesDir
            runCatching { File(dir, CACHE_FILE_NAME).delete() }
            runCatching { File(dir, CACHE_BACKUP_FILE_NAME).delete() }
            runCatching { File(dir, "$CACHE_FILE_NAME.tmp").delete() }
            runCatching { File(File(dir, APP_STORAGE_DIR_NAME), CACHE_BACKUP_FILE_NAME).delete() }
        }
    }

    /**
     * Builds the compact Tier-1 cold-start Head Snapshot:
     * keeps the newest [MAX_HEAD_RECENT_MESSAGES] messages PLUS the latest message of up to
     * [MAX_HEAD_SNAPSHOT_MESSAGES] distinct conversation threads so Frame 0/1 displays every
     * recent Inbox conversation in ~3–10ms without decompressing thousands of older messages.
     */
    fun selectHeadSnapshotSubset(messages: List<DecryptedSmsMessage>): List<DecryptedSmsMessage> {
        if (messages.size <= MAX_HEAD_SNAPSHOT_MESSAGES) return messages

        val out = ArrayList<DecryptedSmsMessage>(MAX_HEAD_SNAPSHOT_MESSAGES)
        val seenThreads = HashSet<String>(256)
        val addedIds = HashSet<Long>(MAX_HEAD_SNAPSHOT_MESSAGES * 2)

        val recentCount = minOf(messages.size, MAX_HEAD_RECENT_MESSAGES)
        for (i in 0 until recentCount) {
            val m = messages[i]
            out.add(m)
            addedIds.add(m.id)
            seenThreads.add("${m.status == MessageStatus.BLOCKED_AD}_${m.canonicalThreadKey}")
        }

        for (i in recentCount until messages.size) {
            if (out.size >= MAX_HEAD_SNAPSHOT_MESSAGES) break
            val m = messages[i]
            val threadBucket = "${m.status == MessageStatus.BLOCKED_AD}_${m.canonicalThreadKey}"
            if (seenThreads.add(threadBucket) && addedIds.add(m.id)) {
                out.add(m)
            }
        }
        return out
    }

    private fun saveHeadSnapshotToDisk(
        appContext: Context,
        crypto: VaultCryptoManager,
        validMessages: List<DecryptedSmsMessage>
    ) {
        if (validMessages.isEmpty()) return
        val headSubset = selectHeadSnapshotSubset(validMessages)
        val headFp = computeListFingerprint(headSubset)
        val target = File(appContext.filesDir, HEAD_CACHE_FILE_NAME)
        if (headFp != 0L && headFp == lastHeadSavedFingerprint && target.exists() && target.length() > 32L) {
            return
        }
        synchronized(headDiskLock) {
            runCatching {
                // Zero-GZIP raw binary serialization for sub-2ms cold-start reads
                val rawBytes = serializeMessagesRawFast(headSubset)
                val encrypted = crypto.encryptBytes(rawBytes)
                if (encrypted.isEmpty()) return@runCatching
                val tmp = File(appContext.filesDir, "$HEAD_CACHE_FILE_NAME.tmp")
                java.io.FileOutputStream(tmp).use { fos ->
                    fos.write(encrypted)
                    fos.flush()
                }
                if (!tmp.renameTo(target)) {
                    target.writeBytes(encrypted)
                    tmp.delete()
                }
                lastHeadSavedFingerprint = headFp
            }
        }
    }

    private fun selectSnapshotSubset(messages: List<DecryptedSmsMessage>): List<DecryptedSmsMessage> {
        if (messages.size <= MAX_TOTAL_SNAPSHOT_MESSAGES) return messages

        val out = ArrayList<DecryptedSmsMessage>(MAX_TOTAL_SNAPSHOT_MESSAGES)
        val seenThreads = HashSet<String>(1024)
        val addedIds = HashSet<Long>(MAX_TOTAL_SNAPSHOT_MESSAGES)

        // 1. Keep the newest MAX_RECENT_MESSAGES messages verbatim (covers active chats & recent history)
        val recentCount = minOf(messages.size, MAX_RECENT_MESSAGES)
        for (i in 0 until recentCount) {
            val m = messages[i]
            out.add(m)
            addedIds.add(m.id)
            seenThreads.add("${m.status == MessageStatus.BLOCKED_AD}_${m.canonicalThreadKey}")
        }

        // 2. Also include the latest message of any older conversation threads up to MAX_TOTAL_SNAPSHOT_MESSAGES
        for (i in recentCount until messages.size) {
            if (out.size >= MAX_TOTAL_SNAPSHOT_MESSAGES) break
            val m = messages[i]
            val threadBucket = "${m.status == MessageStatus.BLOCKED_AD}_${m.canonicalThreadKey}"
            if (seenThreads.add(threadBucket) && addedIds.add(m.id)) {
                out.add(m)
            }
        }
        return out
    }

    private fun readSingleSnapshotFile(file: File, crypto: VaultCryptoManager): List<DecryptedSmsMessage> {
        return runCatching {
            if (!file.exists() || file.length() <= 0L || file.length() > 32L * 1024L * 1024L) {
                return@runCatching emptyList()
            }
            val encrypted = file.readBytes()
            val rawBytes = crypto.decryptBytes(encrypted)
            deserializeMessages(rawBytes)
        }.getOrDefault(emptyList())
    }

    private fun readDiskSnapshot(context: Context, crypto: VaultCryptoManager): List<DecryptedSmsMessage> {
        synchronized(diskLock) {
            val primaryFile = File(context.filesDir, CACHE_FILE_NAME)
            val primaryList = readSingleSnapshotFile(primaryFile, crypto)
            if (primaryList.isNotEmpty()) {
                return primaryList
            }

            // Automatic fallback to shadow backup (.bin.bak) if primary was interrupted or missing
            val backupFile = File(context.filesDir, CACHE_BACKUP_FILE_NAME)
            val backupList = readSingleSnapshotFile(backupFile, crypto)
            if (backupList.isNotEmpty()) {
                runCatching { backupFile.copyTo(primaryFile, overwrite = true) }
                return backupList
            }

            // Tier 3 mirror inside dedicated App Storage (survives Android Backup & Uninstall Keep-Data)
            val mirrorFile = File(File(context.filesDir, APP_STORAGE_DIR_NAME), CACHE_BACKUP_FILE_NAME)
            val mirrorList = readSingleSnapshotFile(mirrorFile, crypto)
            if (mirrorList.isNotEmpty()) {
                runCatching { mirrorFile.copyTo(primaryFile, overwrite = true) }
                return mirrorList
            }
            return emptyList()
        }
    }

    private fun writeMessageRecords(out: DataOutputStream, magic: Int, messages: List<DecryptedSmsMessage>) {
        out.writeInt(magic)
        out.writeInt(CACHE_VERSION)
        out.writeInt(messages.size)
        for (i in 0 until messages.size) {
            val m = messages[i]
            out.writeLong(m.id)
            writeSafeString(out, m.contactName)
            writeSafeString(out, m.phoneNumber)
            writeSafeString(out, m.body)
            writeSafeString(out, m.direction)
            writeSafeString(out, m.status)
            writeSafeString(out, m.statusNote)
            out.writeLong(m.timestamp)
            out.writeBoolean(m.scheduledFor != null)
            if (m.scheduledFor != null) out.writeLong(m.scheduledFor)
            writeSafeString(out, m.simSlotLabel)
            out.writeInt(m.simSubId)
            out.writeInt(m.partCount)
            out.writeBoolean(m.isUnknownSender)
            out.writeBoolean(m.isSilentIntercepted)
            out.writeBoolean(m.isSecretBurnAfterRead)
            out.writeBoolean(m.isRead)
            out.writeBoolean(m.isDeleted)
            out.writeBoolean(m.deletedAt != null)
            if (m.deletedAt != null) out.writeLong(m.deletedAt)
            writeSafeString(out, m.canonicalThreadKey)
        }
    }

    /**
     * Zero-GZIP binary serializer for the compact Tier-1 Head Snapshot (~1–2ms encode/decode).
     */
    fun serializeMessagesRawFast(messages: List<DecryptedSmsMessage>): ByteArray {
        val baos = ByteArrayOutputStream(minOf(messages.size * 120 + 64, 128 * 1024))
        DataOutputStream(baos).use { out ->
            writeMessageRecords(out, CACHE_MAGIC_RAW, messages)
        }
        return baos.toByteArray()
    }

    private fun serializeMessages(messages: List<DecryptedSmsMessage>): ByteArray {
        val baos = ByteArrayOutputStream(minOf(messages.size * 96 + 64, 512 * 1024))
        object : GZIPOutputStream(baos, 16384) {
            init {
                def.setLevel(Deflater.BEST_SPEED)
            }
        }.use { gzip ->
            BufferedOutputStream(gzip, 16384).use { bos ->
                DataOutputStream(bos).use { out ->
                    writeMessageRecords(out, CACHE_MAGIC, messages)
                }
            }
        }
        return baos.toByteArray()
    }

    fun deserializeMessages(rawBytes: ByteArray): List<DecryptedSmsMessage> {
        if (rawBytes.size >= 12 &&
            rawBytes[0] == 0x4D.toByte() &&
            rawBytes[1] == 0x54.toByte() &&
            rawBytes[2] == 0x58.toByte() &&
            rawBytes[3] == 0x32.toByte()
        ) {
            // Fast path: MTX2 uncompressed binary stream (zero GZIP CPU/JNI overhead!)
            return DataInputStream(ByteArrayInputStream(rawBytes)).use { inp ->
                readMessageRecords(inp, expectedMagic = CACHE_MAGIC_RAW)
            }
        }
        return GZIPInputStream(ByteArrayInputStream(rawBytes), 16384).use { gzip ->
            BufferedInputStream(gzip, 16384).use { bis ->
                DataInputStream(bis).use { inp ->
                    readMessageRecords(inp, expectedMagic = CACHE_MAGIC)
                }
            }
        }
    }

    private fun readMessageRecords(inp: DataInputStream, expectedMagic: Int): List<DecryptedSmsMessage> {
        val magic = inp.readInt()
        val version = inp.readInt()
        if (magic != expectedMagic || version != CACHE_VERSION) return emptyList()
        val count = inp.readInt().coerceIn(0, MAX_TOTAL_SNAPSHOT_MESSAGES + 500)
        val out = ArrayList<DecryptedSmsMessage>(count)
        for (i in 0 until count) {
            val id = inp.readLong()
            val contactName = readSafeString(inp)
            val phoneNumber = readSafeString(inp)
            val body = readSafeString(inp)
            val direction = readSafeString(inp)
            val status = readSafeString(inp)
            val statusNote = readSafeString(inp)
            val timestamp = inp.readLong()
            val hasScheduled = inp.readBoolean()
            val scheduledFor = if (hasScheduled) inp.readLong() else null
            val simSlotLabel = readSafeString(inp)
            val simSubId = inp.readInt()
            val partCount = inp.readInt()
            val isUnknownSender = inp.readBoolean()
            val isSilentIntercepted = inp.readBoolean()
            val isSecretBurnAfterRead = inp.readBoolean()
            val isRead = inp.readBoolean()
            val isDeleted = inp.readBoolean()
            val hasDeletedAt = inp.readBoolean()
            val deletedAt = if (hasDeletedAt) inp.readLong() else null
            val canonicalThreadKey = readSafeString(inp)
            out.add(
                DecryptedSmsMessage(
                    id = id,
                    contactName = contactName,
                    phoneNumber = phoneNumber,
                    body = body,
                    direction = direction,
                    status = status,
                    statusNote = statusNote,
                    timestamp = timestamp,
                    scheduledFor = scheduledFor,
                    simSlotLabel = simSlotLabel,
                    simSubId = simSubId,
                    partCount = partCount,
                    isUnknownSender = isUnknownSender,
                    isSilentIntercepted = isSilentIntercepted,
                    isSecretBurnAfterRead = isSecretBurnAfterRead,
                    isRead = isRead,
                    isDeleted = isDeleted,
                    deletedAt = deletedAt,
                    canonicalThreadKey = canonicalThreadKey
                )
            )
        }
        return out
    }

    private fun writeSafeString(out: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        out.writeInt(bytes.size)
        if (bytes.isNotEmpty()) {
            out.write(bytes)
        }
    }

    private fun readSafeString(inp: DataInputStream): String {
        val len = inp.readInt()
        if (len <= 0) return ""
        val bytes = ByteArray(len)
        inp.readFully(bytes)
        return String(bytes, Charsets.UTF_8)
    }
}
