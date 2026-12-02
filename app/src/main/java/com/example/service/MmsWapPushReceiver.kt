package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.data.LiveSmsEventBus
import kotlinx.coroutines.launch

/**
 * Required by Android for Default SMS App (RoleManager.ROLE_SMS) eligibility.
 * Handles incoming MMS / Carrier RCS WAP Push notifications securely inside MengiTex
 * and signals immediate sync to the live chat engine.
 */
class MmsWapPushReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.WAP_PUSH_DELIVER_ACTION &&
            intent.action != Telephony.Sms.Intents.WAP_PUSH_RECEIVED_ACTION
        ) {
            return
        }
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val mimeType = intent.type.orEmpty().ifBlank { "application/vnd.wap.mms-message" }

        // Immediately notify active ViewModel so any carrier-synced MMS/RCS message pulls right away
        LiveSmsEventBus.emitSystemSyncSignal("mms_wap_push:$mimeType")

        ChatEngineRuntime.ioScope.launch {
            try {
                val logger = ChatEngineRuntime.logger(appContext)
                logger.appendLog(
                    category = "MMS_RCS_PUSH",
                    title = "MMS / RCS WAP Push received",
                    detail = "Intercepted system push ($mimeType)"
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
