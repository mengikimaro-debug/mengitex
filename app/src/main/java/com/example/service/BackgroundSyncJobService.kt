package com.example.service

import android.Manifest
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.ContactsContract
import android.provider.Settings
import android.provider.Telephony
import androidx.core.content.ContextCompat
import com.example.data.LiveSmsEventBus
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SiriSmsRepository
import com.example.data.SmsInstantCache
import com.example.security.HiddenVaultLogger
import com.example.security.LocalBackupManager
import com.example.security.SecurityPreferences
import com.example.security.VaultCryptoManager
import com.example.system.DevicePerformanceEngine
import com.example.system.PerformanceTier
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

data class BackgroundEngineStatus(
    val isPeriodicJobScheduled: Boolean = false,
    val isContentTriggerArmed: Boolean = false,
    val isBatteryUnrestricted: Boolean = false,
    val isAlwaysAwakeServiceRunning: Boolean = false,
    val periodicIntervalMinutes: Int = 30
)

/**
 * Schedules OS-level persistent background work via Android's native JobScheduler so MengiTex
 * continues receiving, syncing, filtering SMS, dispatching scheduled messages, and keeping its
 * encrypted Room database healthy even when the user closes/swipes the app away or reboots the phone.
 */
object BackgroundEngineScheduler {

    const val JOB_ID_PERIODIC_SYNC = 9101
    const val JOB_ID_CONTENT_TRIGGER = 9102
    const val JOB_ID_EXPEDITED_WAKEUP = 9103

    fun getAdaptiveIntervalMinutes(context: Context): Int {
        return when (DevicePerformanceEngine.profile(context).tier) {
            PerformanceTier.LITE -> 60
            PerformanceTier.BALANCED -> 30
            PerformanceTier.PERFORMANCE -> 15
            PerformanceTier.ULTRA -> 15
        }
    }

    /**
     * Ensures both the reboot-persistent periodic background job AND the OS-monitored
     * Telephony/Contacts content-trigger job are armed.
     */
    fun ensureScheduled(context: Context, forceReschedulePeriodic: Boolean = false) {
        val appCtx = context.applicationContext
        val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val component = ComponentName(appCtx, BackgroundSyncJobService::class.java)

        // 1. Reboot-persistent periodic background sync & scheduled SMS safety net
        val existingPeriodic = scheduler.getPendingJob(JOB_ID_PERIODIC_SYNC)
        if (existingPeriodic == null || forceReschedulePeriodic) {
            val intervalMs = (getAdaptiveIntervalMinutes(appCtx) * 60_000L)
                .coerceAtLeast(JobInfo.getMinPeriodMillis())
            val flexMs = (intervalMs / 3L).coerceAtLeast(JobInfo.getMinFlexMillis())
            val periodicBuilder = JobInfo.Builder(JOB_ID_PERIODIC_SYNC, component)
                .setPersisted(true) // Survives phone reboot & app force-swipe!
                .setPeriodic(intervalMs, flexMs)
                .setRequiresBatteryNotLow(false)
                .setRequiresCharging(false)
            runCatching { scheduler.schedule(periodicBuilder.build()) }
        }

        // 2. Real-time Android OS System Server content trigger (fires even while app process is OFF!)
        scheduleContentTriggerJob(appCtx, scheduler, component)
    }

    internal fun scheduleContentTriggerJob(
        appCtx: Context,
        scheduler: JobScheduler? = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler,
        component: ComponentName = ComponentName(appCtx, BackgroundSyncJobService::class.java)
    ) {
        val js = scheduler ?: return
        val hasReadSms = ContextCompat.checkSelfPermission(
            appCtx,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        val hasReadContacts = ContextCompat.checkSelfPermission(
            appCtx,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasReadSms && !hasReadContacts) return

        val builder = JobInfo.Builder(JOB_ID_CONTENT_TRIGGER, component)
            .setTriggerContentUpdateDelay(1_500L)
            .setTriggerContentMaxDelay(6_000L)

        if (hasReadSms) {
            builder.addTriggerContentUri(
                JobInfo.TriggerContentUri(
                    Telephony.Sms.CONTENT_URI,
                    JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS
                )
            )
        }
        if (hasReadContacts) {
            builder.addTriggerContentUri(
                JobInfo.TriggerContentUri(
                    ContactsContract.Contacts.CONTENT_URI,
                    JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS
                )
            )
        }

        runCatching { js.schedule(builder.build()) }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return false
        return runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false)
    }

    /**
     * Opens standard Android Battery Optimization settings (Google Play Policy-compliant,
     * no restricted REQUEST_IGNORE_BATTERY_OPTIMIZATIONS permission needed) so the user
     * can choose "Unrestricted" on aggressive OEM devices (Xiaomi, Tecno, Infinix, Samsung).
     */
    fun openBatterySettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }
    }

    fun scheduleExpeditedWakeup(context: Context) {
        val appCtx = context.applicationContext
        val js = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val component = ComponentName(appCtx, BackgroundSyncJobService::class.java)
        val builder = JobInfo.Builder(JOB_ID_EXPEDITED_WAKEUP, component)
            .setPersisted(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setExpedited(true)
        } else {
            builder.setOverrideDeadline(5_000L)
        }
        runCatching { js.schedule(builder.build()) }
    }

    fun getStatus(context: Context): BackgroundEngineStatus {
        val appCtx = context.applicationContext
        val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
        val periodicScheduled = runCatching {
            scheduler?.getPendingJob(JOB_ID_PERIODIC_SYNC) != null
        }.getOrDefault(false)
        val triggerArmed = runCatching {
            scheduler?.getPendingJob(JOB_ID_CONTENT_TRIGGER) != null
        }.getOrDefault(false)
        return BackgroundEngineStatus(
            isPeriodicJobScheduled = periodicScheduled,
            isContentTriggerArmed = triggerArmed,
            isBatteryUnrestricted = isIgnoringBatteryOptimizations(appCtx),
            isAlwaysAwakeServiceRunning = AlwaysAwakeEngineService.status.value.isServiceRunning,
            periodicIntervalMinutes = getAdaptiveIntervalMinutes(appCtx)
        )
    }
}

/**
 * Headless Android OS JobService executed even when MengiTex is closed/swiped off.
 * Handles:
 *  - Due scheduled SMS dispatch (backup safety net for Doze-delayed alarms)
 *  - Incremental Android Telephony SMS -> Encrypted Room DB delta sync
 *  - Contacts sync metadata refresh
 *  - Lightweight SQLite WAL checkpoint & optimize
 */
class BackgroundSyncJobService : JobService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val appCtx = applicationContext
        val isContentTrigger = params.jobId == BackgroundEngineScheduler.JOB_ID_CONTENT_TRIGGER

        activeJob = serviceScope.launch {
            try {
                runBackgroundEngineCycle(appCtx, isContentTrigger)
            } catch (_: Throwable) {
                // Keep background cycle crash-proof on every OEM Android version
            } finally {
                if (isContentTrigger) {
                    // Re-arm OS content trigger immediately so the NEXT background SMS/Contact change wakes us again
                    BackgroundEngineScheduler.scheduleContentTriggerJob(appCtx)
                }
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        activeJob?.cancel()
        if (params.jobId == BackgroundEngineScheduler.JOB_ID_CONTENT_TRIGGER) {
            BackgroundEngineScheduler.scheduleContentTriggerJob(applicationContext)
        }
        return true
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private suspend fun runBackgroundEngineCycle(appCtx: Context, isContentTrigger: Boolean) {
        val profile = DevicePerformanceEngine.refresh(appCtx)
        VaultCryptoManager.bindContext(appCtx)
        com.example.security.SmsAdBlockerEngine.warmModel(appCtx)
        val prefs = SecurityPreferences(appCtx).getSnapshot()
        LiveSmsEventBus.updateCachedSettings(prefs)
        if (prefs.alwaysAwakeEngineEnabled && !AlwaysAwakeEngineService.status.value.isServiceRunning) {
            AlwaysAwakeEngineService.startIfPermitted(appCtx)
        }
        if (SiriSmsRepository.isBulkWriteActive()) return
        val crypto = ChatEngineRuntime.crypto(appCtx)
        val repo = ChatEngineRuntime.repository(appCtx).also { it.updatePerformanceProfile(profile) }
        val backupManager = LocalBackupManager(appCtx)
        runCatching { com.example.data.PinnedItemsStore.ensureLoaded(appCtx) }
        runCatching { com.example.data.MessageReactionStore.ensureLoaded(appCtx) }
        runCatching { com.example.data.DeletedSmsTombstoneStore.bindContext(appCtx) }

        // 1. Dispatch any overdue Scheduled SMS whose alarm may have been deferred by Doze
        val dueScheduled = runCatching { repo.getDueScheduledMessages() }.getOrDefault(emptyList())
        dueScheduled.forEach { msg ->
            val sendingNote = "Ratiba imetumwa kiotomatiki (Background) • ${msg.simSlotLabel}"
            repo.updateMessageStatus(msg.id, MessageStatus.SENDING, sendingNote)
            SmsInstantCache.prependMessage(
                appCtx,
                crypto,
                msg.copy(status = MessageStatus.SENDING, statusNote = sendingNote, timestamp = System.currentTimeMillis())
            )
            LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.SENDING, sendingNote)

            val sendResult = SmsDispatchManager.sendMultipartSms(
                context = appCtx,
                messageId = msg.id,
                phoneNumber = msg.phoneNumber,
                body = msg.body,
                simSubId = msg.simSubId,
                requestDeliveryReport = prefs.deliveryReportsEnabled
            )
            if (sendResult.isFailure) {
                val note = sendResult.exceptionOrNull()?.message ?: "Imeshindwa kutuma (Background)"
                repo.updateMessageStatus(msg.id, MessageStatus.FAILED, note)
                SmsInstantCache.updateMessageStatus(appCtx, crypto, msg.id, MessageStatus.FAILED, note)
                LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.FAILED, note)
            }
        }

        // 2. Sync newly arrived/sent Android system SMS into MengiTex's encrypted Room database
        if (SiriSmsRepository.isBulkWriteActive()) return
        var systemContactsCount: Int? = null
        val contacts = if (ContactsLoader.hasContactsPermission(appCtx)) {
            runCatching { ContactsLoader.loadDeviceContacts(appCtx) }.getOrDefault(emptyList()).also {
                systemContactsCount = it.size
                LiveSmsEventBus.updateContactsIndex(it)
            }
        } else {
            emptyList()
        }

        var syncedSms = false
        if (backupManager.hasReadSmsPermission() && !SiriSmsRepository.isBulkWriteActive()) {
            val latestTs = repo.getLatestActiveTimestampOnce() ?: 0L
            val sinceTs = if (latestTs > 6L * 60L * 60L * 1000L) latestTs - 6L * 60L * 60L * 1000L else 0L
            val batchSize = profile.systemSyncBatchSize.coerceIn(100, 400)
            var session: SiriSmsRepository.StreamingImportSession? = null
            runCatching {
                backupManager.streamSystemDeviceSms(
                    batchSize = batchSize,
                    minTimestampMillis = sinceTs,
                    includeMms = false
                ) { chunk, _ ->
                    if (chunk.isEmpty() || SiriSmsRepository.isBulkWriteActive()) return@streamSystemDeviceSms
                    val activeSession = session ?: repo.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = contacts,
                        autoBlockAdsEnabled = prefs.autoBlockAdsEnabled,
                        whitelistedSenders = prefs.whitelistedAdSenders,
                        isEnglish = prefs.language == AppLanguage.EN,
                        sinceTimestampMillis = sinceTs
                    ).also { session = it }
                    repo.ingestStreamingBatch(activeSession, chunk, "Background Sync")
                    syncedSms = true
                }
            }
        }

        if (syncedSms && !SiriSmsRepository.isBulkWriteActive()) {
            runCatching {
                // Merge newly synced SMS into existing cache WITHOUT truncating cached history!
                val recentSlice = repo.getRecentActiveMessagesOnce(500)
                if (recentSlice.isNotEmpty()) {
                    SmsInstantCache.mergeNewMessagesAndPersist(appCtx, crypto, recentSlice)
                }
                SiriSmsDatabase.checkpointWalSafely(appCtx)
            }
        }

        // 3. Lightweight periodic maintenance (skip heavy XML vault rewrites & disabled network monitors)
        if (!isContentTrigger && !SiriSmsRepository.isBulkWriteActive()) {
            runCatching {
                SiriSmsDatabase.checkpointWalSafely(appCtx)
                runCatching { GithubUpdateChecker.pruneStaleDownloadArtifacts(appCtx) }
                if (prefs.rcsChatEnabled) {
                    runCatching { RcsChatEngine.refreshNetworkSnapshot(appCtx) }
                }
                if (prefs.githubAutoCheckUpdates && !GithubUpdateChecker.isAutoUpdateActive()) {
                    val netSnapshot = runCatching { RcsChatEngine.refreshNetworkSnapshot(appCtx) }.getOrNull()
                    if (netSnapshot?.isDataOnline == true) {
                        runCatching {
                            val checkRes = GithubUpdateChecker.checkLatestRelease(
                                context = appCtx,
                                rawRepoInput = prefs.githubUpdateRepo,
                                channel = prefs.githubUpdateChannel
                            )
                            if (checkRes is GithubUpdateCheckResult.Success) {
                                val rel = checkRes.latestRelease
                                runCatching {
                                    SecurityPreferences(appCtx).saveGithubReleaseCheckSnapshot(
                                        checkedMillis = System.currentTimeMillis(),
                                        latestTag = rel.tagName,
                                        releaseName = rel.releaseName,
                                        releaseNotes = rel.bodyNotes,
                                        releaseUrl = rel.htmlUrl,
                                        apkUrl = rel.apkAssetUrl.orEmpty(),
                                        apkName = rel.apkAssetName.orEmpty(),
                                        apkSizeBytes = rel.apkSizeBytes,
                                        publishedAt = rel.publishedAt
                                    )
                                }
                                val apkUrl = rel.apkAssetUrl.orEmpty()
                                val hasValidApk = apkUrl.startsWith("https://", ignoreCase = true) ||
                                    apkUrl.startsWith("http://", ignoreCase = true)
                                if (checkRes.isNewerAvailable &&
                                    hasValidApk &&
                                    GithubUpdateChecker.canRequestPackageInstalls(appCtx) &&
                                    !GithubUpdateChecker.hasAutoTriggeredForTag(rel.tagName)
                                ) {
                                    GithubUpdateChecker.performAutoSystemUpdate(appCtx, rel)
                                }
                            }
                        }
                    }
                }
                repo.recordSystemSyncState(
                    context = appCtx,
                    smsSynced = syncedSms,
                    contactsSynced = systemContactsCount != null,
                    dbOptimized = true,
                    systemContactsCount = systemContactsCount,
                    integrityOk = true
                )
            }
        } else if (syncedSms || systemContactsCount != null) {
            repo.recordSystemSyncState(
                context = appCtx,
                smsSynced = syncedSms,
                contactsSynced = systemContactsCount != null,
                systemContactsCount = systemContactsCount
            )
        }
    }
}
