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
        runCatching {
            VaultCryptoManager.registerContextOnly(this)
        }
        appScope.launch {
            val appCtx = this@MengiTexApplication
            // Stage 1: Uncontested Critical Data Path (populates RAM head snapshot + opens WAL in <20ms)
            coroutineScope {
                launch {
                    runCatching {
                        DevicePerformanceEngine.profile(appCtx)
                        VaultCryptoManager.bindContext(appCtx)
                        val crypto = VaultCryptoManager(appCtx)
                        // Load tiny ~15KB head cache FIRST so ViewModel gets instant SMS on Frame 0/1
                        com.example.data.SmsInstantCache.loadFastHeadSync(appCtx, crypto)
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

            // Stage 3: Deferred Telephony / RCS / Ad-Shield / OS Watchdog (never steals cold-start CPU/Binder!)
            launch {
                delay(1_600L)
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
