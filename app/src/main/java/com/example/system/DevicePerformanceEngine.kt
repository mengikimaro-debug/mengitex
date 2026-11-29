package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import kotlin.math.roundToInt

/**
 * Adaptive hardware performance tier automatically calibrated to each phone's real RAM,
 * CPU core count, Android Go / Low-RAM flag, and power-save state.
 *
 * Ensures MengiTex runs smoothly without OOM/lag on 1–2 GB entry-level phones
 * while unlocking maximum SQLite throughput, RAM caching, and multi-core parallelism on flagship phones.
 */
enum class PerformanceTier(
    val code: String,
    val labelSw: String,
    val labelEn: String
) {
    LITE("LITE", "Nyepesi (Lite)", "Lite"),
    BALANCED("BALANCED", "Wastani (Balanced)", "Balanced"),
    PERFORMANCE("PERFORMANCE", "Kasi (Performance)", "Performance"),
    ULTRA("ULTRA", "Kasi Juu (Ultra)", "Ultra")
}

data class DevicePerformanceProfile(
    val tier: PerformanceTier = PerformanceTier.BALANCED,
    val totalRamMb: Long = 4096L,
    val availRamMb: Long = 1536L,
    val memoryClassMb: Int = 256,
    val cpuCores: Int = 4,
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val androidVersionLabel: String = "Android ${Build.VERSION.RELEASE ?: ""}".trim(),
    val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
    val isLowRamDevice: Boolean = false,
    val isSystemLowMemory: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    // SQLite WAL adaptive tuning
    val sqliteCacheSizeKb: Int = -8192,
    val sqliteMmapBytes: Long = 16L * 1024L * 1024L,
    val walAutoCheckpointPages: Int = 1000,
    val sqliteBusyTimeoutMs: Int = 5000,
    // Repository & Engine adaptive limits
    val activeMessagesObserveLimit: Int = 3000,
    val decryptCacheMaxEntries: Int = 20_000,
    val cursorPageSize: Int = 1500,
    val parallelWorkerCount: Int = 2,
    val systemSyncBatchSize: Int = 300,
    val initialHydrationLimit: Int = 180,
    val systemObserverDebounceMs: Long = 180L,
    val enableRichVisualEffects: Boolean = true
) {
    val totalRamGbDisplay: String
        get() {
            val gb = totalRamMb / 1024.0
            return if (gb >= 1.0) {
                val rounded = (gb * 10.0).roundToInt() / 10.0
                if (rounded % 1.0 == 0.0) "${rounded.toInt()} GB" else "$rounded GB"
            } else {
                "$totalRamMb MB"
            }
        }

    val availRamGbDisplay: String
        get() {
            val gb = availRamMb / 1024.0
            return if (gb >= 1.0) {
                val rounded = (gb * 10.0).roundToInt() / 10.0
                if (rounded % 1.0 == 0.0) "${rounded.toInt()} GB" else "$rounded GB"
            } else {
                "$availRamMb MB"
            }
        }
}

object DevicePerformanceEngine {

    @Volatile
    private var cachedProfile: DevicePerformanceProfile? = null

    @Volatile
    private var lastSampledAtMillis: Long = 0L

    private const val CACHE_TTL_MS = 15_000L

    /**
     * Returns the current device performance profile, caching for 15s for zero-overhead calls.
     */
    fun profile(context: Context): DevicePerformanceProfile {
        val now = System.currentTimeMillis()
        val existing = cachedProfile
        if (existing != null && (now - lastSampledAtMillis) < CACHE_TTL_MS) {
            return existing
        }
        return refresh(context)
    }

    /**
     * Returns last known profile without requiring a Context (safe fallback before init).
     */
    fun currentOrDefault(): DevicePerformanceProfile = cachedProfile ?: DevicePerformanceProfile()

    /**
     * Actively inspects real Android hardware telemetry (ActivityManager, PowerManager, Runtime)
     * and computes fresh SQLite + concurrency + memory limits for this specific phone.
     */
    fun refresh(context: Context): DevicePerformanceProfile {
        val appCtx = context.applicationContext
        val am = appCtx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager

        val memInfo = ActivityManager.MemoryInfo()
        val hasMemInfo = runCatching {
            am?.getMemoryInfo(memInfo)
            am != null
        }.getOrDefault(false)

        val totalRamMb = if (hasMemInfo && memInfo.totalMem > 0L) {
            (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(512L)
        } else {
            // Fallback heuristic from heap memoryClass
            val cls = runCatching { am?.memoryClass ?: 192 }.getOrDefault(192)
            (cls.toLong() * 16L).coerceIn(1024L, 8192L)
        }
        val availRamMb = if (hasMemInfo && memInfo.availMem > 0L) {
            (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(64L)
        } else {
            (totalRamMb / 3L).coerceAtLeast(256L)
        }
        val isLowRamDevice = runCatching { am?.isLowRamDevice ?: false }.getOrDefault(false)
        val isSystemLowMemory = hasMemInfo && memInfo.lowMemory
        val memoryClassMb = runCatching { am?.memoryClass ?: 192 }.getOrDefault(192)
        val cpuCores = Runtime.getRuntime().availableProcessors().coerceIn(1, 16)
        val isPowerSaveMode = runCatching { pm?.isPowerSaveMode ?: false }.getOrDefault(false)

        // Determine hardware tier based on real device specs
        val baseTier = when {
            isLowRamDevice || isSystemLowMemory || totalRamMb <= 3200L || memoryClassMb <= 128 -> {
                PerformanceTier.LITE
            }
            totalRamMb <= 5600L || cpuCores <= 4 -> {
                PerformanceTier.BALANCED
            }
            totalRamMb <= 7800L || cpuCores <= 6 -> {
                PerformanceTier.PERFORMANCE
            }
            else -> {
                PerformanceTier.ULTRA
            }
        }

        // Gently step down worker pressure if device is currently in battery saver or tight free RAM
        val effectiveTier = when {
            isSystemLowMemory || availRamMb < 350L -> PerformanceTier.LITE
            isPowerSaveMode && baseTier == PerformanceTier.ULTRA -> PerformanceTier.PERFORMANCE
            isPowerSaveMode && baseTier == PerformanceTier.PERFORMANCE -> PerformanceTier.BALANCED
            else -> baseTier
        }

        val cleanManufacturer = Build.MANUFACTURER.orEmpty().trim().replaceFirstChar { it.uppercaseChar() }
        val cleanModel = Build.MODEL.orEmpty().trim()
        val displayModel = if (cleanModel.startsWith(cleanManufacturer, ignoreCase = true)) {
            cleanModel
        } else {
            "$cleanManufacturer $cleanModel".trim()
        }.ifBlank { "Android Device" }

        val computed = when (effectiveTier) {
            PerformanceTier.LITE -> DevicePerformanceProfile(
                tier = PerformanceTier.LITE,
                totalRamMb = totalRamMb,
                availRamMb = availRamMb,
                memoryClassMb = memoryClassMb,
                cpuCores = cpuCores,
                sdkInt = Build.VERSION.SDK_INT,
                androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
                deviceModel = displayModel,
                isLowRamDevice = isLowRamDevice,
                isSystemLowMemory = isSystemLowMemory,
                isPowerSaveMode = isPowerSaveMode,
                sqliteCacheSizeKb = -4096, // 4 MB SQLite page cache (safe on 1-3 GB phones)
                sqliteMmapBytes = 0L, // Zero mmap overhead on low-RAM phones
                walAutoCheckpointPages = 500,
                sqliteBusyTimeoutMs = 6000,
                activeMessagesObserveLimit = 1800,
                decryptCacheMaxEntries = 3_500,
                cursorPageSize = 800,
                parallelWorkerCount = 1,
                systemSyncBatchSize = 150,
                initialHydrationLimit = 80,
                systemObserverDebounceMs = 320L,
                enableRichVisualEffects = false
            )

            PerformanceTier.BALANCED -> DevicePerformanceProfile(
                tier = PerformanceTier.BALANCED,
                totalRamMb = totalRamMb,
                availRamMb = availRamMb,
                memoryClassMb = memoryClassMb,
                cpuCores = cpuCores,
                sdkInt = Build.VERSION.SDK_INT,
                androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
                deviceModel = displayModel,
                isLowRamDevice = isLowRamDevice,
                isSystemLowMemory = isSystemLowMemory,
                isPowerSaveMode = isPowerSaveMode,
                sqliteCacheSizeKb = -8192, // 8 MB SQLite page cache
                sqliteMmapBytes = 16L * 1024L * 1024L, // 16 MB mmap
                walAutoCheckpointPages = 1000,
                sqliteBusyTimeoutMs = 5000,
                activeMessagesObserveLimit = 3500,
                decryptCacheMaxEntries = 24_000,
                cursorPageSize = 1500,
                parallelWorkerCount = cpuCores.coerceIn(2, 3),
                systemSyncBatchSize = 300,
                initialHydrationLimit = 180,
                systemObserverDebounceMs = 160L,
                enableRichVisualEffects = !isPowerSaveMode
            )

            PerformanceTier.PERFORMANCE -> DevicePerformanceProfile(
                tier = PerformanceTier.PERFORMANCE,
                totalRamMb = totalRamMb,
                availRamMb = availRamMb,
                memoryClassMb = memoryClassMb,
                cpuCores = cpuCores,
                sdkInt = Build.VERSION.SDK_INT,
                androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
                deviceModel = displayModel,
                isLowRamDevice = isLowRamDevice,
                isSystemLowMemory = isSystemLowMemory,
                isPowerSaveMode = isPowerSaveMode,
                sqliteCacheSizeKb = -16384, // 16 MB SQLite page cache
                sqliteMmapBytes = 64L * 1024L * 1024L, // 64 MB mmap
                walAutoCheckpointPages = 2000,
                sqliteBusyTimeoutMs = 5000,
                activeMessagesObserveLimit = 5000,
                decryptCacheMaxEntries = 90_000,
                cursorPageSize = 3000,
                parallelWorkerCount = cpuCores.coerceIn(2, 5),
                systemSyncBatchSize = 500,
                initialHydrationLimit = 320,
                systemObserverDebounceMs = 75L,
                enableRichVisualEffects = !isPowerSaveMode
            )

            PerformanceTier.ULTRA -> DevicePerformanceProfile(
                tier = PerformanceTier.ULTRA,
                totalRamMb = totalRamMb,
                availRamMb = availRamMb,
                memoryClassMb = memoryClassMb,
                cpuCores = cpuCores,
                sdkInt = Build.VERSION.SDK_INT,
                androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
                deviceModel = displayModel,
                isLowRamDevice = isLowRamDevice,
                isSystemLowMemory = isSystemLowMemory,
                isPowerSaveMode = isPowerSaveMode,
                sqliteCacheSizeKb = -32768, // 32 MB SQLite page cache for instant queries
                sqliteMmapBytes = 128L * 1024L * 1024L, // 128 MB mmap
                walAutoCheckpointPages = 4000,
                sqliteBusyTimeoutMs = 4000,
                activeMessagesObserveLimit = 6500,
                decryptCacheMaxEntries = 250_000,
                cursorPageSize = 4000,
                parallelWorkerCount = cpuCores.coerceIn(4, 8),
                systemSyncBatchSize = 750,
                initialHydrationLimit = 450,
                systemObserverDebounceMs = 30L,
                enableRichVisualEffects = !isPowerSaveMode
            )
        }

        cachedProfile = computed
        lastSampledAtMillis = System.currentTimeMillis()
        return computed
    }
}
