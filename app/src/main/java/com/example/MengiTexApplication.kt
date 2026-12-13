package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import com.example.data.SiriSmsDatabase
import com.example.data.SiriSmsRepository
import com.example.security.VaultCryptoManager
import com.example.service.BackgroundEngineScheduler
import com.example.service.RcsChatEngine
import com.example.system.DevicePerformanceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Process-level Application entry point (System v18.0):
 * - Parallel 4-lane cold-boot warm-up: Keystore/InstantCache, SQLite WAL Turbo pre-warm,
 *   lightweight stores/Ad-Shield, and Telephony/RCS/Background engines
 * - Live OS memory-pressure trimming + non-blocking WAL flush wired to SiriSmsDatabase & Repository
 */
class MengiTexApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        runCatching {
            VaultCryptoManager.registerContextOnly(this)
        }
        appScope.launch {
            val appCtx = this@MengiTexApplication
            coroutineScope {
                // Lane 1: Critical Fast Path (Keystore DEK, Instant Cache, Hardware Profile)
                launch {
                    runCatching {
                        DevicePerformanceEngine.profile(appCtx)
                        VaultCryptoManager.bindContext(appCtx)
                        val cached = com.example.data.SmsInstantCache.loadInstantSync(appCtx, VaultCryptoManager(appCtx))
                        if (cached.isNotEmpty()) {
                            val replied = cached
                                .asSequence()
                                .filter { it.direction == com.example.data.MessageDirection.OUTGOING && it.canonicalThreadKey.isNotBlank() }
                                .map { it.canonicalThreadKey }
                                .toSet()
                            com.example.security.SmsAdBlockerEngine.seedConversationBehavior(replied)
                        }
                    }
                }
                // Lane 2: SQLite WAL Turbo Pre-Warm (opens DB & applies WAL PRAGMAs before Frame 1 queries)
                launch {
                    runCatching {
                        SiriSmsDatabase.prewarmWalEngine(appCtx)
                    }
                }
                // Lane 3: Instant Stores & Structural Ad-Shield Model
                launch {
                    runCatching {
                        com.example.security.SmsAdBlockerEngine.warmModel(appCtx)
                        com.example.data.PinnedItemsStore.ensureLoaded(appCtx)
                        com.example.data.DraftMessageStore.ensureLoaded(appCtx)
                        com.example.data.MessageReactionStore.ensureLoaded(appCtx)
                    }
                }
                // Lane 4: Preferences, SIM Telephony, RCS Network Monitor & Persistent OS Background Engine
                launch {
                    runCatching {
                        val prefs = com.example.security.SecurityPreferences(appCtx).getSnapshot()
                        com.example.data.LiveSmsEventBus.updateCachedSettings(prefs)
                        com.example.service.SimCardManager.detectSimCards(appCtx)
                        RcsChatEngine.ensureNetworkMonitorStarted(appCtx)
                        BackgroundEngineScheduler.ensureScheduled(appCtx)
                        if (prefs.alwaysAwakeEngineEnabled) {
                            com.example.service.AlwaysAwakeEngineService.startIfPermitted(appCtx)
                        }
                    }
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        runCatching {
            SiriSmsRepository.trimMemoryCache(level)
            if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
                appScope.launch {
                    SiriSmsDatabase.checkpointWalSafely(this@MengiTexApplication)
                }
            }
            if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                DevicePerformanceEngine.invalidateCache()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onLowMemory() {
        super.onLowMemory()
        runCatching {
            SiriSmsRepository.trimMemoryCache(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
            DevicePerformanceEngine.invalidateCache()
        }
    }
}
