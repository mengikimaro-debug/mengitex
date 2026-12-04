package com.example.data

import android.content.Context
import java.util.concurrent.ConcurrentHashMap

/**
 * Persistent Per-Conversation & Compose Unsent Draft Store ("Kumbukumbu ya Rasimu za Text").
 *
 * Ensures unsent typed messages are NEVER lost when the user presses Back, switches
 * conversations, rotates the screen, or closes/restarts MengiTex.
 */
object DraftMessageStore {

    private const val PREFS_NAME = "mengitex_persistent_drafts_v1"
    private const val KEY_PREFIX = "draft_"
    const val COMPOSE_DRAFT_KEY = "__COMPOSE_GLOBAL__"

    private val memoryCache = ConcurrentHashMap<String, String>(64)

    @Volatile
    private var loaded: Boolean = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.all.forEach { (k, v) ->
                    if (k.startsWith(KEY_PREFIX) && v is String && v.isNotEmpty()) {
                        memoryCache[k.removePrefix(KEY_PREFIX)] = v
                    }
                }
            }
            loaded = true
        }
    }

    fun getDraft(context: Context, threadKey: String): String {
        val cleanKey = threadKey.trim()
        if (cleanKey.isEmpty()) return ""
        ensureLoaded(context)
        return memoryCache[cleanKey].orEmpty()
    }

    fun saveDraft(context: Context, threadKey: String, text: String) {
        val cleanKey = threadKey.trim()
        if (cleanKey.isEmpty()) return
        ensureLoaded(context)
        val appCtx = context.applicationContext
        if (text.isEmpty()) {
            if (memoryCache.remove(cleanKey) != null) {
                runCatching {
                    appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .remove("$KEY_PREFIX$cleanKey")
                        .apply()
                }
            }
            return
        }
        val previous = memoryCache[cleanKey]
        if (previous == text) return
        memoryCache[cleanKey] = text
        runCatching {
            appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("$KEY_PREFIX$cleanKey", text)
                .apply()
        }
    }

    fun clearDraft(context: Context, threadKey: String) {
        saveDraft(context, threadKey, "")
    }

    fun clearAll(context: Context) {
        memoryCache.clear()
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
        }
    }
}
