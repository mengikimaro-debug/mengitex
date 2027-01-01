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

    companion object {
        private val fastBootReadyLatch = java.util.concurrent.CountDownLatch(1)

        /**
         * Bounded micro-wait (default <=45ms) so ViewModel's Frame-0 constructor receives the
         * already-loaded MTX2 head SMS & MTC1 contacts from the MAX_PRIORITY boot thread instead
         * of losing a 3ms race and rendering an empty skeleton followed by a double recomposition.
         */
        fun awaitFastBootReady(maxWaitMs: Long = 45L) {
            if (fastBootReadyLatch.count == 0L) return
            runCatching {
                fastBootReadyLatch.await(maxWaitMs, java.util.concurrent.TimeUnit.MILLISECONDS)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val appCtx = this@MengiTexApplication
        runCatching {
            VaultCryptoManager.registerContextOnly(appCtx)
        }

        // Priority Stage 0 (0–6ms): Dedicated MAX_PRIORITY boot thread starts BEFORE Kotlin Dispatchers.IO
        // or MainActivity ViewModel construction, populating RAM with fast_boot prefs, the zero-IPC DEK (~0.05ms),
        // raw MTX2 head SMS cache (~1.5ms), and raw MTC1 contacts cache (~1.5ms).
        Thread(
            {
                try {
                    runCatching {
                        appCtx.getSharedPreferences("mengitex_fast_boot", MODE_PRIVATE)
                    }
                    runCatching {
                        VaultCryptoManager.bindContext(appCtx)
                        val crypto = VaultCryptoManager(appCtx)
                        com.example.data.SmsInstantCache.loadFastHeadSync(appCtx, crypto)
                        com.example.data.SmsInstantCache.loadFastContactsSync(appCtx, crypto)
                    }
                } finally {
                    fastBootReadyLatch.countDown()
                }
            },
            "mengitex-fast-boot"
        ).apply {
            priority = Thread.MAX_PRIORITY
            isDaemon = true
            start()
        }

        appScope.launch {
            // Yield 260ms so Frame 0 + Frame 1 Compose layout, fonts & RenderThread own 100% of CPU & flash I/O
            delay(260L)

            // Stage 1: Device profile + SQLite WAL readable pre-warm (after first frame is already on screen!)
            coroutineScope {
                launch {
                    runCatching {
                        DevicePerformanceEngine.profile(appCtx)
                    }
                }
                launch {
                    runCatching {
                        SiriSmsDatabase.prewarmWalEngine(appCtx)
                    }
                }
            }

            // Stage 2: Lightweight auxiliary stores (essential state only)
            launch {
                runCatching {
                    val prefs = com.example.security.SecurityPreferences(appCtx).getSnapshot()
                    com.example.data.LiveSmsEventBus.updateCachedSettings(prefs)
                    com.example.data.PinnedItemsStore.ensureLoaded(appCtx)
                    com.example.data.DraftMessageStore.ensureLoaded(appCtx)
                    com.example.data.MessageReactionStore.ensureLoaded(appCtx)
                    com.example.data.DeletedSmsTombstoneStore.bindContext(appCtx)
                }
            }

            // Stage 3: Lean deferred telephony & scheduler setup (optional heavy engines stay OFF unless user enables them)
            launch {
                delay(2_000L)
                runCatching {
                    com.example.service.SimCardManager.detectSimCards(appCtx)
                    BackgroundEngineScheduler.ensureScheduled(appCtx)
                    val prefs = com.example.data.LiveSmsEventBus.cachedSettings
                        ?: com.example.security.SecurityPreferences(appCtx).getSnapshot()
                    if (prefs.rcsChatEnabled) {
                        RcsChatEngine.ensureNetworkMonitorStarted(appCtx)
                    }
                    if (prefs.alwaysAwakeEngineEnabled) {
                        com.example.service.AlwaysAwakeEngineService.startIfPermitted(appCtx)
                    } else {
                        com.example.service.AlwaysAwakeEngineService.stop(appCtx)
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
