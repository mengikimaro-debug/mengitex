package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.BubbleChatActivity
import com.example.MainActivity
import com.example.R
import com.example.security.NotificationPreviewMode
import com.example.security.NotificationVibratePattern
import com.example.security.SecuritySettings
import com.example.security.SmsAdBlockerEngine
import com.example.ui.i18n.AppLanguage
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

/**
 * Complete centralized Android Notification Manager for MengiTex.
 * Manages all 5 Android notification channels, Quiet Hours (Do Not Disturb), per-sender mute rules,
 * Lock-Screen privacy preview modes, custom ringtones, vibration patterns, LED pulse, app icon badges,
 * Android Floating Bubbles, and interactive notification actions (Pop Reply, Mark as Read, Mute Sender).
 */
object MengiTexNotificationManager {

    const val CHANNEL_BUBBLE_SMS = "mengitex_bubble_messages"
    const val CHANNEL_TRANSACTIONS_OTP = "mengitex_financial_otp"
    const val CHANNEL_SECRET_VAULT = "mengitex_secret_vault"
    const val CHANNEL_DELIVERY_REPORTS = "mengitex_delivery_reports"
    const val CHANNEL_SILENT_ALERTS = "mengitex_silent_messages"
    const val SHARE_TARGET_CATEGORY = "com.example.category.TEXT_SHARE_TARGET"
    private const val BUBBLE_DESIRED_HEIGHT_DP = 600

    private const val TEST_NOTIFICATION_ID = 987654

    private data class PopReplyNotificationMeta(
        val notificationId: Int,
        val channelId: String,
        val senderName: String,
        val phoneNumber: String,
        val replyText: String,
        val timestampMillis: Long
    )

    private val trackedPopReplies = ConcurrentHashMap<Long, PopReplyNotificationMeta>(32)

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val systemEnabled = areSystemNotificationsEnabled(context)
        return runtimeGranted && systemEnabled
    }

    fun areSystemNotificationsEnabled(context: Context): Boolean = runCatching {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }.getOrDefault(true)

    /**
     * Reads the live Android System Bubble preference for MengiTex (API 29–36).
     * Returns NotificationManager.BUBBLE_PREFERENCE_ALL (1), _SELECTED (2), or _NONE (0).
     */
    fun getSystemBubblePreference(context: Context): Int {
        return runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return 0
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> nm.bubblePreference
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    @Suppress("DEPRECATION")
                    if (nm.areBubblesAllowed()) 1 else 0
                }
                else -> 0
            }
        }.getOrDefault(0)
    }

    fun isSystemBubblesEnabled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return getSystemBubblePreference(context) != 0
    }

    fun getSystemBubblePreferenceLabel(context: Context, isSw: Boolean): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return if (isSw) "Pop Window" else "Pop Window"
        }
        return when (getSystemBubblePreference(context)) {
            1 -> if (isSw) "Zote (Android)" else "All (Android)"
            2 -> if (isSw) "Zilizochaguliwa" else "Selected (Android)"
            else -> if (isSw) "Imezimwa (Android)" else "Off (Android)"
        }
    }

    fun isConversationNotificationActive(
        context: Context,
        phoneNumber: String,
        senderTitle: String
    ): Boolean {
        val normKey = ContactsLoader.normalizePhone(phoneNumber).ifBlank { senderTitle.hashCode().toString() }
        val targetId = "mengitex_chat_$normKey".hashCode()
        return runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return false
            nm.activeNotifications.any { it.id == targetId }
        }.getOrDefault(false)
    }

    fun getActiveNotificationCount(context: Context): Int {
        return runCatching {
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.activeNotifications?.size ?: 0
        }.getOrDefault(0)
    }

    fun clearAllNotifications(context: Context) {
        runCatching {
            context.getSystemService(NotificationManager::class.java)?.cancelAll()
        }
    }

    fun isCurrentlyInQuietHours(settings: SecuritySettings): Boolean {
        if (!settings.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = settings.quietHoursStartHour.coerceIn(0, 23)
        val end = settings.quietHoursEndHour.coerceIn(0, 23)
        return if (start == end) {
            true
        } else if (start < end) {
            hour in start until end
        } else {
            // Overnight range e.g. 22:00 -> 07:00
            hour >= start || hour < end
        }
    }

    fun isSenderMuted(senderAddress: String, settings: SecuritySettings): Boolean {
        if (settings.mutedNotificationSenders.isEmpty()) return false
        val key = SmsAdBlockerEngine.canonicalSenderKey(senderAddress)
        return key.isNotEmpty() && key in settings.mutedNotificationSenders
    }

    fun isSenderVip(senderAddress: String, settings: SecuritySettings): Boolean {
        if (settings.vipNotificationSenders.isEmpty()) return false
        val key = SmsAdBlockerEngine.canonicalSenderKey(senderAddress)
        return key.isNotEmpty() && key in settings.vipNotificationSenders
    }

    private val otpExtractRegex = Regex("\\b(\\d{4,8})\\b")

    fun extractOtpCode(body: String): String? {
        val lower = body.lowercase()
        val looksLikeOtp = lower.contains("otp") ||
            lower.contains("code") ||
            lower.contains("kodi") ||
            lower.contains("pin") ||
            lower.contains("verif") ||
            lower.contains("thibit") ||
            lower.contains("namba ya siri")
        if (!looksLikeOtp) return null
        return otpExtractRegex.find(body)?.groupValues?.getOrNull(1)
    }

    fun shouldSuppressInAppPop(
        phoneNumber: String,
        isProtectedTxn: Boolean,
        settings: SecuritySettings
    ): Boolean {
        if (!settings.notificationsMasterEnabled || !settings.inAppPopBannerEnabled) return true
        if (isSenderMuted(phoneNumber, settings)) return true
        val isVip = isSenderVip(phoneNumber, settings)
        if (isCurrentlyInQuietHours(settings)) {
            val allowedByTxn = isProtectedTxn && settings.quietHoursAllowTransactions
            val allowedByVip = isVip && settings.quietHoursAllowVip
            if (!allowedByTxn && !allowedByVip) return true
        }
        return false
    }

    private const val CHANNEL_PREFS_NAME = "mengitex_notif_channels_v1"
    private const val KEY_CHANNEL_LANG_TAG = "synced_lang_v1"

    fun ensureAllChannelsCreated(
        context: Context,
        settings: SecuritySettings,
        force: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val isSw = settings.language == AppLanguage.SW
        val expectedTag = "v1_${settings.language.code}"
        val channelPrefs = runCatching {
            context.applicationContext.getSharedPreferences(CHANNEL_PREFS_NAME, Context.MODE_PRIVATE)
        }.getOrNull()
        if (!force &&
            channelPrefs?.getString(KEY_CHANNEL_LANG_TAG, null) == expectedTag &&
            nm.getNotificationChannel(CHANNEL_BUBBLE_SMS) != null
        ) {
            return
        }

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val defaultRingtoneUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // 1. Personal SMS & Floating Bubbles channel (Managed automatically by Android System)
        val personalChannel = NotificationChannel(
            CHANNEL_BUBBLE_SMS,
            if (isSw) "SMS Binafsi & Pop Bubbles" else "Personal SMS & Pop Bubbles",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isSw) {
                "Arifa za SMS binafsi"
            } else {
                "Personal SMS alerts"
            }
            enableLights(true)
            lightColor = 0xFF5A606B.toInt()
            setShowBadge(true)
            enableVibration(true)
            setSound(defaultRingtoneUri, audioAttrs)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                setAllowBubbles(true)
            }
        }

        // 2. Financial Transactions & OTP Priority channel
        val txnChannel = NotificationChannel(
            CHANNEL_TRANSACTIONS_OTP,
            if (isSw) "Miamala ya Pesa & OTP" else "Transactions & OTP Priority",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isSw) {
                "M-Pesa, Mixx/Tigo Pesa, Airtel Money, Benki, LUKU na namba za OTP"
            } else {
                "M-Pesa, Mixx/Tigo Pesa, Airtel Money, Banks, LUKU and OTP verification codes"
            }
            enableLights(true)
            lightColor = 0xFF5A606B.toInt()
            setShowBadge(true)
            enableVibration(true)
            setSound(defaultRingtoneUri, audioAttrs)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                setAllowBubbles(true)
            }
        }

        // 3. Secret Vault Private Alerts channel
        val secretChannel = NotificationChannel(
            CHANNEL_SECRET_VAULT,
            if (isSw) "Ujumbe wa Siri (Private)" else "Secret Vault Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isSw) {
                "Arifa za siri zinazoficha maudhui kwenye Lock Screen"
            } else {
                "Privacy-shielded alerts hiding content on lock screen"
            }
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
            enableLights(true)
            lightColor = 0xFF5A606B.toInt()
            setShowBadge(true)
            enableVibration(true)
            setSound(defaultRingtoneUri, audioAttrs)
        }

        // 4. Delivery & Scheduled SMS Reports channel
        val deliveryChannel = NotificationChannel(
            CHANNEL_DELIVERY_REPORTS,
            if (isSw) "Ripoti za Kufika kwa SMS" else "SMS Delivery & Scheduled Reports",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = if (isSw) {
                "Uthibitisho wa SMS zilizofika (✓✓) na SMS za ratiba"
            } else {
                "Delivery receipt confirmations (✓✓) and scheduled SMS alerts"
            }
            enableLights(false)
            enableVibration(false)
            setShowBadge(false)
            setSound(null, null)
        }

        // 5. Silent / Tray-Only Channel
        val silentChannel = NotificationChannel(
            CHANNEL_SILENT_ALERTS,
            if (isSw) "Arifa Kimya (Bila Pop-Up)" else "Silent Tray Notifications",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = if (isSw) {
                "Arifa za kimya bila mlio wala kutokea juu ya skrini"
            } else {
                "Quiet tray alerts without sound or heads-up pop-up"
            }
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            setShowBadge(true)
        }

        nm.createNotificationChannels(
            listOf(personalChannel, txnChannel, secretChannel, deliveryChannel, silentChannel)
        )
        channelPrefs?.edit()?.putString(KEY_CHANNEL_LANG_TAG, expectedTag)?.apply()
    }

    /**
     * Central dispatch for all incoming SMS notifications, honoring EVERY Notification Manager rule.
     */
    fun postIncomingSmsNotification(
        context: Context,
        senderTitle: String,
        phoneNumber: String,
        plainBody: String,
        isProtectedTxn: Boolean,
        isSecretBurn: Boolean,
        settings: SecuritySettings
    ): Boolean {
        if (!settings.notificationsMasterEnabled) return false
        if (!hasNotificationPermission(context)) return false
        if (isSenderMuted(phoneNumber, settings)) return false

        val categoryAllowed = when {
            isProtectedTxn -> settings.notifyTransactionsOtp
            isSecretBurn -> settings.notifySecretVault
            else -> settings.notifyPersonalSms
        }
        if (!categoryAllowed) return false

        val isVip = isSenderVip(phoneNumber, settings)
        val inQuietHours = isCurrentlyInQuietHours(settings)
        val quietAllowed = (isProtectedTxn && settings.quietHoursAllowTransactions) ||
            (isVip && settings.quietHoursAllowVip)
        val quietRestricted = inQuietHours && !quietAllowed
        val isSilentMode = quietRestricted || (
            !isVip && (
                !settings.notifSoundEnabled ||
                    !settings.notifHeadsUpEnabled ||
                    settings.notifPriorityLevel == com.example.security.NotificationPriorityLevel.LOW
                )
            )

        ensureAllChannelsCreated(context, settings)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        val isSw = settings.language == AppLanguage.SW

        val channelId = when {
            isSilentMode -> CHANNEL_SILENT_ALERTS
            isProtectedTxn -> CHANNEL_TRANSACTIONS_OTP
            isSecretBurn -> CHANNEL_SECRET_VAULT
            else -> CHANNEL_BUBBLE_SMS
        }

        // Apply Lock-Screen Privacy Preview Mode & Security Level
        val effectivePreviewMode = when {
            isSecretBurn && settings.notifPreviewMode == NotificationPreviewMode.SHOW_ALL ->
                NotificationPreviewMode.SENDER_ONLY
            settings.securityLevel >= 4 && !isProtectedTxn && settings.notifPreviewMode == NotificationPreviewMode.SHOW_ALL ->
                NotificationPreviewMode.SENDER_ONLY
            else -> settings.notifPreviewMode
        }

        val displayTitle = when (effectivePreviewMode) {
            NotificationPreviewMode.HIDE_ALL -> "MengiTex"
            else -> senderTitle
        }

        val displayBody = when (effectivePreviewMode) {
            NotificationPreviewMode.SHOW_ALL -> plainBody
            NotificationPreviewMode.SENDER_ONLY -> {
                if (isSw) "Ujumbe mpya uliosimbwa — fungua MengiTex kusoma"
                else "New encrypted message — open MengiTex to read"
            }
            NotificationPreviewMode.HIDE_ALL -> {
                if (isSw) "Una ujumbe mpya wa siri"
                else "You have a new private message"
            }
        }

        val lockVisibility = when (effectivePreviewMode) {
            NotificationPreviewMode.SHOW_ALL -> NotificationCompat.VISIBILITY_PUBLIC
            NotificationPreviewMode.SENDER_ONLY -> NotificationCompat.VISIBILITY_PRIVATE
            NotificationPreviewMode.HIDE_ALL -> NotificationCompat.VISIBILITY_SECRET
        }

        val normKey = ContactsLoader.normalizePhone(phoneNumber).ifBlank { senderTitle.hashCode().toString() }
        val shortcutId = "mengitex_chat_$normKey"
        val notificationId = shortcutId.hashCode()

        val senderAvatarBitmap = createSenderPopBitmap(displayTitle, normKey, isProtectedTxn)
        val personIcon = IconCompat.createWithBitmap(senderAvatarBitmap)

        val person = Person.Builder()
            .setName(displayTitle)
            .setKey(shortcutId)
            .setIcon(personIcon)
            .setImportant(true)
            .build()

        // Push long-lived dynamic sharing shortcut required by Android 11+ (API 30–36) Bubble API
        pushConversationShortcut(
            context = context,
            shortcutId = shortcutId,
            displayTitle = displayTitle,
            phoneNumber = phoneNumber,
            senderTitle = senderTitle,
            person = person,
            personIcon = personIcon
        )

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, phoneNumber)
            putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, senderTitle)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subTextLabel = when {
            isProtectedTxn -> if (isSw) "Muamala / OTP" else "Transaction / OTP"
            isSecretBurn -> if (isSw) "Ujumbe wa Siri" else "Secret SMS"
            ContactsLoader.isAlphanumericSender(phoneNumber) -> "SMS"
            else -> phoneNumber
        }

        val accentColor = settings.notifLedColorArgb.toInt()
        val compatPriority = when {
            isSilentMode -> NotificationCompat.PRIORITY_LOW
            isVip -> NotificationCompat.PRIORITY_HIGH
            settings.notifPriorityLevel == com.example.security.NotificationPriorityLevel.HIGH -> NotificationCompat.PRIORITY_HIGH
            settings.notifPriorityLevel == com.example.security.NotificationPriorityLevel.DEFAULT -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_LOW
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_pop_message)
            .setLargeIcon(senderAvatarBitmap)
            .setColor(accentColor)
            .setContentTitle(displayTitle)
            .setContentText(displayBody)
            .setSubText(if (isVip) "VIP • $subTextLabel" else subTextLabel)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(lockVisibility)
            .setPriority(compatPriority)
            .setOnlyAlertOnce(settings.notifOnlyAlertOnce)
            .setShortcutId(shortcutId)
            .addPerson(person)
            .setStyle(
                NotificationCompat.MessagingStyle(person)
                    .addMessage(displayBody, System.currentTimeMillis(), person)
            )
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)

        if (!settings.notifBadgeEnabled) {
            builder.setBadgeIconType(NotificationCompat.BADGE_ICON_NONE)
        }

        if (settings.notifGroupBySender) {
            builder.setGroup("mengitex_group_$normKey")
        }

        // Apply custom sound / vibration / LED for legacy & heads-up behavior
        if (isSilentMode || (!settings.notifSoundEnabled && !isVip)) {
            builder.setSilent(true)
        } else {
            val soundUri = settings.notifRingtoneUri.takeIf { it.isNotBlank() }
                ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(soundUri)
            settings.notifVibratePattern.patternMillis()?.let { builder.setVibrate(it) }
            if (settings.notifLedEnabled) {
                builder.setLights(accentColor, 600, 1200)
            }
        }

        // Action 1: Direct Inline Pop Reply
        if (settings.notifActionPopReplyEnabled) {
            val remoteInput = RemoteInput.Builder(SmsPopReplyReceiver.KEY_TEXT_REPLY)
                .setLabel(if (isSw) "Andika jibu la haraka..." else "Type quick reply...")
                .build()
            val replyIntent = Intent(context, SmsPopReplyReceiver::class.java).apply {
                action = SmsPopReplyReceiver.ACTION_POP_REPLY
                putExtra(SmsPopReplyReceiver.EXTRA_SENDER_NAME, senderTitle)
                putExtra(SmsPopReplyReceiver.EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(SmsPopReplyReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val replyPendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val replyPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 303,
                replyIntent,
                replyPendingFlags
            )
            val popReplyAction = NotificationCompat.Action.Builder(
                R.drawable.ic_pop_message,
                "Pop Reply",
                replyPendingIntent
            )
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
                .build()
            builder.addAction(popReplyAction)
        }

        // Action 2: Mark as Read
        if (settings.notifActionMarkReadEnabled) {
            val markReadIntent = Intent(context, SmsPopReplyReceiver::class.java).apply {
                action = SmsPopReplyReceiver.ACTION_MARK_READ
                putExtra(SmsPopReplyReceiver.EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(SmsPopReplyReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val markReadPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 404,
                markReadIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val markReadAction = NotificationCompat.Action.Builder(
                0,
                if (isSw) "Weka Imesomwa" else "Mark Read",
                markReadPendingIntent
            )
                .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_READ)
                .setShowsUserInterface(false)
                .build()
            builder.addAction(markReadAction)
        }

        // Action 3: One-Tap Copy OTP (when verification code detected)
        val detectedOtp = if (settings.notifActionCopyOtpEnabled && !isSecretBurn) extractOtpCode(plainBody) else null
        if (detectedOtp != null) {
            val otpIntent = Intent(context, SmsPopReplyReceiver::class.java).apply {
                action = SmsPopReplyReceiver.ACTION_COPY_OTP
                putExtra(SmsPopReplyReceiver.EXTRA_OTP_CODE, detectedOtp)
                putExtra(SmsPopReplyReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val otpPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 555,
                otpIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val copyOtpAction = NotificationCompat.Action.Builder(
                0,
                if (isSw) "Nakili $detectedOtp" else "Copy $detectedOtp",
                otpPendingIntent
            )
                .setShowsUserInterface(false)
                .build()
            builder.addAction(copyOtpAction)
        }

        // Action 4: Call Sender (if enabled and sender is a dialable phone number)
        if (settings.notifActionCallEnabled && phoneNumber.any { it.isDigit() } && !ContactsLoader.isAlphanumericSender(phoneNumber)) {
            val dialIntent = MengiCallBridge.createDialIntent(
                context = context,
                phoneNumber = phoneNumber,
                contactName = senderTitle,
                forceNewTask = true
            )
            val dialPendingIntent = PendingIntent.getActivity(
                context,
                notificationId + 606,
                dialIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                NotificationCompat.Action.Builder(
                    0,
                    if (isSw) "Piga" else "Call",
                    dialPendingIntent
                ).build()
            )
        }

        // Action 5: Mute Sender
        if (settings.notifActionMuteEnabled && !isProtectedTxn && !isVip) {
            val muteIntent = Intent(context, SmsPopReplyReceiver::class.java).apply {
                action = SmsPopReplyReceiver.ACTION_MUTE_SENDER
                putExtra(SmsPopReplyReceiver.EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(SmsPopReplyReceiver.EXTRA_SENDER_NAME, senderTitle)
                putExtra(SmsPopReplyReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val mutePendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 505,
                muteIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val muteAction = NotificationCompat.Action.Builder(
                0,
                if (isSw) "Nyamazisha" else "Mute",
                mutePendingIntent
            )
                .setShowsUserInterface(false)
                .build()
            builder.addAction(muteAction)
        }

        // Action 6: Delete / Dismiss
        if (settings.notifActionDeleteEnabled) {
            val delIntent = Intent(context, SmsPopReplyReceiver::class.java).apply {
                action = SmsPopReplyReceiver.ACTION_DELETE_LATEST
                putExtra(SmsPopReplyReceiver.EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(SmsPopReplyReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val delPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId + 666,
                delIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(
                NotificationCompat.Action.Builder(
                    0,
                    if (isSw) "Futa" else "Dismiss",
                    delPendingIntent
                )
                    .setShowsUserInterface(false)
                    .build()
            )
        }

        // Android System Floating Bubble support (API 29–36)
        if (settings.bubbleNotificationsEnabled &&
            channelId != CHANNEL_SILENT_ALERTS &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        ) {
            builder.setBubbleMetadata(
                buildBubbleMetadata(
                    context = context,
                    notificationId = notificationId,
                    senderTitle = senderTitle,
                    phoneNumber = phoneNumber,
                    displayBody = displayBody,
                    personIcon = personIcon,
                    autoExpand = false,
                    suppressNotification = false
                )
            )
        }

        nm.notify(notificationId, builder.build())
        return true
    }

    private fun pushConversationShortcut(
        context: Context,
        shortcutId: String,
        displayTitle: String,
        phoneNumber: String,
        senderTitle: String,
        person: Person,
        personIcon: IconCompat
    ) {
        val shortcutIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, phoneNumber)
            putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, senderTitle)
        }
        val shortcut = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(displayTitle.take(24))
            .setLongLived(true)
            .setCategories(setOf(SHARE_TARGET_CATEGORY))
            .setPerson(person)
            .setIcon(personIcon)
            .setIntent(shortcutIntent)
            .build()
        runCatching { ShortcutManagerCompat.pushDynamicShortcut(context, shortcut) }
    }

    private fun buildBubbleMetadata(
        context: Context,
        notificationId: Int,
        senderTitle: String,
        phoneNumber: String,
        displayBody: String,
        personIcon: IconCompat,
        autoExpand: Boolean,
        suppressNotification: Boolean
    ): NotificationCompat.BubbleMetadata {
        val bubbleIntent = Intent(context, BubbleChatActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(BubbleChatActivity.EXTRA_SENDER_NAME, senderTitle)
            putExtra(BubbleChatActivity.EXTRA_PHONE_NUMBER, phoneNumber)
            putExtra(BubbleChatActivity.EXTRA_LAST_MESSAGE, displayBody)
        }
        val bubbleFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val bubblePendingIntent = PendingIntent.getActivity(
            context,
            notificationId + 777,
            bubbleIntent,
            bubbleFlag
        )
        return NotificationCompat.BubbleMetadata.Builder(bubblePendingIntent, personIcon)
            .setDesiredHeight(BUBBLE_DESIRED_HEIGHT_DP)
            .setAutoExpandBubble(autoExpand)
            .setSuppressNotification(suppressNotification)
            .build()
    }

    /**
     * Launches Pop View Chat natively as an Android System Conversation Bubble (API 29–36).
     * Falls back cleanly to starting [BubbleChatActivity] only if Android System Bubbles
     * or POST_NOTIFICATIONS are disabled on the device.
     */
    fun launchConversationBubble(
        context: Context,
        senderTitle: String,
        phoneNumber: String,
        lastMessage: String,
        settings: SecuritySettings
    ): Boolean {
        val cleanName = senderTitle.ifBlank { phoneNumber.ifBlank { "MengiTex" } }
        val cleanPhone = phoneNumber.ifBlank { cleanName }
        val normKey = ContactsLoader.normalizePhone(cleanPhone).ifBlank { cleanName.hashCode().toString() }
        val shortcutId = "mengitex_chat_$normKey"
        val notificationId = shortcutId.hashCode()

        val canPostSystemBubble = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            hasNotificationPermission(context) &&
            isSystemBubblesEnabled(context)

        if (canPostSystemBubble) {
            ensureAllChannelsCreated(context, settings)
            val nm = context.getSystemService(NotificationManager::class.java)
            if (nm != null) {
                val avatarBitmap = createSenderPopBitmap(cleanName, normKey, isProtectedTxn = false)
                val personIcon = IconCompat.createWithBitmap(avatarBitmap)
                val person = Person.Builder()
                    .setName(cleanName)
                    .setKey(shortcutId)
                    .setIcon(personIcon)
                    .setImportant(true)
                    .build()

                pushConversationShortcut(
                    context = context,
                    shortcutId = shortcutId,
                    displayTitle = cleanName,
                    phoneNumber = cleanPhone,
                    senderTitle = cleanName,
                    person = person,
                    personIcon = personIcon
                )

                val bodyPreview = lastMessage.ifBlank {
                    if (settings.language == AppLanguage.SW) "Fungua Pop View Chat" else "Open Pop View Chat"
                }
                val contentIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, cleanPhone)
                    putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, cleanName)
                }
                val contentPendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    contentIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val bubbleMetadata = buildBubbleMetadata(
                    context = context,
                    notificationId = notificationId,
                    senderTitle = cleanName,
                    phoneNumber = cleanPhone,
                    displayBody = bodyPreview,
                    personIcon = personIcon,
                    autoExpand = true,
                    suppressNotification = true
                )

                val notification = NotificationCompat.Builder(context, CHANNEL_BUBBLE_SMS)
                    .setSmallIcon(R.drawable.ic_pop_message)
                    .setLargeIcon(avatarBitmap)
                    .setColor(settings.notifLedColorArgb.toInt())
                    .setContentTitle(cleanName)
                    .setContentText(bodyPreview)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setShortcutId(shortcutId)
                    .addPerson(person)
                    .setStyle(
                        NotificationCompat.MessagingStyle(person)
                            .addMessage(bodyPreview, System.currentTimeMillis(), person)
                    )
                    .setBubbleMetadata(bubbleMetadata)
                    .setContentIntent(contentPendingIntent)
                    .setOnlyAlertOnce(true)
                    .setSilent(true)
                    .build()

                runCatching {
                    nm.notify(notificationId, notification)
                    return true
                }
            }
        }

        // Graceful fallback when device bubbles are turned off or API < 29
        return runCatching {
            val fallbackIntent = Intent(context, BubbleChatActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                putExtra(BubbleChatActivity.EXTRA_SENDER_NAME, cleanName)
                putExtra(BubbleChatActivity.EXTRA_PHONE_NUMBER, cleanPhone)
                putExtra(BubbleChatActivity.EXTRA_LAST_MESSAGE, lastMessage)
            }
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }

    fun registerPopReplyNotification(
        messageId: Long,
        notificationId: Int,
        senderName: String,
        phoneNumber: String,
        replyText: String,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        if (messageId <= 0L) return
        val resolvedNotifId = if (notificationId != 0) {
            notificationId
        } else {
            val normKey = ContactsLoader.normalizePhone(phoneNumber).ifBlank { senderName.hashCode().toString() }
            "mengitex_chat_$normKey".hashCode()
        }
        trackedPopReplies[messageId] = PopReplyNotificationMeta(
            notificationId = resolvedNotifId,
            channelId = CHANNEL_BUBBLE_SMS,
            senderName = senderName,
            phoneNumber = phoneNumber,
            replyText = replyText,
            timestampMillis = timestampMillis
        )
        if (trackedPopReplies.size > 48) {
            val oldest = trackedPopReplies.entries.minByOrNull { it.value.timestampMillis }?.key
            if (oldest != null) trackedPopReplies.remove(oldest)
        }
    }

    fun postPopReplyProgressNotification(
        context: Context,
        notificationId: Int,
        senderName: String,
        phoneNumber: String,
        replyText: String,
        statusLine: String,
        isTerminal: Boolean,
        isFailure: Boolean,
        settings: SecuritySettings
    ) {
        if (!hasNotificationPermission(context)) return
        ensureAllChannelsCreated(context, settings)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val isSw = settings.language == AppLanguage.SW

        val normKey = ContactsLoader.normalizePhone(phoneNumber).ifBlank { senderName.hashCode().toString() }
        val resolvedNotifId = if (notificationId != 0) notificationId else "mengitex_chat_$normKey".hashCode()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (phoneNumber.isNotBlank()) {
                putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, phoneNumber)
                putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, senderName)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            resolvedNotifId + 808,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val shortcutId = "mengitex_chat_$normKey"
        val senderAvatarBitmap = createSenderPopBitmap(senderName, normKey, isProtectedTxn = false)
        val personIcon = IconCompat.createWithBitmap(senderAvatarBitmap)
        val senderPerson = Person.Builder()
            .setName(senderName)
            .setKey(shortcutId)
            .setIcon(personIcon)
            .setImportant(true)
            .build()

        val mePerson = Person.Builder()
            .setName(if (isSw) "Mimi" else "Me")
            .setKey("mengitex_me")
            .build()

        val style = NotificationCompat.MessagingStyle(mePerson)
            .setConversationTitle(senderName)
            .addMessage("$replyText\n($statusLine)", System.currentTimeMillis(), mePerson)

        val builder = NotificationCompat.Builder(context, CHANNEL_BUBBLE_SMS)
            .setSmallIcon(R.drawable.ic_pop_message)
            .setLargeIcon(senderAvatarBitmap)
            .setColor(if (isFailure) 0xFFB3261E.toInt() else settings.notifLedColorArgb.toInt())
            .setContentTitle(senderName)
            .setContentText(statusLine)
            .setSubText(statusLine)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setShortcutId(shortcutId)
            .addPerson(senderPerson)
            .setStyle(style)
            .setRemoteInputHistory(arrayOf(replyText))
            .setContentIntent(contentPendingIntent)
            .setOnlyAlertOnce(!isFailure)
            .setSilent(!isFailure)
            .setAutoCancel(true)

        // Preserve BubbleMetadata so inline Pop Reply does not collapse or detach an active Android System Bubble
        if (settings.bubbleNotificationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            pushConversationShortcut(
                context = context,
                shortcutId = shortcutId,
                displayTitle = senderName,
                phoneNumber = phoneNumber,
                senderTitle = senderName,
                person = senderPerson,
                personIcon = personIcon
            )
            builder.setBubbleMetadata(
                buildBubbleMetadata(
                    context = context,
                    notificationId = resolvedNotifId,
                    senderTitle = senderName,
                    phoneNumber = phoneNumber,
                    displayBody = replyText,
                    personIcon = personIcon,
                    autoExpand = false,
                    suppressNotification = true
                )
            )
        } else if (isTerminal && !isFailure) {
            builder.setTimeoutAfter(9000L)
        }
        nm.notify(resolvedNotifId, builder.build())
    }

    fun updatePopReplyNotificationStatus(
        context: Context,
        messageId: Long,
        status: String,
        statusNote: String,
        settings: SecuritySettings
    ) {
        val meta = trackedPopReplies[messageId] ?: return
        if (status == com.example.data.MessageStatus.FAILED) {
            trackedPopReplies.remove(messageId)
            runCatching {
                context.getSystemService(NotificationManager::class.java)?.cancel(meta.notificationId)
            }
            return
        }
        val isSw = settings.language == AppLanguage.SW
        val (statusLine, isTerminal) = when (status) {
            com.example.data.MessageStatus.DELIVERED -> (
                if (isSw) "Imefika kwa ${meta.senderName} ✓✓" else "Delivered to ${meta.senderName} ✓✓"
                ) to true
            com.example.data.MessageStatus.SENT -> (
                if (isSw) "Imetumwa kwa ${meta.senderName} ✓" else "Sent to ${meta.senderName} ✓"
                ) to true
            else -> statusNote to false
        }
        postPopReplyProgressNotification(
            context = context,
            notificationId = meta.notificationId,
            senderName = meta.senderName,
            phoneNumber = meta.phoneNumber,
            replyText = meta.replyText,
            statusLine = statusLine,
            isTerminal = isTerminal,
            isFailure = false,
            settings = settings
        )
        if (status == com.example.data.MessageStatus.DELIVERED) {
            trackedPopReplies.remove(messageId)
        }
    }

    /**
     * Posts a clean SMS Delivery Report confirmation notification when enabled.
     */
    fun postDeliveryReportNotification(
        context: Context,
        recipientName: String,
        phoneNumber: String,
        statusNote: String,
        settings: SecuritySettings
    ) {
        // Delivery status (✓✓) updates directly inside chat bubbles without system notifications.
        return
    }

    private fun postLegacyDeliveryReportUnused(
        context: Context,
        recipientName: String,
        phoneNumber: String,
        statusNote: String,
        settings: SecuritySettings
    ) {
        if (!settings.notificationsMasterEnabled || !settings.notifyDeliveryReports) return
        if (!hasNotificationPermission(context)) return

        ensureAllChannelsCreated(context, settings)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val isSw = settings.language == AppLanguage.SW

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (phoneNumber.isNotBlank()) {
                putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, phoneNumber)
                putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, recipientName)
            }
        }
        val notifId = ("delivery_$phoneNumber").hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isSw) "SMS Imefika ✓✓ • $recipientName" else "SMS Delivered ✓✓ • $recipientName"
        val notification = NotificationCompat.Builder(context, CHANNEL_DELIVERY_REPORTS)
            .setSmallIcon(R.drawable.ic_pop_message)
            .setColor(0xFF5A606B.toInt())
            .setContentTitle(title)
            .setContentText(statusNote)
            .setAutoCancel(true)
            .setTimeoutAfter(8000L)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(notifId, notification)
    }

    /**
     * Sends a real live Test Notification using all active Notification Manager preferences.
     */
    fun postTestNotification(context: Context, settings: SecuritySettings): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureAllChannelsCreated(context, settings)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        val isSw = settings.language == AppLanguage.SW

        val previewTitle = when (settings.notifPreviewMode) {
            NotificationPreviewMode.HIDE_ALL -> "MengiTex"
            else -> if (isSw) "Jaribio la MengiTex" else "MengiTex Test Alert"
        }
        val previewText = when (settings.notifPreviewMode) {
            NotificationPreviewMode.SHOW_ALL -> if (isSw) {
                "Arifa za mfumo wa MengiTex zinafanya kazi kikamilifu (Jibu la haraka, Mlio na Ulinzi viko tayari)."
            } else {
                "Your Notification Manager is working! (Pop Reply, Sound & Privacy active)"
            }
            NotificationPreviewMode.SENDER_ONLY -> if (isSw) {
                "Ujumbe mpya uliosimbwa — fungua MengiTex kusoma"
            } else {
                "New encrypted message — open MengiTex to read"
            }
            NotificationPreviewMode.HIDE_ALL -> if (isSw) {
                "Una ujumbe mpya wa siri"
            } else {
                "You have a new private message"
            }
        }

        val channelId = if (settings.notifHeadsUpEnabled && settings.notifSoundEnabled && settings.notifPriorityLevel != com.example.security.NotificationPriorityLevel.LOW) {
            CHANNEL_BUBBLE_SMS
        } else {
            CHANNEL_SILENT_ALERTS
        }

        val avatar = createSenderPopBitmap("MT", "mengitex_test", isProtectedTxn = false)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            TEST_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val testPriority = when {
            !settings.notifHeadsUpEnabled || !settings.notifSoundEnabled -> NotificationCompat.PRIORITY_LOW
            settings.notifPriorityLevel == com.example.security.NotificationPriorityLevel.HIGH -> NotificationCompat.PRIORITY_HIGH
            settings.notifPriorityLevel == com.example.security.NotificationPriorityLevel.DEFAULT -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_LOW
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_pop_message)
            .setLargeIcon(avatar)
            .setColor(settings.notifLedColorArgb.toInt())
            .setContentTitle(previewTitle)
            .setContentText(previewText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(previewText))
            .setPriority(testPriority)
            .setOnlyAlertOnce(settings.notifOnlyAlertOnce)
            .setAutoCancel(true)
            .setContentIntent(pi)

        if (!settings.notifSoundEnabled) {
            builder.setSilent(true)
        } else {
            val soundUri = settings.notifRingtoneUri.takeIf { it.isNotBlank() }
                ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(soundUri)
            settings.notifVibratePattern.patternMillis()?.let { pattern ->
                builder.setVibrate(pattern)
                previewVibration(context, settings.notifVibratePattern)
            }
        }

        nm.notify(TEST_NOTIFICATION_ID, builder.build())
        return true
    }

    /**
     * Triggers a subtle local haptic vibration preview when the user selects a vibration pattern.
     */
    fun previewVibration(context: Context, pattern: NotificationVibratePattern) {
        val timings = pattern.patternMillis() ?: return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        }
    }

    fun openSystemAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemChannelSettings(context: Context, channelId: String, settings: SecuritySettings) {
        ensureAllChannelsCreated(context, settings)
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemBubbleSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun resolveRingtoneTitle(context: Context, uri: Uri?, isEnglish: Boolean): String {
        if (uri == null) return if (isEnglish) "Default System Tone" else "Mlio wa Kawaida wa Simu"
        return runCatching {
            RingtoneManager.getRingtone(context, uri)?.getTitle(context)?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: if (isEnglish) "Custom Tone" else "Mlio Maalum"
    }

    private fun createSenderPopBitmap(senderName: String, key: String, isProtectedTxn: Boolean): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val palettes = if (isProtectedTxn) {
            listOf(0xFF5A121F.toInt())
        } else {
            listOf(
                0xFF1A1C21.toInt(),
                0xFF282C34.toInt(),
                0xFF42101A.toInt(),
                0xFF333842.toInt(),
                0xFF701423.toInt()
            )
        }
        val solidColor = palettes[(key.hashCode() and 0x7FFFFFFF) % palettes.size]

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = solidColor
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 4f, bgPaint)

        val words = senderName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val initials = when {
            words.isEmpty() -> "M"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "${words[0].first()}${words[1].first()}".uppercase()
        }

        val matteInk = 0xFFF3F4F6.toInt()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = matteInk
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val textY = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(initials, size / 2f, textY, textPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = matteInk }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isProtectedTxn) 0xFFC4162E.toInt() else 0xFF30353E.toInt()
        }
        canvas.drawCircle(size - 24f, size - 24f, 18f, ringPaint)
        canvas.drawCircle(size - 24f, size - 24f, 13f, dotPaint)

        return bmp
    }
}
