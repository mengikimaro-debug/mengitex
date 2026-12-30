package com.example.data

import android.content.Context
import com.example.service.ContactsLoader
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/**
 * Lightweight persistent tombstone store recording 64-bit FNV-1a hashes of user-deleted SMS
 * (both soft-deleted to Trash and permanently deleted). Prevents Android Telephony.Sms delta sync,
 * BackgroundSyncJobService, AlwaysAwakeEngineService, and self-healing recovery from ever
 * resurrecting deleted chats or conversations—even when MengiTex is not the Default SMS App.
 *
 * Stores zero plaintext message content; only compact 64-bit hashes and timestamps.
 */
object DeletedSmsTombstoneStore {

    private const val FILE_NAME = "deleted_sms_tombstones.bin"
    private const val MAGIC = 0x4D545442 // "MTTB"
    private const val VERSION = 1
    private const val MAX_EXACT_SIGS = 25_000
    private const val MAX_FUZZY_ENTRIES = 10_000

    private val exactSigs = ConcurrentHashMap.newKeySet<Long>()
    // contentKey -> last deleted message timestamp (for 1ms..60s Telephony jitter suppression)
    private val fuzzyContentTimestamps = ConcurrentHashMap<Long, Long>()

    private val loaded = AtomicBoolean(false)
    private val diskLock = Any()

    @Volatile
    private var appContextRef: Context? = null

    fun bindContext(context: Context) {
        val ctx = context.applicationContext
        appContextRef = ctx
        ensureLoaded(ctx)
    }

    fun ensureLoaded(context: Context? = appContextRef) {
        if (loaded.get()) return
        val ctx = context?.applicationContext ?: return
        synchronized(diskLock) {
            if (loaded.get()) return
            val file = File(ctx.filesDir, FILE_NAME)
            if (file.exists()) {
                runCatching {
                    DataInputStream(BufferedInputStream(FileInputStream(file), 8192)).use { inp ->
                        if (inp.readInt() == MAGIC && inp.readInt() == VERSION) {
                            val sigCount = inp.readInt().coerceIn(0, MAX_EXACT_SIGS)
                            repeat(sigCount) {
                                exactSigs.add(inp.readLong())
                            }
                            val fuzzyCount = inp.readInt().coerceIn(0, MAX_FUZZY_ENTRIES)
                            repeat(fuzzyCount) {
                                val key = inp.readLong()
                                val ts = inp.readLong()
                                fuzzyContentTimestamps[key] = ts
                            }
                        }
                    }
                }
            }
            loaded.set(true)
        }
    }

    fun computeSignature64(
        normAddr: String,
        timestamp: Long,
        direction: String,
        body: String
    ): Long {
        var h = -3750763034362895579L // FNV-1a 64-bit offset basis
        val prime = 1099511628211L
        for (i in 0 until normAddr.length) {
            h = (h xor normAddr[i].code.toLong()) * prime
        }
        h = (h xor (timestamp xor (timestamp ushr 32))) * prime
        for (i in 0 until direction.length) {
            h = (h xor direction[i].code.toLong()) * prime
        }
        for (i in 0 until body.length) {
            h = (h xor body[i].code.toLong()) * prime
        }
        return h
    }

    fun computeContentKey64(
        normAddr: String,
        direction: String,
        body: String
    ): Long {
        val trimmed = body.trim()
        var h = -3750763034362895579L
        val prime = 1099511628211L
        for (i in 0 until normAddr.length) {
            h = (h xor normAddr[i].code.toLong()) * prime
        }
        h = (h xor 0xFFL) * prime
        for (i in 0 until direction.length) {
            h = (h xor direction[i].code.toLong()) * prime
        }
        h = (h xor 0xFEL) * prime
        for (i in 0 until trimmed.length) {
            h = (h xor trimmed[i].code.toLong()) * prime
        }
        return h
    }

    fun hasAnyTombstones(context: Context? = appContextRef): Boolean {
        ensureLoaded(context)
        return exactSigs.isNotEmpty() || fuzzyContentTimestamps.isNotEmpty()
    }

    fun isDeleted(
        sig: Long,
        contentKey: Long,
        timestamp: Long,
        fuzzyWindowMillis: Long = 60_000L,
        context: Context? = appContextRef
    ): Boolean {
        ensureLoaded(context)
        if (sig in exactSigs) return true
        val deletedTs = fuzzyContentTimestamps[contentKey] ?: return false
        return abs(deletedTs - timestamp) <= fuzzyWindowMillis
    }

    fun recordDeletedMessages(
        context: Context?,
        messages: Collection<DecryptedSmsMessage>
    ) {
        if (messages.isEmpty()) return
        ensureLoaded(context)
        var changed = false
        for (m in messages) {
            val normAddr = ContactsLoader.resolveCanonicalThreadKey(m.phoneNumber, m.contactName)
            val sig = computeSignature64(normAddr, m.timestamp, m.direction, m.body)
            val contentKey = computeContentKey64(normAddr, m.direction, m.body)
            if (exactSigs.add(sig)) changed = true
            val prev = fuzzyContentTimestamps.put(contentKey, m.timestamp)
            if (prev != m.timestamp) changed = true
        }
        if (changed) {
            trimIfOversized()
            persistToDisk(context ?: appContextRef)
        }
    }

    fun recordDeletedHashes(
        sig: Long,
        contentKey: Long,
        timestamp: Long,
        context: Context? = appContextRef
    ) {
        ensureLoaded(context)
        exactSigs.add(sig)
        fuzzyContentTimestamps[contentKey] = timestamp
        trimIfOversized()
        persistToDisk(context ?: appContextRef)
    }

    fun removeRestoredMessages(
        context: Context?,
        messages: Collection<DecryptedSmsMessage>
    ) {
        if (messages.isEmpty()) return
        ensureLoaded(context)
        var changed = false
        for (m in messages) {
            val normAddr = ContactsLoader.resolveCanonicalThreadKey(m.phoneNumber, m.contactName)
            val sig = computeSignature64(normAddr, m.timestamp, m.direction, m.body)
            val contentKey = computeContentKey64(normAddr, m.direction, m.body)
            if (exactSigs.remove(sig)) changed = true
            if (fuzzyContentTimestamps.remove(contentKey) != null) changed = true
        }
        if (changed) {
            persistToDisk(context ?: appContextRef)
        }
    }

    fun clearForTestingOrWipe(context: Context? = appContextRef) {
        exactSigs.clear()
        fuzzyContentTimestamps.clear()
        loaded.set(true)
        val ctx = context?.applicationContext ?: return
        synchronized(diskLock) {
            runCatching { File(ctx.filesDir, FILE_NAME).delete() }
            runCatching { File(ctx.filesDir, "$FILE_NAME.tmp").delete() }
        }
    }

    private fun trimIfOversized() {
        if (exactSigs.size > MAX_EXACT_SIGS) {
            val toDrop = exactSigs.size - MAX_EXACT_SIGS
            val iter = exactSigs.iterator()
            var dropped = 0
            while (iter.hasNext() && dropped < toDrop) {
                iter.next()
                iter.remove()
                dropped++
            }
        }
        if (fuzzyContentTimestamps.size > MAX_FUZZY_ENTRIES) {
            val sortedOldest = fuzzyContentTimestamps.entries
                .sortedBy { it.value }
                .take(fuzzyContentTimestamps.size - MAX_FUZZY_ENTRIES)
            for (entry in sortedOldest) {
                fuzzyContentTimestamps.remove(entry.key)
            }
        }
    }

    private fun persistToDisk(context: Context?) {
        val ctx = context?.applicationContext ?: return
        synchronized(diskLock) {
            val target = File(ctx.filesDir, FILE_NAME)
            val tmp = File(ctx.filesDir, "$FILE_NAME.tmp")
            runCatching {
                DataOutputStream(BufferedOutputStream(FileOutputStream(tmp), 8192)).use { out ->
                    out.writeInt(MAGIC)
                    out.writeInt(VERSION)
                    val sigSnapshot = exactSigs.toList()
                    out.writeInt(sigSnapshot.size)
                    for (sig in sigSnapshot) {
                        out.writeLong(sig)
                    }
                    val fuzzySnapshot = fuzzyContentTimestamps.entries.toList()
                    out.writeInt(fuzzySnapshot.size)
                    for (entry in fuzzySnapshot) {
                        out.writeLong(entry.key)
                        out.writeLong(entry.value)
                    }
                    out.flush()
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
            }
        }
    }
}
