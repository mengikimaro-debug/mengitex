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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Process-level Application entry point (Zero-Delay Cold-Boot Engine):
 * - Priority Stage 1 (0–15ms): Keystore DEK + Tier-1 Head Cache (~160 thread heads) + SQLite WAL readable pre-warm
 * - Stage 2 (Post-Head): Instant stores (pins/drafts/reactions), cached settings, and full disk cache warm-up
 * - Stage 3 (Deferred 1.6s): Telephony SIM probe, RCS Network Monitor, Ad-Shield model, and Background Watchdog
 *   so cold launch NEVER stalls Frame 0/1 SMS display behind heavy system Binder IPC.
 */
class MengiTexApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val appCtx = this@MengiTexApplication
        runCatching {
            VaultCryptoManager.registerContextOnly(appCtx)
        }

        // Priority Stage 0 (0–5ms): Dedicated MAX_PRIORITY boot thread starts BEFORE Kotlin Dispatchers.IO
        // or MainActivity ViewModel construction, populating RAM with the raw MTX2 head cache (~1.5ms)
        // and MTC1 contacts cache (~1.5ms) using zero-IPC fast DEK unsealing (~0.05ms).
        Thread(
            {
                runCatching {
                    VaultCryptoManager.bindContext(appCtx)
                    val crypto = VaultCryptoManager(appCtx)
                    com.example.data.SmsInstantCache.loadFastHeadSync(appCtx, crypto)
                    com.example.data.SmsInstantCache.loadFastContactsSync(appCtx, crypto)
                }
            },
            "mengitex-fast-boot"
        ).apply {
            priority = Thread.MAX_PRIORITY
            isDaemon = true
            start()
        }

        appScope.launch {
            // Yield 24ms so the MAX_PRIORITY boot thread + Frame 0 Compose pass own 100% of CPU & flash I/O
            delay(24L)

            // Stage 1: Device profile + SQLite WAL readable pre-warm
            coroutineScope {
                launch {
                    runCatching {
                        DevicePerformanceEngine.profile(appCtx)
                    }
                }
                launch {
                    runCatching {
                        // Opens readable WAL connection once cleanly (no PRAGMA optimize stall)
                        SiriSmsDatabase.prewarmWalEngine(appCtx)
                    }
                }
            }

            // Stage 2: Lightweight auxiliary stores + Tier-2 full disk snapshot warm-up
            launch {
                runCatching {
                    val prefs = com.example.security.SecurityPreferences(appCtx).getSnapshot()
                    com.example.data.LiveSmsEventBus.updateCachedSettings(prefs)
                    com.example.data.PinnedItemsStore.ensureLoaded(appCtx)
                    com.example.data.DraftMessageStore.ensureLoaded(appCtx)
                    com.example.data.MessageReactionStore.ensureLoaded(appCtx)
                }
            }
            launch {
                runCatching {
                    val fullCached = com.example.data.SmsInstantCache.loadInstantSync(appCtx, VaultCryptoManager(appCtx))
                    if (fullCached.isNotEmpty()) {
                        val replied = fullCached
                            .asSequence()
                            .filter { it.direction == com.example.data.MessageDirection.OUTGOING && it.canonicalThreadKey.isNotBlank() }
                            .map { it.canonicalThreadKey }
                            .toSet()
                        com.example.security.SmsAdBlockerEngine.seedConversationBehavior(replied)
                    }
                }
            }

            // Stage 3: Deferred Hardware Keystore verification, Telephony / RCS / Ad-Shield / OS Watchdog
            // (never steals cold-start CPU, Binder IPC, or Keymaster HAL time!)
            launch {
                delay(2_000L)
                runCatching {
                    VaultCryptoManager.verifyRedundantBackupsIfNeeded(appCtx)
                    com.example.security.SmsAdBlockerEngine.warmModel(appCtx)
                    com.example.service.SimCardManager.detectSimCards(appCtx)
                    RcsChatEngine.ensureNetworkMonitorStarted(appCtx)
                    BackgroundEngineScheduler.ensureScheduled(appCtx)
                    val prefs = com.example.data.LiveSmsEventBus.cachedSettings
                        ?: com.example.security.SecurityPreferences(appCtx).getSnapshot()
                    if (prefs.alwaysAwakeEngineEnabled) {
                        com.example.service.AlwaysAwakeEngineService.startIfPermitted(appCtx)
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
