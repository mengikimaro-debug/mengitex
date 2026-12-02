package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.LiveSmsEventBus
import com.example.data.MessageStatus
import com.example.data.SmsInstantCache
import com.example.security.SecurityPreferences
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.launch

/**
 * Triggered by AlarmManager when a scheduled SMS/RCS message reaches its target timestamp.
 * Uses shared [ChatEngineRuntime], reactive [RcsChatEngine], and non-blocking debounced disk flush.
 */
class ScheduledSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val messageId = intent.getLongExtra(SmsDispatchManager.EXTRA_MESSAGE_ID, -1L)
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        ChatEngineRuntime.ioScope.launch {
            try {
                val prefs = LiveSmsEventBus.cachedSettings ?: SecurityPreferences(appContext).getSnapshot().also {
                    LiveSmsEventBus.updateCachedSettings(it)
                }
                val isEn = prefs.language == AppLanguage.EN
                val crypto = ChatEngineRuntime.crypto(appContext)
                val repo = ChatEngineRuntime.repository(appContext)

                val targets = if (messageId > 0L) {
                    listOfNotNull(repo.getMessageByIdDecrypted(messageId))
                        .filter { it.status == MessageStatus.SCHEDULED && !it.isDeleted }
                } else {
                    repo.getDueScheduledMessages()
                }

                targets.forEach { msg ->
                    val activeSim = SimCardManager.resolveEffectiveSim(appContext, msg.simSubId)
                    val session = RcsChatEngine.resolveSession(appContext, msg.phoneNumber, prefs, activeSim)
                    val useRcs = session.mode == RcsTransportMode.RCS_ACTIVE
                    val sendingNote = RcsChatEngine.formatStatusNote(
                        status = MessageStatus.SENDING,
                        useRcs = useRcs,
                        readReceiptsEnabled = prefs.rcsReadReceiptsEnabled,
                        isEnglish = isEn
                    )
                    // Mark SENDING before cellular dispatch so fast carrier ACK (SENT) is never overwritten
                    repo.updateMessageStatus(
                        id = msg.id,
                        status = MessageStatus.SENDING,
                        note = sendingNote
                    )
                    SmsInstantCache.prependMessageMemoryOnly(
                        msg.copy(
                            status = MessageStatus.SENDING,
                            statusNote = sendingNote,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.SENDING, sendingNote)

                    val sendResult = ChatEngineRuntime.withThreadSendLock(msg.canonicalThreadKey) {
                        SmsDispatchManager.sendMultipartSms(
                            context = appContext,
                            messageId = msg.id,
                            phoneNumber = msg.phoneNumber,
                            body = msg.body,
                            simSubId = msg.simSubId,
                            requestDeliveryReport = prefs.deliveryReportsEnabled || useRcs,
                            useRcsTransport = useRcs
                        )
                    }
                    if (sendResult.isFailure) {
                        val note = if (isEn) {
                            "Scheduled send failed: ${sendResult.exceptionOrNull()?.message ?: "SMS permission required"}"
                        } else {
                            "Ratiba imeshindwa kutuma: ${sendResult.exceptionOrNull()?.message ?: "Ruhusa ya SMS inahitajika"}"
                        }
                        repo.updateMessageStatus(msg.id, MessageStatus.FAILED, note)
                        SmsInstantCache.updateMessageStatus(
                            appContext, crypto, msg.id, MessageStatus.FAILED, note, persistToDisk = false
                        )
                        LiveSmsEventBus.emitStatusUpdate(msg.id, MessageStatus.FAILED, note)
                    }
                }
                if (targets.isNotEmpty()) {
                    SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
