package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.LiveSmsEventBus
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SmsInstantCache
import com.example.security.SecurityPreferences
import com.example.security.VaultCryptoManager
import kotlinx.coroutines.launch

/**
 * Re-arms all pending Scheduled SMS alarms automatically after device reboot or app update,
 * and immediately dispatches any scheduled SMS whose trigger time passed while powered off.
 */
class BootRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON" &&
            action != "com.htc.intent.action.QUICKBOOT_POWERON" &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        ChatEngineRuntime.ioScope.launch {
            try {
                BackgroundEngineScheduler.ensureScheduled(appContext, forceReschedulePeriodic = true)
                com.example.security.SmsAdBlockerEngine.warmModel(appContext)
                val prefs = SecurityPreferences(appContext).getSnapshot()
                LiveSmsEventBus.updateCachedSettings(prefs)
                if (prefs.alwaysAwakeEngineEnabled) {
                    AlwaysAwakeEngineService.startIfPermitted(appContext)
                }
                if (action == Intent.ACTION_MY_PACKAGE_REPLACED) {
                    runCatching {
                        GithubUpdateChecker.cleanupCachedDownloads(appContext, keepFile = null)
                        MengiTexNotificationManager.ensureAllChannelsCreated(appContext, prefs)
                    }
                }
                VaultCryptoManager.bindContext(appContext)
                val crypto = ChatEngineRuntime.crypto(appContext)
                val repo = ChatEngineRuntime.repository(appContext)
                val dao = SiriSmsDatabase.getInstance(appContext).dao()
                val now = System.currentTimeMillis()
                var dispatchedAny = false

                val scheduled = dao.getScheduledMessagesOnce()
                scheduled.forEach { entity ->
                    val targetTime = entity.scheduledFor ?: return@forEach
                    if (targetTime <= now) {
                        val decrypted = repo.getMessageByIdDecrypted(entity.id) ?: return@forEach
                        val sendingNote = "Imetumwa baada ya simu kuwaka • ${decrypted.simSlotLabel}"
                        // Mark SENDING before cellular dispatch so fast carrier ACK (SENT) is never overwritten
                        repo.updateMessageStatus(
                            id = decrypted.id,
                            status = MessageStatus.SENDING,
                            note = sendingNote
                        )
                        SmsInstantCache.prependMessageMemoryOnly(
                            decrypted.copy(
                                status = MessageStatus.SENDING,
                                statusNote = sendingNote,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                        LiveSmsEventBus.emitStatusUpdate(decrypted.id, MessageStatus.SENDING, sendingNote)

                        val sendResult = ChatEngineRuntime.withThreadSendLock(decrypted.canonicalThreadKey) {
                            SmsDispatchManager.sendMultipartSms(
                                context = appContext,
                                messageId = decrypted.id,
                                phoneNumber = decrypted.phoneNumber,
                                body = decrypted.body,
                                simSubId = decrypted.simSubId,
                                requestDeliveryReport = prefs.deliveryReportsEnabled
                            )
                        }
                        dispatchedAny = true
                        if (sendResult.isFailure) {
                            val note = sendResult.exceptionOrNull()?.message ?: "Imeshindwa kutuma baada ya kuwaka"
                            repo.updateMessageStatus(
                                id = decrypted.id,
                                status = MessageStatus.FAILED,
                                note = note
                            )
                            SmsInstantCache.updateMessageStatus(
                                appContext, crypto, decrypted.id, MessageStatus.FAILED, note, persistToDisk = false
                            )
                            LiveSmsEventBus.emitStatusUpdate(decrypted.id, MessageStatus.FAILED, note)
                        }
                    } else {
                        SmsDispatchManager.scheduleAlarmForSms(appContext, entity.id, targetTime)
                    }
                }
                if (dispatchedAny) {
                    SmsInstantCache.flushMemoryToDiskNow(appContext, crypto)
                    SiriSmsDatabase.checkpointWalSafely(appContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
