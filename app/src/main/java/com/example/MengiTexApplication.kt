package com.example

import android.app.Application
import com.example.service.BackgroundEngineScheduler
import com.example.system.DevicePerformanceEngine

/**
 * Process-level Application entry point.
 * Ensures hardware performance profiling and persistent Android OS background jobs
 * are always armed whenever the OS wakes MengiTex (via Activity, SMS Receiver, Alarm, or Boot).
 */
class MengiTexApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        runCatching {
            DevicePerformanceEngine.profile(this)
            BackgroundEngineScheduler.ensureScheduled(this)
        }
    }
}
