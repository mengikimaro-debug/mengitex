package com.example.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.ContactsContract
import android.provider.Telephony
import androidx.core.content.ContextCompat
import com.example.system.DevicePerformanceEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Live Android System <-> Internal Room Database Bridge.
 *
 * Observes both Android's Telephony SMS ContentProvider AND ContactsContract ContentProvider
 * with hardware-adaptive debouncing from [DevicePerformanceEngine], keeping MengiTex's
 * encrypted SQLite/Room database synchronized in real time with the phone's Android system.
 */
class AndroidSystemDbBridge(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onSystemSmsChanged: () -> Unit,
    private val onSystemContactsChanged: () -> Unit
) {
    companion object {
        @Volatile
        private var suppressSmsObserverUntilElapsedMs: Long = 0L

        /**
         * Temporarily suppresses self-triggered Telephony ContentObserver echoes when MengiTex
         * itself writes an outgoing/delivered/incoming row to Android's Telephony provider,
         * preventing redundant 6-hour delta sync storms right in the middle of active chatting.
         */
        fun markSelfSmsProviderWrite(windowMs: Long = 1_800L) {
            val now = runCatching { SystemClock.elapsedRealtime() }.getOrDefault(0L)
            if (now > 0L) {
                val target = now + windowMs.coerceIn(300L, 5_000L)
                if (target > suppressSmsObserverUntilElapsedMs) {
                    suppressSmsObserverUntilElapsedMs = target
                }
            }
        }

        private fun isWithinSelfWriteSuppressionWindow(): Boolean {
            val until = suppressSmsObserverUntilElapsedMs
            if (until <= 0L) return false
            val now = runCatching { SystemClock.elapsedRealtime() }.getOrDefault(0L)
            return now in 1L..until
        }
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var smsObserver: ContentObserver? = null
    private var contactsObserver: ContentObserver? = null
    private var smsDebounceJob: Job? = null
    private var contactsDebounceJob: Job? = null

    @Volatile
    var isSmsBridgeActive: Boolean = false
        private set

    @Volatile
    var isContactsBridgeActive: Boolean = false
        private set

    /**
     * Registers or refreshes Android OS ContentObservers based on currently granted permissions.
     * Safe to call multiple times (e.g., on startup and right after user grants runtime permissions).
     */
    @Synchronized
    fun startOrRefresh() {
        val hasReadSms = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        val hasReadContacts = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (hasReadSms && smsObserver == null) {
            runCatching {
                val obs = object : ContentObserver(mainHandler) {
                    override fun onChange(selfChange: Boolean) {
                        super.onChange(selfChange)
                        if (selfChange || isWithinSelfWriteSuppressionWindow()) {
                            return
                        }
                        val debounceMs = DevicePerformanceEngine.currentOrDefault()
                            .systemObserverDebounceMs
                            .coerceIn(220L, 450L)
                        smsDebounceJob?.cancel()
                        smsDebounceJob = scope.launch {
                            delay(debounceMs)
                            if (!isWithinSelfWriteSuppressionWindow()) {
                                onSystemSmsChanged()
                            }
                        }
                    }
                }
                appContext.contentResolver.registerContentObserver(
                    Telephony.Sms.CONTENT_URI,
                    true,
                    obs
                )
                runCatching {
                    appContext.contentResolver.registerContentObserver(
                        Telephony.MmsSms.CONTENT_URI,
                        true,
                        obs
                    )
                }
                smsObserver = obs
                isSmsBridgeActive = true
            }.onFailure {
                isSmsBridgeActive = false
            }
        } else if (!hasReadSms && smsObserver != null) {
            smsObserver?.let { obs ->
                runCatching { appContext.contentResolver.unregisterContentObserver(obs) }
            }
            smsObserver = null
            isSmsBridgeActive = false
        }

        if (hasReadContacts && contactsObserver == null) {
            runCatching {
                val obs = object : ContentObserver(mainHandler) {
                    override fun onChange(selfChange: Boolean) {
                        super.onChange(selfChange)
                        val debounceMs = (DevicePerformanceEngine.currentOrDefault().systemObserverDebounceMs * 3L)
                            .coerceAtLeast(350L)
                        contactsDebounceJob?.cancel()
                        contactsDebounceJob = scope.launch {
                            delay(debounceMs)
                            onSystemContactsChanged()
                        }
                    }
                }
                appContext.contentResolver.registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI,
                    true,
                    obs
                )
                contactsObserver = obs
                isContactsBridgeActive = true
            }.onFailure {
                isContactsBridgeActive = false
            }
        } else if (!hasReadContacts && contactsObserver != null) {
            contactsObserver?.let { obs ->
                runCatching { appContext.contentResolver.unregisterContentObserver(obs) }
            }
            contactsObserver = null
            isContactsBridgeActive = false
        }
    }

    @Synchronized
    fun stop() {
        smsDebounceJob?.cancel()
        contactsDebounceJob?.cancel()
        smsDebounceJob = null
        contactsDebounceJob = null
        smsObserver?.let { obs ->
            runCatching { appContext.contentResolver.unregisterContentObserver(obs) }
        }
        contactsObserver?.let { obs ->
            runCatching { appContext.contentResolver.unregisterContentObserver(obs) }
        }
        smsObserver = null
        contactsObserver = null
        isSmsBridgeActive = false
        isContactsBridgeActive = false
    }
}
