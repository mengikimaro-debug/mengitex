package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import com.example.data.SiriSmsRepository
import com.example.security.VaultCryptoManager
import com.example.service.BackgroundEngineScheduler
import com.example.system.DevicePerformanceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Process-level Application entry point (System v5.0):
 * - Zero-jank async startup warm-up for hardware telemetry and persistent OS sync jobs
 * - Live OS memory-pressure trimming wired directly to SiriSmsRepository & DevicePerformanceEngine
 */
class MengiTexApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        runCatching {
            VaultCryptoManager.registerContextOnly(this)
        }
        appScope.launch {
            runCatching {
                val appCtx = this@MengiTexApplication
                VaultCryptoManager.bindContext(appCtx)
                com.example.security.SmsAdBlockerEngine.warmModel(appCtx)
                com.example.data.PinnedItemsStore.ensureLoaded(appCtx)
                com.example.data.DraftMessageStore.ensureLoaded(appCtx)
                com.example.data.MessageReactionStore.ensureLoaded(appCtx)
                val cached = com.example.data.SmsInstantCache.loadInstantSync(appCtx, VaultCryptoManager(appCtx))
                if (cached.isNotEmpty()) {
                    val replied = cached
                        .asSequence()
                        .filter { it.direction == com.example.data.MessageDirection.OUTGOING && it.canonicalThreadKey.isNotBlank() }
                        .map { it.canonicalThreadKey }
                        .toSet()
                    com.example.security.SmsAdBlockerEngine.seedConversationBehavior(replied)
                }
                val prefs = com.example.security.SecurityPreferences(appCtx).getSnapshot()
                com.example.data.LiveSmsEventBus.updateCachedSettings(prefs)
                com.example.service.SimCardManager.detectSimCards(appCtx)
                DevicePerformanceEngine.profile(appCtx)
                BackgroundEngineScheduler.ensureScheduled(appCtx)
                if (prefs.alwaysAwakeEngineEnabled) {
                    com.example.service.AlwaysAwakeEngineService.startIfPermitted(appCtx)
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        runCatching {
            SiriSmsRepository.trimMemoryCache(level)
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
