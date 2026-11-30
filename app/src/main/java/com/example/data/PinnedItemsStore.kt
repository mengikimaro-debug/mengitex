package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Persistent, thread-safe store for Pinned Conversation Chats (kept strictly at the top of Inbox)
 * and Pinned SMS Messages (docked in a quick-jump banner at the top of Conversation Chat).
 *
 * Uses SharedPreferences JSON so pin/unpin operations apply in 0ms without Room migrations
 * and survive app restarts, phone reboots, and Telephony sync cycles.
 */
object PinnedItemsStore {

    private const val PREFS_NAME = "mengitex_pinned_items_v1"
    private const val KEY_PINNED_CHATS_JSON = "pinned_chats_map_json"
    private const val KEY_PINNED_MESSAGES_JSON = "pinned_messages_map_json"
    private const val MAX_PINNED_MESSAGES = 500

    private val writeLock = Any()

    @Volatile
    private var hasLoadedFromDisk = false

    private val _pinnedChats = MutableStateFlow<Map<String, Long>>(emptyMap())
    val pinnedChats: StateFlow<Map<String, Long>> = _pinnedChats.asStateFlow()

    private val _pinnedMessages = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val pinnedMessages: StateFlow<Map<Long, Long>> = _pinnedMessages.asStateFlow()

    fun ensureLoaded(context: Context) {
        if (hasLoadedFromDisk) return
        synchronized(writeLock) {
            if (hasLoadedFromDisk) return
            val appCtx = context.applicationContext ?: context
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            val parsedChats = runCatching {
                val raw = prefs.getString(KEY_PINNED_CHATS_JSON, null)
                if (raw.isNullOrBlank()) {
                    emptyMap()
                } else {
                    val json = JSONObject(raw)
                    val out = LinkedHashMap<String, Long>(json.length())
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val k = keys.next().trim()
                        if (k.isNotEmpty()) {
                            out[k] = json.optLong(k, System.currentTimeMillis())
                        }
                    }
                    out
                }
            }.getOrDefault(emptyMap())

            val parsedMsgs = runCatching {
                val raw = prefs.getString(KEY_PINNED_MESSAGES_JSON, null)
                if (raw.isNullOrBlank()) {
                    emptyMap()
                } else {
                    val json = JSONObject(raw)
                    val out = LinkedHashMap<Long, Long>(json.length())
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val msgId = k.toLongOrNull() ?: continue
                        out[msgId] = json.optLong(k, System.currentTimeMillis())
                    }
                    out
                }
            }.getOrDefault(emptyMap())

            _pinnedChats.value = parsedChats
            _pinnedMessages.value = parsedMsgs
            hasLoadedFromDisk = true
        }
    }

    /**
     * Toggles pin state for a conversation [threadKey]. Returns true if now pinned, false if unpinned.
     */
    fun togglePinChat(context: Context, threadKey: String): Boolean {
        val cleanKey = threadKey.trim()
        if (cleanKey.isEmpty()) return false
        ensureLoaded(context)
        val appCtx = context.applicationContext ?: context
        synchronized(writeLock) {
            val next = LinkedHashMap(_pinnedChats.value)
            val nowPinned = if (next.containsKey(cleanKey)) {
                next.remove(cleanKey)
                false
            } else {
                next[cleanKey] = System.currentTimeMillis()
                true
            }
            _pinnedChats.value = next
            persistChatsLocked(appCtx, next)
            return nowPinned
        }
    }

    /**
     * Batch pins or unpins a set of conversation [threadKeys].
     */
    fun setPinChats(context: Context, threadKeys: Set<String>, pin: Boolean) {
        if (threadKeys.isEmpty()) return
        ensureLoaded(context)
        val appCtx = context.applicationContext ?: context
        synchronized(writeLock) {
            val next = LinkedHashMap(_pinnedChats.value)
            val now = System.currentTimeMillis()
            var offset = 0L
            for (rawKey in threadKeys) {
                val key = rawKey.trim()
                if (key.isEmpty()) continue
                if (pin) {
                    if (!next.containsKey(key)) {
                        next[key] = now + offset
                        offset++
                    }
                } else {
                    next.remove(key)
                }
            }
            _pinnedChats.value = next
            persistChatsLocked(appCtx, next)
        }
    }

    /**
     * Toggles pin state for an individual SMS [messageId]. Returns true if now pinned, false if unpinned.
     */
    fun togglePinMessage(context: Context, messageId: Long): Boolean {
        if (messageId <= 0L) return false
        ensureLoaded(context)
        val appCtx = context.applicationContext ?: context
        synchronized(writeLock) {
            val next = LinkedHashMap(_pinnedMessages.value)
            val nowPinned = if (next.containsKey(messageId)) {
                next.remove(messageId)
                false
            } else {
                next[messageId] = System.currentTimeMillis()
                trimMessagesIfOversized(next)
                true
            }
            _pinnedMessages.value = next
            persistMessagesLocked(appCtx, next)
            return nowPinned
        }
    }

    fun unpinMessage(context: Context, messageId: Long) {
        if (messageId <= 0L) return
        ensureLoaded(context)
        val appCtx = context.applicationContext ?: context
        synchronized(writeLock) {
            val current = _pinnedMessages.value
            if (!current.containsKey(messageId)) return
            val next = LinkedHashMap(current)
            next.remove(messageId)
            _pinnedMessages.value = next
            persistMessagesLocked(appCtx, next)
        }
    }

    fun clearAll(context: Context) {
        val appCtx = context.applicationContext ?: context
        synchronized(writeLock) {
            _pinnedChats.value = emptyMap()
            _pinnedMessages.value = emptyMap()
            hasLoadedFromDisk = true
            runCatching {
                appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .remove(KEY_PINNED_CHATS_JSON)
                    .remove(KEY_PINNED_MESSAGES_JSON)
                    .apply()
            }
        }
    }

    private fun trimMessagesIfOversized(map: LinkedHashMap<Long, Long>) {
        if (map.size <= MAX_PINNED_MESSAGES) return
        val sortedOldest = map.entries.sortedBy { it.value }
        val toDrop = map.size - MAX_PINNED_MESSAGES
        for (i in 0 until toDrop) {
            map.remove(sortedOldest[i].key)
        }
    }

    private fun persistChatsLocked(context: Context, map: Map<String, Long>) {
        runCatching {
            val json = JSONObject()
            for ((key, ts) in map) {
                json.put(key, ts)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PINNED_CHATS_JSON, json.toString())
                .apply()
        }
    }

    private fun persistMessagesLocked(context: Context, map: Map<Long, Long>) {
        runCatching {
            val json = JSONObject()
            for ((msgId, ts) in map) {
                json.put(msgId.toString(), ts)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PINNED_MESSAGES_JSON, json.toString())
                .apply()
        }
    }
}
