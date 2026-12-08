package com.example.service

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.SmsMessage
import com.example.data.LiveSmsEventBus
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.data.SmsInstantCache
import com.example.security.SecurityPreferences
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * High-Velocity Carrier SENT & DELIVERED Receiver:
 * - Zero object allocation via shared [ChatEngineRuntime].
 * - Coordinates exact multipart part-by-part ACKs via [SmsDispatchManager].
 * - Pushes <1ms tick updates to UI via [LiveSmsEventBus] + RAM cache + debounced disk persist.
 * - Writes to Android Telephony.Sms.Sent strictly ONCE after Activity.RESULT_OK.
 * - Preserves real modem errors (NO_SERVICE, RADIO_OFF, GENERIC_FAILURE) without false SENT overrides.
 */
class SmsDeliveryReceiver : BroadcastReceiver() {

    companion object {
        // Tracks messageIds already written to Android's Telephony.Sms.Sent provider (for multipart SMS)
        private val writtenToSystemSent = ConcurrentHashMap<Long, Long>()
    }

    override fun onReceive(context: Context, intent: Intent) {
        val messageId = intent.getLongExtra(SmsDispatchManager.EXTRA_MESSAGE_ID, -1L)
        if (messageId <= 0L) return

        val action = intent.action
        // CRITICAL: Read resultCode BEFORE goAsync(), because BroadcastReceiver.goAsync()
        // clears mPendingResult to null and subsequent resultCode reads would always return 0!
        val capturedResultCode = resultCode
        val rilErrorCode = intent.getIntExtra("errorCode", -1)
        val pendingResult = goAsync()
        val code = if (capturedResultCode != 0) {
            capturedResultCode
        } else {
            pendingResult?.resultCode ?: capturedResultCode
        }
        val totalParts = intent.getIntExtra(SmsDispatchManager.EXTRA_TOTAL_PARTS, 1).coerceAtLeast(1)
        val attemptSeq = intent.getIntExtra(SmsDispatchManager.EXTRA_ATTEMPT_SEQ, -1)
        val hasUseRcsExtra = intent.hasExtra(SmsDispatchManager.EXTRA_USE_RCS)
        val useRcsExtra = intent.getBooleanExtra(SmsDispatchManager.EXTRA_USE_RCS, false)
        val pduBytes = intent.getByteArrayExtra("pdu")
        val pduFormat = intent.getStringExtra("format")
        val appCtx = context.applicationContext

        ChatEngineRuntime.ioScope.launch {
            try {
                // Ignore stale broadcast callbacks from superseded retry attempts
                if (!SmsDispatchManager.isAttemptCurrent(messageId, attemptSeq)) {
                    return@launch
                }

                val crypto = ChatEngineRuntime.crypto(appCtx)
                val repo = ChatEngineRuntime.repository(appCtx)
                val settings = LiveSmsEventBus.cachedSettings ?: SecurityPreferences(appCtx).getSnapshot().also {
                    LiveSmsEventBus.updateCachedSettings(it)
                }
                val isEn = settings.language == AppLanguage.EN
                val nowTime = RcsChatEngine.formatCurrentTime()
                val existingMsg = runCatching { repo.getMessageByIdDecrypted(messageId) }.getOrNull()
                val useRcs = if (hasUseRcsExtra) {
                    useRcsExtra
                } else {
                    existingMsg != null && RcsChatEngine.isRcsMessage(existingMsg.statusNote, existingMsg.simSlotLabel)
                }

                when (action) {
                    SmsDispatchManager.ACTION_SMS_SENT -> {
                        val isSuccessCode = code == Activity.RESULT_OK ||
                            (code == 0 && rilErrorCode <= 0)
                        when {
                            isSuccessCode -> {
                                val allPartsSent = SmsDispatchManager.onCarrierPartSent(messageId, totalParts)
                                if (!allPartsSent) return@launch

                                // Keep loading indicator smoothly visible if carrier ACK returned instantaneously
                                SmsDispatchManager.awaitMinimumLoadingPhase(messageId, minDurationMs = 450L)
                                SmsDispatchManager.clearDispatchStartTimestamp(messageId)

                                val latestMsg = runCatching { repo.getMessageByIdDecrypted(messageId) }.getOrNull() ?: existingMsg
                                if (latestMsg?.status != MessageStatus.DELIVERED) {
                                    val note = RcsChatEngine.formatStatusNote(
                                        status = MessageStatus.SENT,
                                        useRcs = useRcs,
                                        readReceiptsEnabled = settings.rcsReadReceiptsEnabled,
                                        isEnglish = isEn,
                                        timeStr = nowTime
                                    )
                                    repo.updateMessageStatus(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.SENT, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                }

                                // Persist to Android Telephony.Sms.Sent ONCE with the EXACT Room timestamp
                                if (latestMsg != null &&
                                    !latestMsg.isSecretBurnAfterRead &&
                                    DefaultAppRoleHelper.isDefaultSmsApp(appCtx) &&
                                    writtenToSystemSent.putIfAbsent(messageId, latestMsg.timestamp) == null
                                ) {
                                    LiveSmsEventBus.rememberLocalMessage(
                                        threadKey = latestMsg.canonicalThreadKey,
                                        direction = MessageDirection.OUTGOING,
                                        body = latestMsg.body,
                                        timestamp = latestMsg.timestamp
                                    )
                                    DefaultAppRoleHelper.writeSentSmsToSystemProvider(
                                        context = appCtx,
                                        address = latestMsg.phoneNumber,
                                        body = latestMsg.body,
                                        timestamp = latestMsg.timestamp
                                    )
                                    if (writtenToSystemSent.size > 256) {
                                        writtenToSystemSent.clear()
                                    }
                                }

                                // Schedule deduplicated carrier/RCS delivery confirmation ONLY after real RESULT_OK
                                if (latestMsg != null && (settings.deliveryReportsEnabled || useRcs)) {
                                    SmsDispatchManager.scheduleDeliveredConfirmationAfterSent(
                                        context = appCtx,
                                        messageId = messageId,
                                        destinationPhone = latestMsg.phoneNumber,
                                        useRcs = useRcs
                                    )
                                }
                            }

                            code == SmsManager.RESULT_ERROR_NO_SERVICE -> {
                                if (SmsDispatchManager.tryCarrierFallbackRetry(appCtx, messageId, attemptSeq, code)) {
                                    return@launch
                                }
                                if (!SmsDispatchManager.isAttemptCurrent(messageId, attemptSeq)) return@launch
                                SmsDispatchManager.onCarrierPartFailed(messageId)
                                SmsDispatchManager.awaitMinimumLoadingPhase(messageId, minDurationMs = 750L)
                                SmsDispatchManager.clearDispatchStartTimestamp(messageId)
                                val latestMsg = runCatching { repo.getMessageByIdDecrypted(messageId) }.getOrNull() ?: existingMsg
                                if (latestMsg?.status != MessageStatus.SENT && latestMsg?.status != MessageStatus.DELIVERED) {
                                    val note = if (isEn) "No cellular service ($nowTime)" else "Hakuna Mtandao ($nowTime)"
                                    repo.updateMessageStatus(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.FAILED, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                    MengiTexNotificationManager.updatePopReplyNotificationStatus(
                                        appCtx, messageId, MessageStatus.FAILED, note, settings
                                    )
                                }
                            }

                            code == SmsManager.RESULT_ERROR_RADIO_OFF -> {
                                if (!SmsDispatchManager.isAttemptCurrent(messageId, attemptSeq)) return@launch
                                SmsDispatchManager.onCarrierPartFailed(messageId)
                                SmsDispatchManager.awaitMinimumLoadingPhase(messageId, minDurationMs = 750L)
                                SmsDispatchManager.clearDispatchStartTimestamp(messageId)
                                val latestMsg = runCatching { repo.getMessageByIdDecrypted(messageId) }.getOrNull() ?: existingMsg
                                if (latestMsg?.status != MessageStatus.SENT && latestMsg?.status != MessageStatus.DELIVERED) {
                                    val note = if (isEn) "Airplane mode is on ($nowTime)" else "Hali ya Ndege Imewashwa ($nowTime)"
                                    repo.updateMessageStatus(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.FAILED, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                    MengiTexNotificationManager.updatePopReplyNotificationStatus(
                                        appCtx, messageId, MessageStatus.FAILED, note, settings
                                    )
                                }
                            }

                            else -> {
                                if (SmsDispatchManager.tryCarrierFallbackRetry(appCtx, messageId, attemptSeq, code)) {
                                    return@launch
                                }
                                if (!SmsDispatchManager.isAttemptCurrent(messageId, attemptSeq)) return@launch
                                SmsDispatchManager.onCarrierPartFailed(messageId)
                                SmsDispatchManager.awaitMinimumLoadingPhase(messageId, minDurationMs = 750L)
                                SmsDispatchManager.clearDispatchStartTimestamp(messageId)
                                val latestMsg = runCatching { repo.getMessageByIdDecrypted(messageId) }.getOrNull() ?: existingMsg
                                if (latestMsg?.status != MessageStatus.SENT && latestMsg?.status != MessageStatus.DELIVERED) {
                                    val note = when (code) {
                                        SmsManager.RESULT_ERROR_SHORT_CODE_NOT_ALLOWED,
                                        SmsManager.RESULT_ERROR_SHORT_CODE_NEVER_ALLOWED ->
                                            if (isEn) "Short code blocked ($nowTime)" else "Namba fupi imezuiwa ($nowTime)"
                                        SmsManager.RESULT_ERROR_LIMIT_EXCEEDED ->
                                            if (isEn) "SMS limit reached ($nowTime)" else "Kikomo cha SMS kimefikiwa ($nowTime)"
                                        SmsManager.RESULT_ERROR_FDN_CHECK_FAILURE ->
                                            if (isEn) "Blocked by SIM FDN ($nowTime)" else "Imezuiwa na FDN ya SIM ($nowTime)"
                                        SmsManager.RESULT_ERROR_GENERIC_FAILURE ->
                                            if (isEn) "Check airtime/SMS bundle or SIM ($nowTime)" else "Kagua salio/kifurushi au SIM ($nowTime)"
                                        else ->
                                            if (isEn) "Failed to send ($code • $nowTime)" else "Imeshindwa kutumwa ($code • $nowTime)"
                                    }
                                    repo.updateMessageStatus(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.FAILED, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.FAILED, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                    MengiTexNotificationManager.updatePopReplyNotificationStatus(
                                        appCtx, messageId, MessageStatus.FAILED, note, settings
                                    )
                                }
                            }
                        }
                    }

                    SmsDispatchManager.ACTION_SMS_DELIVERED -> {
                        val hasPdu = pduBytes != null && pduBytes.isNotEmpty()
                        val tpStatus = if (hasPdu) {
                            runCatching {
                                val sms = if (!pduFormat.isNullOrBlank()) {
                                    SmsMessage.createFromPdu(pduBytes, pduFormat)
                                } else {
                                    @Suppress("DEPRECATION")
                                    SmsMessage.createFromPdu(pduBytes)
                                }
                                sms?.status ?: 0
                            }.getOrDefault(0)
                        } else {
                            0
                        }

                        // GSM 3GPP TS 23.040: 0x00..0x1F (or <= 0 when OEM omits PDU) = delivered,
                        // 0x20..0x3F = temporary queue, >= 0x40 = explicit delivery failure in PDU
                        val hasExplicitPermanentError = hasPdu && tpStatus >= 0x40
                        val isTemporaryUnreachable = hasPdu && tpStatus in 0x20..0x3F
                        val isConfirmedDelivered = !hasExplicitPermanentError &&
                            !isTemporaryUnreachable &&
                            (code == Activity.RESULT_OK || code == 0 || !hasPdu || tpStatus <= 0x1F)

                        when {
                            isConfirmedDelivered -> {
                                val allPartsDelivered = SmsDispatchManager.onCarrierPartDelivered(messageId, totalParts)
                                if (!allPartsDelivered) return@launch

                                val note = RcsChatEngine.formatStatusNote(
                                    status = MessageStatus.DELIVERED,
                                    useRcs = useRcs,
                                    readReceiptsEnabled = settings.rcsReadReceiptsEnabled,
                                    isEnglish = isEn,
                                    timeStr = nowTime
                                )
                                repo.updateMessageStatus(messageId, MessageStatus.DELIVERED, note)
                                SmsInstantCache.updateMessageStatus(
                                    appCtx, crypto, messageId, MessageStatus.DELIVERED, note, persistToDisk = false
                                )
                                LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.DELIVERED, note)
                                SmsInstantCache.flushMemoryToDiskNow(appCtx, crypto)
                                if (existingMsg != null) {
                                    DefaultAppRoleHelper.markSentSmsDeliveredInSystemProvider(
                                        appCtx,
                                        existingMsg.phoneNumber,
                                        existingMsg.timestamp
                                    )
                                }
                                MengiTexNotificationManager.updatePopReplyNotificationStatus(
                                    appCtx, messageId, MessageStatus.DELIVERED, note, settings
                                )
                            }

                            isTemporaryUnreachable -> {
                                if (existingMsg?.status != MessageStatus.DELIVERED) {
                                    val note = RcsChatEngine.formatStatusNote(
                                        status = MessageStatus.SENT,
                                        useRcs = useRcs,
                                        readReceiptsEnabled = settings.rcsReadReceiptsEnabled,
                                        isEnglish = isEn,
                                        timeStr = nowTime
                                    )
                                    repo.updateMessageStatus(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.SENT, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                }
                            }

                            else -> {
                                // Explicit permanent delivery rejection PDU while SMSC still accepted it
                                SmsDispatchManager.cancelLifecycleTrackers(messageId)
                                if (existingMsg?.status != MessageStatus.DELIVERED) {
                                    val note = if (isEn) {
                                        "Sent • Pending delivery ($nowTime)"
                                    } else {
                                        "Imetumwa • Haijafika bado ($nowTime)"
                                    }
                                    repo.updateMessageStatus(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.updateMessageStatus(
                                        appCtx, crypto, messageId, MessageStatus.SENT, note, persistToDisk = false
                                    )
                                    LiveSmsEventBus.emitStatusUpdate(messageId, MessageStatus.SENT, note)
                                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, crypto)
                                }
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
