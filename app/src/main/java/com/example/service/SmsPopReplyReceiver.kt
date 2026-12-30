package com.example.service

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.example.data.LiveSmsEventBus
import com.example.data.MessageStatus
import com.example.data.SmsInstantCache
import com.example.security.SecurityPreferences
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.launch

/**
 * High-Velocity Notification Action & Inline Pop Reply Receiver:
 * 1. Direct Inline "Pop Reply" (`ACTION_POP_REPLY`) — RCS & SIM SMS aware, zero-IPC part count,
 *    instant RAM update, debounced disk flush, shared [ChatEngineRuntime].
 * 2. "Mark as Read" (`ACTION_MARK_READ`) — marks all unread messages from sender read & cancels notification.
 * 3. "Mute Sender" (`ACTION_MUTE_SENDER`) — mutes future notifications from sender & cancels notification.
 */
class SmsPopReplyReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_POP_REPLY = "com.example.action.POP_REPLY_SMS"
        const val ACTION_MARK_READ = "com.example.action.MARK_READ_SMS"
        const val ACTION_MUTE_SENDER = "com.example.action.MUTE_SENDER_SMS"
        const val ACTION_COPY_OTP = "com.example.action.COPY_OTP_SMS"
        const val ACTION_DELETE_LATEST = "com.example.action.DELETE_LATEST_SMS"
        const val KEY_TEXT_REPLY = "key_pop_reply_text"
        const val EXTRA_SENDER_NAME = "extra_pop_sender_name"
        const val EXTRA_PHONE_NUMBER = "extra_pop_phone_number"
        const val EXTRA_NOTIFICATION_ID = "extra_pop_notification_id"
        const val EXTRA_OTP_CODE = "extra_pop_otp_code"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val phoneNumber = intent.getStringExtra(EXTRA_PHONE_NUMBER).orEmpty().trim()
        val senderName = intent.getStringExtra(EXTRA_SENDER_NAME).orEmpty().ifBlank { phoneNumber }
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        val otpCode = intent.getStringExtra(EXTRA_OTP_CODE).orEmpty().trim()
        val appContext = context.applicationContext

        when (action) {
            ACTION_MARK_READ -> {
                if (phoneNumber.isEmpty()) return
                val pendingResult = goAsync()
                ChatEngineRuntime.ioScope.launch {
                    try {
                        ChatEngineRuntime.repository(appContext).markSenderMessagesRead(phoneNumber)
                        if (notificationId != 0) {
                            appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_MUTE_SENDER -> {
                if (phoneNumber.isEmpty()) return
                val pendingResult = goAsync()
                ChatEngineRuntime.ioScope.launch {
                    try {
                        SecurityPreferences(appContext).muteNotificationSender(phoneNumber)
                        if (notificationId != 0) {
                            appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_COPY_OTP -> {
                if (otpCode.isNotEmpty()) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    cm?.setPrimaryClip(android.content.ClipData.newPlainText("OTP", otpCode))
                    android.widget.Toast.makeText(
                        appContext,
                        "OTP $otpCode",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
                if (notificationId != 0) {
                    appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                }
            }

            ACTION_DELETE_LATEST -> {
                if (phoneNumber.isEmpty()) return
                val pendingResult = goAsync()
                ChatEngineRuntime.ioScope.launch {
                    try {
                        val crypto = ChatEngineRuntime.crypto(appContext)
                        val repo = ChatEngineRuntime.repository(appContext)
                        runCatching { com.example.data.DeletedSmsTombstoneStore.bindContext(appContext) }
                        val trashedId = repo.moveLatestIncomingForSenderToTrash(phoneNumber)
                        if (trashedId != null) {
                            SmsInstantCache.removeMessagesByIds(appContext, crypto, setOf(trashedId))
                        } else {
                            repo.markSenderMessagesRead(phoneNumber)
                        }
                        if (notificationId != 0) {
                            appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_POP_REPLY -> {
                val remoteInput = RemoteInput.getResultsFromIntent(intent) ?: return
                val replyText = remoteInput.getCharSequence(KEY_TEXT_REPLY)?.toString()?.trim().orEmpty()
                if (replyText.isEmpty() || (phoneNumber.isEmpty() && senderName.isEmpty())) return

                val pendingResult = goAsync()
                ChatEngineRuntime.ioScope.launch {
                    try {
                        val prefs = LiveSmsEventBus.cachedSettings ?: SecurityPreferences(appContext).getSnapshot().also {
                            LiveSmsEventBus.updateCachedSettings(it)
                        }
                        val isSw = prefs.language == AppLanguage.SW
                        val crypto = ChatEngineRuntime.crypto(appContext)
                        val repo = ChatEngineRuntime.repository(appContext)

                        val resolvedPhone = repo.findBestPhoneForSender(senderName, phoneNumber)
                            .ifBlank { phoneNumber.ifBlank { senderName } }
                        val resolvedSenderName = ContactsLoader.cleanSenderIdentifier(senderName).ifBlank { resolvedPhone }

                        repo.markSenderMessagesRead(resolvedPhone)

                        val activeSim = SimCardManager.resolveEffectiveSim(appContext, prefs.selectedSimSubId)
                        val simSubId = activeSim?.subscriptionId ?: prefs.selectedSimSubId
                        val simLabel = activeSim?.displayName ?: "SIM"
                        val parts = SmsDispatchManager.estimateSmsPartsFast(replyText)
                        val now = System.currentTimeMillis()
                        val rcsSession = RcsChatEngine.resolveSession(appContext, resolvedPhone, prefs, activeSim)
                        val useRcs = rcsSession.mode == RcsTransportMode.RCS_ACTIVE
                        val transportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, simLabel)

                        if (!SmsDispatchManager.hasSendSmsPermission(appContext)) {
                            val permMsg = if (isSw) {
                                "Ruhusa ya SEND_SMS haijatolewa — gusa kufungua MengiTex"
                            } else {
                                "SEND_SMS permission missing — tap to open MengiTex"
                            }
                            val msgId = repo.insertOutgoingOrScheduled(
                                contactName = resolvedSenderName,
                                phoneNumber = resolvedPhone,
                                plainBody = replyText,
                                status = MessageStatus.FAILED,
                                statusNote = permMsg,
                                simSlotLabel = transportTag,
                                simSubId = simSubId,
                                partCount = parts,
                                timestamp = now
                            )
                            runCatching {
                                repo.getMessageByIdDecrypted(msgId)?.let { decMsg ->
                                    SmsInstantCache.prependMessageMemoryOnly(decMsg)
                                    LiveSmsEventBus.emitIncoming(decMsg)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
                                }
                            }
                            if (notificationId != 0) {
                                appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                            }
                            return@launch
                        }

                        val sendingNote = RcsChatEngine.formatStatusNote(
                            status = MessageStatus.SENDING,
                            useRcs = useRcs,
                            readReceiptsEnabled = prefs.rcsReadReceiptsEnabled,
                            isEnglish = !isSw
                        )
                        val msgId = repo.insertOutgoingOrScheduled(
                            contactName = resolvedSenderName,
                            phoneNumber = resolvedPhone,
                            plainBody = replyText,
                            status = MessageStatus.SENDING,
                            statusNote = sendingNote,
                            simSlotLabel = transportTag,
                            simSubId = simSubId,
                            partCount = parts,
                            timestamp = now
                        )
                        runCatching {
                            repo.getMessageByIdDecrypted(msgId)?.let { decMsg ->
                                SmsInstantCache.prependMessageMemoryOnly(decMsg)
                                LiveSmsEventBus.emitIncoming(decMsg)
                            }
                        }

                        if (notificationId != 0) {
                            if (prefs.bubbleNotificationsEnabled && MengiTexNotificationManager.isSystemBubblesEnabled(appContext)) {
                                MengiTexNotificationManager.registerPopReplyNotification(
                                    messageId = msgId,
                                    notificationId = notificationId,
                                    senderName = resolvedSenderName,
                                    phoneNumber = resolvedPhone,
                                    replyText = replyText,
                                    timestampMillis = now
                                )
                                MengiTexNotificationManager.postPopReplyProgressNotification(
                                    context = appContext,
                                    notificationId = notificationId,
                                    senderName = resolvedSenderName,
                                    phoneNumber = resolvedPhone,
                                    replyText = replyText,
                                    statusLine = sendingNote,
                                    isTerminal = false,
                                    isFailure = false,
                                    settings = prefs
                                )
                            } else {
                                appContext.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
                            }
                        }

                        val threadKey = ContactsLoader.resolveCanonicalThreadKey(resolvedPhone, resolvedSenderName)
                        val result = ChatEngineRuntime.withThreadSendLock(threadKey) {
                            SmsDispatchManager.sendMultipartSms(
                                context = appContext,
                                messageId = msgId,
                                phoneNumber = resolvedPhone,
                                body = replyText,
                                simSubId = simSubId,
                                requestDeliveryReport = prefs.deliveryReportsEnabled,
                                useRcsTransport = useRcs
                            )
                        }
                        if (result.isFailure) {
                            val failNote = result.exceptionOrNull()?.message
                                ?: if (isSw) "Pop Reply imeshindwa kutumwa" else "Pop Reply failed"
                            repo.updateMessageStatus(msgId, MessageStatus.FAILED, failNote)
                            SmsInstantCache.updateMessageStatus(
                                appContext, crypto, msgId, MessageStatus.FAILED, failNote, persistToDisk = false
                            )
                            LiveSmsEventBus.emitStatusUpdate(msgId, MessageStatus.FAILED, failNote)
                            MengiTexNotificationManager.updatePopReplyNotificationStatus(
                                context = appContext,
                                messageId = msgId,
                                status = MessageStatus.FAILED,
                                statusNote = failNote,
                                settings = prefs
                            )
                        }
                        SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
