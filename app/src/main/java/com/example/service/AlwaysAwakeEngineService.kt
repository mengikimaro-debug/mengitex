package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.LiveSmsEventBus
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SmsInstantCache
import com.example.security.LocalBackupManager
import com.example.security.SecurityPreferences
import com.example.security.SmsAdBlockerEngine
import com.example.security.VaultCryptoManager
import com.example.system.DevicePerformanceEngine
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AlwaysAwakeStatus(
    val isServiceRunning: Boolean = false,
    val startedAtMillis: Long = 0L,
    val lastHeartbeatMillis: Long = 0L,
    val liveSyncCycles: Int = 0
)

/**
 * 24/7 Always-Awake Background Guard Foreground Service (`dataSync`).
 *
 * Keeps MengiTex warm and continuously attentive even when the screen turns off
 * or the user switches apps / swipes away the UI:
 * - Maintains live Android Telephony & Contacts ContentObservers in RAM
 * - Keeps `SmsAdBlockerEngine` 4-gram adaptive classifier + settings + contacts warmed for ~1ms hits
 * - Runs fast delta SMS sync & due scheduled SMS checks while staying battery-friendly
 * - Handles Android 14/15 background FGS restrictions & `onTimeout` cleanly without crashing
 */
class AlwaysAwakeEngineService : Service() {

    companion object {
        const val CHANNEL_ALWAYS_AWAKE = "mengitex_always_awake_guard"
        private const val NOTIFICATION_ID = 94101
        private const val ACTION_START = "com.example.action.START_ALWAYS_AWAKE"
        private const val ACTION_STOP = "com.example.action.STOP_ALWAYS_AWAKE"

        private val _status = MutableStateFlow(AlwaysAwakeStatus())
        val status: StateFlow<AlwaysAwakeStatus> = _status.asStateFlow()

        /**
         * Safely brings up the Always-Awake foreground engine.
         * Falls back to an expedited OS JobScheduler wakeup if Android 12–15 blocks
         * background foreground-service starts (e.g., straight from BOOT_COMPLETED).
         */
        fun startIfPermitted(context: Context): Boolean {
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, AlwaysAwakeEngineService::class.java).apply {
                action = ACTION_START
            }
            return try {
                ContextCompat.startForegroundService(appCtx, intent)
                true
            } catch (_: Throwable) {
                // Background start blocked by OS policy right now -> arm expedited job fallback
                runCatching { BackgroundEngineScheduler.scheduleExpeditedWakeup(appCtx) }
                false
            }
        }

        fun stop(context: Context) {
            val appCtx = context.applicationContext
            runCatching {
                appCtx.stopService(Intent(appCtx, AlwaysAwakeEngineService::class.java))
            }
            _status.value = AlwaysAwakeStatus(isServiceRunning = false)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchdogJob: Job? = null
    private var dbBridge: AndroidSystemDbBridge? = null
    private var screenReceiver: BroadcastReceiver? = null

    @Volatile
    private var isDeltaRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val now = System.currentTimeMillis()
        promoteToForeground(isSw = resolveIsSwahiliFast())
        _status.value = AlwaysAwakeStatus(
            isServiceRunning = true,
            startedAtMillis = now,
            lastHeartbeatMillis = now,
            liveSyncCycles = _status.value.liveSyncCycles
        )
        startEnginesInService()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        promoteToForeground(isSw = resolveIsSwahiliFast())
        if (!_status.value.isServiceRunning) {
            val now = System.currentTimeMillis()
            _status.value = _status.value.copy(
                isServiceRunning = true,
                startedAtMillis = if (_status.value.startedAtMillis == 0L) now else _status.value.startedAtMillis,
                lastHeartbeatMillis = now
            )
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        val appCtx = applicationContext
        serviceScope.launch {
            val enabled = runCatching {
                LiveSmsEventBus.cachedSettings?.alwaysAwakeEngineEnabled
                    ?: SecurityPreferences(appCtx).getSnapshot().alwaysAwakeEngineEnabled
            }.getOrDefault(true)
            if (enabled) {
                runCatching { BackgroundEngineScheduler.ensureScheduled(appCtx) }
                runCatching { BackgroundEngineScheduler.scheduleExpeditedWakeup(appCtx) }
            }
        }
    }

    /**
     * Required on Android 15 (API 35+) for `dataSync` foreground services after OS runtime quota.
     * Hands off cleanly to JobScheduler so no RemoteServiceException occurs.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        val appCtx = applicationContext
        runCatching { BackgroundEngineScheduler.scheduleExpeditedWakeup(appCtx) }
        _status.value = _status.value.copy(isServiceRunning = false)
        stopSelf(startId)
        super.onTimeout(startId, fgsType)
    }

    override fun onDestroy() {
        watchdogJob?.cancel()
        runCatching { dbBridge?.stop() }
        screenReceiver?.let { r -> runCatching { applicationContext.unregisterReceiver(r) } }
        screenReceiver = null
        serviceScope.cancel()
        _status.value = _status.value.copy(isServiceRunning = false)
        super.onDestroy()
    }

    private fun resolveIsSwahiliFast(): Boolean {
        val cached = LiveSmsEventBus.cachedSettings?.language
        if (cached != null) return cached == AppLanguage.SW
        return true
    }

    private fun promoteToForeground(isSw: Boolean) {
        val notification = buildSilentGuardNotification(isSw)
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
        }
    }

    private fun buildSilentGuardNotification(isSw: Boolean): Notification {
        ensureGuardChannel(isSw)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isSw) "MengiTex • Ulinzi Macho 24/7" else "MengiTex • 24/7 Guard Active"
        val text = if (isSw) {
            "Inachambua SMS na kuzuia matangazo kiotomatiki kwa kasi"
        } else {
            "Auto-detecting ads & transactions continuously in real time"
        }

        return NotificationCompat.Builder(this, CHANNEL_ALWAYS_AWAKE)
            .setSmallIcon(R.drawable.ic_pop_message)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_DEFERRED)
            .setContentIntent(contentPi)
            .build()
    }

    private fun ensureGuardChannel(isSw: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ALWAYS_AWAKE) != null) return
        val channel = NotificationChannel(
            CHANNEL_ALWAYS_AWAKE,
            if (isSw) "Injini ya Ulinzi 24/7" else "Always-On Protection Engine",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = if (isSw) {
                "Huduma tulivu inayoweka MengiTex macho muda wote kulinda SMS na kuzuia matangazo"
            } else {
                "Silent persistent service keeping MengiTex attentive 24/7"
            }
            enableLights(false)
            enableVibration(false)
            setShowBadge(false)
            setSound(null, null)
        }
        nm.createNotificationChannel(channel)
    }

    private fun startEnginesInService() {
        val appCtx = applicationContext

        // 1. Pre-warm core pipelines in background IO thread
        serviceScope.launch {
            runCatching {
                VaultCryptoManager.bindContext(appCtx)
                SmsAdBlockerEngine.warmModel(appCtx)
                val prefs = SecurityPreferences(appCtx).getSnapshot()
                LiveSmsEventBus.updateCachedSettings(prefs)
                if (!prefs.alwaysAwakeEngineEnabled) {
                    stopSelf()
                    return@launch
                }
                promoteToForeground(prefs.language == AppLanguage.SW)
                val crypto = ChatEngineRuntime.crypto(appCtx)
                val repo = ChatEngineRuntime.repository(appCtx)
                val cachedList = SmsInstantCache.loadInstantSync(appCtx, crypto)
                if (cachedList.isNotEmpty()) {
                    val replied = cachedList
                        .asSequence()
                        .filter { it.direction == MessageDirection.OUTGOING && it.canonicalThreadKey.isNotBlank() }
                        .map { it.canonicalThreadKey }
                        .toSet()
                    SmsAdBlockerEngine.seedConversationBehavior(replied)
                }
                val dbReplied = runCatching { repo.getOutgoingThreadKeysOnce() }.getOrDefault(emptySet())
                if (dbReplied.isNotEmpty()) {
                    SmsAdBlockerEngine.seedConversationBehavior(dbReplied)
                }
                if (ContactsLoader.hasContactsPermission(appCtx)) {
                    val contacts = runCatching { ContactsLoader.loadDeviceContacts(appCtx) }.getOrDefault(emptyList())
                    if (contacts.isNotEmpty()) LiveSmsEventBus.updateContactsIndex(contacts)
                }
                RcsChatEngine.ensureNetworkMonitorStarted(appCtx)
                BackgroundEngineScheduler.ensureScheduled(appCtx)
                DevicePerformanceEngine.profile(appCtx)
            }
        }

        // 2. Keep live System SMS & Contacts observers running continuously inside service
        val bridge = AndroidSystemDbBridge(
            context = appCtx,
            scope = serviceScope,
            onSystemSmsChanged = { runQuickDeltaSync("observer") },
            onSystemContactsChanged = {
                serviceScope.launch {
                    if (ContactsLoader.hasContactsPermission(appCtx)) {
                        val contacts = runCatching { ContactsLoader.loadDeviceContacts(appCtx) }
                            .getOrDefault(emptyList())
                        if (contacts.isNotEmpty()) LiveSmsEventBus.updateContactsIndex(contacts)
                    }
                }
            }
        )
        dbBridge = bridge
        bridge.startOrRefresh()

        // 3. Refresh immediately when screen wakes / unlocks
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                bridge.startOrRefresh()
                runQuickDeltaSync("screen_wake")
            }
        }
        screenReceiver = receiver
        ContextCompat.registerReceiver(appCtx, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        // 4. Lightweight 90-second heartbeat watchdog (checks overdue scheduled SMS & keeps OS bridge hot)
        watchdogJob = serviceScope.launch {
            while (isActive) {
                delay(90_000L)
                _status.value = _status.value.copy(
                    isServiceRunning = true,
                    lastHeartbeatMillis = System.currentTimeMillis()
                )
                runCatching {
                    val prefs = LiveSmsEventBus.cachedSettings ?: SecurityPreferences(appCtx).getSnapshot().also {
                        LiveSmsEventBus.updateCachedSettings(it)
                    }
                    if (!prefs.alwaysAwakeEngineEnabled) {
                        stopSelf()
                        return@launch
                    }
                    checkDueScheduledSms(appCtx, prefs)
                    bridge.startOrRefresh()
                }
            }
        }
    }

    private suspend fun checkDueScheduledSms(
        appCtx: Context,
        prefs: com.example.security.SecuritySettings
    ) {
        val repo = ChatEngineRuntime.repository(appCtx)
        val due = runCatching { repo.getDueScheduledMessages() }.getOrDefault(emptyList())
        if (due.isEmpty()) return
        val crypto = ChatEngineRuntime.crypto(appCtx)
        for (msg in due) {
            val sendingNote = "Ratiba imetumwa (Always-Awake) • ${msg.simSlotLabel}"
            repo.updateMessageStatus(msg.id, MessageStatus.SENDING, sendingNote)
            SmsInstantCache.prependMessage(
                appCtx,
                crypto,
                msg.copy(status = MessageStatus.SENDING, statusNote = sendingNote, timestamp = System.currentTimeMillis())
            )
            LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.SENDING, sendingNote)

            val res = SmsDispatchManager.sendMultipartSms(
                context = appCtx,
                messageId = msg.id,
                phoneNumber = msg.phoneNumber,
                body = msg.body,
                simSubId = msg.simSubId,
                requestDeliveryReport = prefs.deliveryReportsEnabled
            )
            if (res.isFailure) {
                val failNote = res.exceptionOrNull()?.message ?: "Imeshindwa kutuma"
                repo.updateMessageStatus(msg.id, MessageStatus.FAILED, failNote)
                SmsInstantCache.updateMessageStatus(appCtx, crypto, msg.id, MessageStatus.FAILED, failNote)
                LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.FAILED, failNote)
            }
        }
    }

    private fun runQuickDeltaSync(reason: String) {
        if (isDeltaRunning || com.example.data.SiriSmsRepository.isBulkWriteActive()) return
        val appCtx = applicationContext
        serviceScope.launch {
            if (isDeltaRunning || com.example.data.SiriSmsRepository.isBulkWriteActive()) return@launch
            isDeltaRunning = true
            try {
                val backupManager = LocalBackupManager(appCtx)
                if (!backupManager.hasReadSmsPermission()) return@launch
                val prefs = LiveSmsEventBus.cachedSettings ?: SecurityPreferences(appCtx).getSnapshot().also {
                    LiveSmsEventBus.updateCachedSettings(it)
                }
                val repo = ChatEngineRuntime.repository(appCtx)
                val crypto = ChatEngineRuntime.crypto(appCtx)
                runCatching { com.example.data.DeletedSmsTombstoneStore.bindContext(appCtx) }
                val latestTs = repo.getLatestActiveTimestampOnce() ?: 0L
                val sinceTs = if (latestTs > 3L * 60L * 60L * 1000L) latestTs - 3L * 60L * 60L * 1000L else 0L
                val contacts = if (ContactsLoader.hasContactsPermission(appCtx) && !LiveSmsEventBus.isContactsCacheWarmed) {
                    runCatching { ContactsLoader.loadDeviceContacts(appCtx) }.getOrDefault(emptyList()).also {
                        if (it.isNotEmpty()) LiveSmsEventBus.updateContactsIndex(it)
                    }
                } else {
                    emptyList()
                }
                var syncedAny = false
                var session: com.example.data.SiriSmsRepository.StreamingImportSession? = null
                backupManager.streamSystemDeviceSms(
                    batchSize = 150,
                    minTimestampMillis = sinceTs,
                    includeMms = false
                ) { chunk, _ ->
                    if (chunk.isEmpty()) return@streamSystemDeviceSms
                    val activeSession = session ?: repo.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = contacts,
                        autoBlockAdsEnabled = prefs.autoBlockAdsEnabled,
                        whitelistedSenders = prefs.whitelistedAdSenders,
                        isEnglish = prefs.language == AppLanguage.EN,
                        sinceTimestampMillis = sinceTs
                    ).also { session = it }
                    val added = repo.ingestStreamingBatch(activeSession, chunk, "Always-Awake ($reason)")
                    if (added > 0) syncedAny = true
                }
                if (syncedAny) {
                    val recent = repo.getRecentActiveMessagesOnce(120)
                    if (recent.isNotEmpty()) {
                        SmsInstantCache.mergeNewMessagesAndPersist(appCtx, crypto, recent)
                    }
                    SiriSmsDatabase.checkpointWalSafely(appCtx)
                    LiveSmsEventBus.emitSystemSyncSignal(reason)
                }
                _status.value = _status.value.copy(
                    lastHeartbeatMillis = System.currentTimeMillis(),
                    liveSyncCycles = _status.value.liveSyncCycles + 1
                )
            } catch (_: Throwable) {
                // Resilient 24/7 operation across OEMs
            } finally {
                isDeltaRunning = false
            }
        }
    }
}
