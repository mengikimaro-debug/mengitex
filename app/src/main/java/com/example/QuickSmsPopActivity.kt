package com.example

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactItem
import com.example.data.DecryptedSmsMessage
import com.example.data.LiveSmsEventBus
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SiriSmsRepository
import com.example.data.SmsInstantCache
import com.example.security.HiddenVaultLogger
import com.example.security.SecurityPreferences
import com.example.security.SecuritySettings
import com.example.security.VaultCryptoManager
import com.example.service.ContactsLoader
import com.example.service.DefaultAppRoleHelper
import com.example.service.MengiCallBridge
import com.example.service.SimCardManager
import com.example.service.SmsDispatchManager
import com.example.service.SmsStealthReceiver
import com.example.ui.components.MengiEmphasizedDecelerate
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.extractInitials
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SiriSmsTheme
import com.example.ui.theme.android17AvatarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Translucent Fast Quick Message Pop View Activity.
 * Opens instantly over Phone Dial / MengiCall (or any sms:/smsto:/VIEW action)
 * so the user can view recent context, tap a quick reply, or send an encrypted/standard SMS
 * right above the dialer without losing their place.
 */
class QuickSmsPopActivity : ComponentActivity() {

    private var targetPhoneState by mutableStateOf("")
    private var targetNameState by mutableStateOf("")
    private var initialDraftState by mutableStateOf("")
    private var intentVersionState by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If user explicitly disabled Quick Pop on Dial in Settings, route straight to full MainActivity
        if (!MengiCallBridge.isQuickSmsPopOnDialEnabledFast(this)) {
            forwardToMainAppAndFinish(intent)
            return
        }

        enableEdgeToEdge()
        extractTarget(intent)

        val appContext = applicationContext
        VaultCryptoManager.bindContext(appContext)
        val crypto = VaultCryptoManager(appContext)
        val logger = HiddenVaultLogger(appContext, crypto)
        val db = SiriSmsDatabase.getInstance(appContext)
        val repository = SiriSmsRepository(db.dao(), crypto, logger)
        val preferences = SecurityPreferences(appContext)

        setContent {
            val settings by preferences.settingsFlow.collectAsState(
                initial = LiveSmsEventBus.cachedSettings ?: SecuritySettings()
            )
            val allMessages by repository.activeMessages.collectAsState(initial = emptyList())
            val resolvedDark = settings.resolveIsDarkTheme(isSystemInDarkTheme())
            val appStrings = remember(settings.language) { stringsFor(settings.language) }

            androidx.compose.runtime.CompositionLocalProvider(LocalAppStrings provides appStrings) {
                SiriSmsTheme(
                    darkTheme = resolvedDark,
                    securityLevel = settings.securityLevel,
                    dimLightEnabled = settings.dimLightEnabled,
                    dimLightLevel = settings.dimLightLevel
                ) {
                    QuickSmsPopViewContent(
                        initialPhone = targetPhoneState,
                        initialName = targetNameState,
                        initialDraft = initialDraftState,
                        intentVersion = intentVersionState,
                        settings = settings,
                        allMessages = allMessages,
                        repository = repository,
                        onOpenFullApp = { phone, name, draft ->
                            val launch = Intent(this@QuickSmsPopActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                if (phone.isNotBlank()) {
                                    putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, phone)
                                    putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, name.ifBlank { phone })
                                } else {
                                    putExtra(EXTRA_OPEN_COMPOSE, true)
                                }
                                if (draft.isNotBlank()) {
                                    putExtra(EXTRA_OPEN_DRAFT, draft)
                                }
                            }
                            startActivity(launch)
                            finish()
                        },
                        onClose = { finish() }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractTarget(intent)
    }

    private fun extractTarget(intent: Intent?) {
        val parsed = DefaultAppRoleHelper.parseQuickPopIntent(intent)
        val extraName = intent?.getStringExtra(SmsStealthReceiver.EXTRA_OPEN_NAME)?.trim().orEmpty()
        targetPhoneState = parsed.phoneNumber.trim()
        targetNameState = extraName
        initialDraftState = parsed.draftBody.trim()
        intentVersionState++
    }

    private fun forwardToMainAppAndFinish(sourceIntent: Intent?) {
        val parsed = DefaultAppRoleHelper.parseQuickPopIntent(sourceIntent)
        val extraName = sourceIntent?.getStringExtra(SmsStealthReceiver.EXTRA_OPEN_NAME)?.trim().orEmpty()
        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (parsed.phoneNumber.isNotBlank()) {
                putExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE, parsed.phoneNumber)
                putExtra(SmsStealthReceiver.EXTRA_OPEN_NAME, extraName.ifBlank { parsed.phoneNumber })
            } else if (parsed.draftBody.isNotBlank()) {
                putExtra(EXTRA_OPEN_COMPOSE, true)
            }
            if (parsed.draftBody.isNotBlank()) {
                putExtra(EXTRA_OPEN_DRAFT, parsed.draftBody)
            }
        }
        startActivity(mainIntent)
        finish()
    }

    companion object {
        const val EXTRA_OPEN_DRAFT = "extra_open_draft"
        const val EXTRA_OPEN_COMPOSE = "extra_open_compose"
    }
}

@Composable
private fun QuickSmsPopViewContent(
    initialPhone: String,
    initialName: String,
    initialDraft: String,
    intentVersion: Int,
    settings: SecuritySettings,
    allMessages: List<DecryptedSmsMessage>,
    repository: SiriSmsRepository,
    onOpenFullApp: (phone: String, name: String, draft: String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isSw = settings.language == AppLanguage.SW
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var activePhone by remember(intentVersion) { mutableStateOf(initialPhone) }
    var manualRecipientInput by remember(intentVersion) { mutableStateOf(initialPhone) }
    var draftText by remember(intentVersion) { mutableStateOf(initialDraft) }
    var isSecretBurn by remember { mutableStateOf(false) }
    var revealMaskedPreview by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        visible = true
    }

    // SIM cards
    val detectedSims by produceState(initialValue = emptyList<com.example.service.DetectedSimCard>()) {
        value = withContext(Dispatchers.IO) { SimCardManager.detectSimCards(context) }
    }
    var selectedSimSubId by remember(settings.selectedSimSubId, detectedSims) {
        val initial = detectedSims.firstOrNull { it.subscriptionId == settings.selectedSimSubId }?.subscriptionId
            ?: detectedSims.firstOrNull()?.subscriptionId
            ?: settings.selectedSimSubId
        mutableIntStateOf(initial)
    }
    val activeSim = remember(detectedSims, selectedSimSubId) {
        detectedSims.firstOrNull { it.subscriptionId == selectedSimSubId } ?: detectedSims.firstOrNull()
    }

    // Contacts for lookup and quick recipient picker when opened without a number
    val deviceContacts by produceState(initialValue = emptyList<ContactItem>()) {
        value = withContext(Dispatchers.IO) { ContactsLoader.loadDeviceContacts(context) }
    }

    val resolvedContactName by produceState(
        initialValue = initialName.ifBlank { activePhone },
        key1 = activePhone,
        key2 = initialName,
        key3 = deviceContacts
    ) {
        if (activePhone.isBlank()) {
            value = ""
        } else {
            val fromDevice = withContext(Dispatchers.IO) {
                ContactsLoader.lookupContactName(context, activePhone)
            }
            val activeNorm = ContactsLoader.normalizePhone(activePhone)
            val fromList = deviceContacts.firstOrNull {
                ContactsLoader.normalizePhone(it.phoneNumber) == activeNorm
            }?.name
            val fromMsg = allMessages.firstOrNull {
                it.canonicalThreadKey == ContactsLoader.resolveCanonicalThreadKey(activePhone, "")
            }?.contactName
            value = listOfNotNull(initialName.takeIf { it.isNotBlank() }, fromDevice, fromList, fromMsg)
                .firstOrNull { it.isNotBlank() && !it.equals(activePhone, ignoreCase = true) }
                ?: activePhone
        }
    }

    // Recent thread messages (newest 3 shown chronologically)
    val activeCanonicalKey = remember(activePhone, resolvedContactName) {
        if (activePhone.isBlank()) "" else ContactsLoader.resolveCanonicalThreadKey(activePhone, resolvedContactName)
    }
    val recentThreadMessages = remember(allMessages, activeCanonicalKey) {
        if (activeCanonicalKey.isEmpty()) emptyList()
        else allMessages
            .asSequence()
            .filter { it.canonicalThreadKey == activeCanonicalKey }
            .sortedByDescending { it.timestamp }
            .take(3)
            .toList()
            .reversed()
    }

    // Quick contact suggestions when Phone Dial opened empty "sms:" without a number
    val quickRecipientSuggestions = remember(allMessages, deviceContacts, manualRecipientInput) {
        val query = manualRecipientInput.trim().lowercase()
        val seenKeys = HashSet<String>()
        val list = ArrayList<Pair<String, String>>()
        for (msg in allMessages) {
            val phone = msg.phoneNumber.trim()
            if (phone.isBlank() || ContactsLoader.isAlphanumericSender(phone)) continue
            val key = ContactsLoader.normalizePhone(phone).ifBlank { phone }
            if (!seenKeys.add(key)) continue
            val name = msg.contactName.ifBlank { phone }
            if (query.isEmpty() || name.lowercase().contains(query) || phone.lowercase().contains(query)) {
                list.add(name to phone)
                if (list.size >= 10) break
            }
        }
        if (list.size < 10) {
            for (c in deviceContacts) {
                val phone = c.phoneNumber.trim()
                if (phone.isBlank()) continue
                val key = ContactsLoader.normalizePhone(phone).ifBlank { phone }
                if (!seenKeys.add(key)) continue
                if (query.isEmpty() || c.name.lowercase().contains(query) || phone.lowercase().contains(query)) {
                    list.add(c.name to phone)
                    if (list.size >= 10) break
                }
            }
        }
        list
    }

    // Track delivery/sent status updates from SmsDispatchManager
    LaunchedEffect(Unit) {
        LiveSmsEventBus.statusUpdates.collect { update ->
            when (update.status) {
                MessageStatus.SENT -> {
                    statusIsError = false
                    statusNotice = if (isSw) "Ujumbe umetumwa ✓" else "Message sent ✓"
                }
                MessageStatus.DELIVERED -> {
                    statusIsError = false
                    statusNotice = if (isSw) "Ujumbe umefika ✓✓" else "Delivered ✓✓"
                }
                MessageStatus.FAILED -> {
                    statusIsError = true
                    statusNotice = if (isSw) "Imeshindwa kutuma: ${update.statusNote}" else "Send failed: ${update.statusNote}"
                }
            }
        }
    }

    // Request SEND_SMS permission gracefully if missing
    var pendingSendAfterPermission by remember { mutableStateOf<String?>(null) }
    fun dispatchQuickSms(messageText: String) {
        val cleanBody = messageText.trim()
        val targetPhone = activePhone.trim()
        if (targetPhone.isBlank() || cleanBody.isBlank() || isSending) return

        isSending = true
        statusIsError = false
        statusNotice = if (isSw) "Inatuma SMS..." else "Sending SMS..."
        val subId = activeSim?.subscriptionId ?: -1
        val simLabel = activeSim?.displayName ?: "SIM 1"
        val recipientName = resolvedContactName.ifBlank { targetPhone }

        scope.launch(Dispatchers.IO) {
            try {
                val parts = SmsDispatchManager.calculateSmsParts(context, cleanBody, subId)
                val msgId = repository.insertOutgoingOrScheduled(
                    contactName = recipientName,
                    phoneNumber = targetPhone,
                    plainBody = cleanBody,
                    status = MessageStatus.SENDING,
                    statusNote = (if (isSw) "Pop Haraka • $simLabel" else "Quick Pop • $simLabel"),
                    simSlotLabel = simLabel,
                    simSubId = subId,
                    partCount = parts,
                    isSecretBurnAfterRead = isSecretBurn
                )
                runCatching {
                    repository.getMessageByIdDecrypted(msgId)?.let { dec ->
                        SmsInstantCache.prependMessageMemoryOnly(dec)
                        LiveSmsEventBus.emitIncoming(dec)
                    }
                }
                if (!isSecretBurn) {
                    DefaultAppRoleHelper.writeSentSmsToSystemProvider(context, targetPhone, cleanBody)
                }
                val result = SmsDispatchManager.sendMultipartSms(
                    context = context,
                    messageId = msgId,
                    phoneNumber = targetPhone,
                    body = cleanBody,
                    simSubId = subId,
                    requestDeliveryReport = settings.deliveryReportsEnabled
                )
                withContext(Dispatchers.Main) {
                    isSending = false
                    if (result.isSuccess) {
                        draftText = ""
                        statusIsError = false
                        statusNotice = if (isSw) "Ujumbe umetumwa ✓" else "Message sent ✓"
                    } else {
                        val err = result.exceptionOrNull()?.message.orEmpty()
                        repository.updateMessageStatus(msgId, MessageStatus.FAILED, err.ifBlank { "Failed" })
                        statusIsError = true
                        statusNotice = if (isSw) "Imeshindwa kutuma: $err" else "Failed: $err"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isSending = false
                    statusIsError = true
                    statusNotice = e.message ?: if (isSw) "Hitilafu ya kutuma" else "Send error"
                }
            }
        }
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val queued = pendingSendAfterPermission
        pendingSendAfterPermission = null
        if (granted && !queued.isNullOrBlank()) {
            dispatchQuickSms(queued)
        } else if (!granted) {
            statusIsError = true
            statusNotice = if (isSw) "Ruhusa ya SMS inahitajika kutuma moja kwa moja." else "SMS permission is required to send directly."
        }
    }

    fun triggerSend() {
        val body = draftText.trim()
        if (activePhone.isBlank()) {
            val candidate = manualRecipientInput.trim()
            if (candidate.any { it.isDigit() }) {
                activePhone = candidate
            } else {
                statusIsError = true
                statusNotice = if (isSw) "Weka au chagua namba ya simu kwanza." else "Enter or select a phone number first."
                return
            }
        }
        if (body.isEmpty()) return
        if (SmsDispatchManager.hasSendSmsPermission(context)) {
            dispatchQuickSms(body)
        } else {
            pendingSendAfterPermission = body
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    // Matte Android Vision surface tokens
    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
    val wellBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
    val cardBorder = if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.48f) else MaterialTheme.colorScheme.outlineVariant
    val wellBorder = if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.36f) else MaterialTheme.colorScheme.outlineVariant

    val quickReplies = remember(isSw) {
        if (isSw) {
            listOf("Nitakupigia punde", "Niko njiani", "Nitumie ujumbe hapa", "Sawa, nimeona")
        } else {
            listOf("I'll call you back", "On my way", "Text me here", "Got it, thanks")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 3 }
            ) + scaleIn(
                initialScale = 0.94f,
                animationSpec = tween(220, easing = MengiEmphasizedDecelerate)
            ) + fadeIn(tween(180))
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cardBg,
                border = BorderStroke(1.1.dp, cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("quick_sms_pop_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Top Bar: Avatar + Contact/Phone + MengiCall + Open Full + Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val displayTitle = if (activePhone.isNotBlank()) {
                            resolvedContactName.ifBlank { activePhone }
                        } else {
                            if (isSw) "Ujumbe wa Haraka" else "Quick Message"
                        }
                        val (avatarBg, avatarFg) = remember(activePhone, isDark) {
                            android17AvatarColors(activePhone.ifBlank { "MengiTex" }, isDark)
                        }

                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (activePhone.isNotBlank()) {
                                    Text(
                                        text = extractInitials(displayTitle),
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = avatarFg
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MarkChatUnread,
                                        contentDescription = null,
                                        tint = avatarFg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(1.5.dp, cardBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MarkChatUnread,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                                ) {
                                    Text(
                                        text = if (isSw) "Pop Haraka" else "Quick Pop",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (activePhone.isNotBlank()) activePhone else {
                                    if (isSw) "Phone Dial • MengiCall ↔ MengiTex" else "Phone Dial • MengiCall ↔ MengiTex"
                                },
                                fontFamily = if (activePhone.isNotBlank()) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (activePhone.isNotBlank()) {
                            Surface(
                                onClick = {
                                    MengiCallBridge.launchCall(context, activePhone, resolvedContactName)
                                },
                                shape = CircleShape,
                                color = wellBg,
                                border = BorderStroke(0.85.dp, wellBorder),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("quick_pop_call_mengicall_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = if (isSw) "Piga kwa MengiCall" else "Call via MengiCall",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { onOpenFullApp(activePhone, resolvedContactName, draftText) },
                            shape = CircleShape,
                            color = wellBg,
                            border = BorderStroke(0.85.dp, wellBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("quick_pop_open_full_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInFull,
                                    contentDescription = if (isSw) "Fungua Chat Kamili" else "Open Full Chat",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("quick_pop_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isSw) "Funga" else "Close",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = cardBorder.copy(alpha = 0.65f))

                    // 2. If no recipient yet (e.g., opened from Phone Dial Messages icon), show quick recipient picker
                    if (activePhone.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = wellBg,
                            border = BorderStroke(0.9.dp, wellBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (manualRecipientInput.isEmpty()) {
                                        Text(
                                            text = if (isSw) "Weka namba au tafuta jina..." else "Enter number or search name...",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
                                        )
                                    }
                                    BasicTextField(
                                        value = manualRecipientInput,
                                        onValueChange = { manualRecipientInput = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                val trimmed = manualRecipientInput.trim()
                                                if (trimmed.any { it.isDigit() }) {
                                                    activePhone = trimmed
                                                }
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quick_pop_recipient_input")
                                    )
                                }
                                if (manualRecipientInput.any { it.isDigit() }) {
                                    Surface(
                                        onClick = { activePhone = manualRecipientInput.trim() },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PersonAdd,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isSw) "Chagua" else "Select",
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (quickRecipientSuggestions.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                items(quickRecipientSuggestions, key = { it.second }) { (cName, cPhone) ->
                                    Surface(
                                        onClick = {
                                            activePhone = cPhone
                                            manualRecipientInput = cPhone
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = wellBg,
                                        border = BorderStroke(0.85.dp, wellBorder),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            val (sBg, sFg) = android17AvatarColors(cPhone, isDark)
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(sBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = extractInitials(cName),
                                                    fontFamily = OutfitFontFamily,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = sFg
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = cName,
                                                    fontFamily = OutfitFontFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (!cName.equals(cPhone, ignoreCase = true)) {
                                                    Text(
                                                        text = cPhone,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 10.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Recent Thread Peek (last 3 SMS for instant context)
                    if (activePhone.isNotBlank() && recentThreadMessages.isNotEmpty()) {
                        val isMasked = settings.securityLevel >= 4 && !revealMaskedPreview
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = wellBg,
                            border = BorderStroke(0.85.dp, wellBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isSw) "Ujumbe wa hivi karibuni" else "Recent conversation",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (settings.securityLevel >= 4) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { revealMaskedPreview = !revealMaskedPreview }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isMasked) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (isMasked) {
                                                    if (isSw) "Onyesha" else "Reveal"
                                                } else {
                                                    if (isSw) "Ficha" else "Hide"
                                                },
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                                recentThreadMessages.forEach { msg ->
                                    val isOut = msg.direction == MessageDirection.OUTGOING
                                    val previewText = if (msg.isSecretBurnAfterRead || isMasked) {
                                        if (isSw) "••• Ujumbe uliofichwa (AES-256) •••" else "••• Encrypted message •••"
                                    } else {
                                        msg.body
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(
                                                topStart = 12.dp,
                                                topEnd = 12.dp,
                                                bottomStart = if (isOut) 12.dp else 4.dp,
                                                bottomEnd = if (isOut) 4.dp else 12.dp
                                            ),
                                            color = if (isOut) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                cardBg
                                            },
                                            border = BorderStroke(
                                                0.75.dp,
                                                if (isOut) MaterialTheme.colorScheme.primary.copy(alpha = 0.30f) else cardBorder
                                            ),
                                            modifier = Modifier.widthIn(max = 280.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = previewText,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 13.sp,
                                                    lineHeight = 17.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (isOut) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = timeFmt.format(Date(msg.timestamp)),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 10.sp,
                                                    color = (if (isOut) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface).copy(alpha = 0.65f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. 1-Tap Quick Reply Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(quickReplies) { chipText ->
                            Surface(
                                onClick = {
                                    draftText = chipText
                                    runCatching { focusRequester.requestFocus() }
                                },
                                shape = RoundedCornerShape(50),
                                color = wellBg,
                                border = BorderStroke(0.85.dp, wellBorder),
                                modifier = Modifier.heightIn(min = 36.dp)
                            ) {
                                Text(
                                    text = chipText,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // 5. Status Notice (Sending / Sent / Delivered / Error)
                    if (!statusNotice.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (statusIsError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!statusIsError) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = statusNotice.orEmpty(),
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (statusIsError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // 6. SIM & Secret Burn Controls + Quick Composer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (detectedSims.isNotEmpty()) {
                            Surface(
                                onClick = {
                                    if (detectedSims.size > 1) {
                                        val idx = detectedSims.indexOfFirst { it.subscriptionId == selectedSimSubId }
                                        val next = detectedSims[(idx + 1).mod(detectedSims.size)]
                                        selectedSimSubId = next.subscriptionId
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = wellBg,
                                border = BorderStroke(0.85.dp, wellBorder),
                                modifier = Modifier.heightIn(min = 32.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SimCard,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = activeSim?.displayName ?: "SIM 1",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { isSecretBurn = !isSecretBurn },
                            shape = RoundedCornerShape(50),
                            color = if (isSecretBurn) MaterialTheme.colorScheme.primaryContainer else wellBg,
                            border = BorderStroke(
                                0.85.dp,
                                if (isSecretBurn) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else wellBorder
                            ),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EnhancedEncryption,
                                    contentDescription = null,
                                    tint = if (isSecretBurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSw) {
                                        if (isSecretBurn) "Siri: ON" else "Siri"
                                    } else {
                                        if (isSecretBurn) "Secret: ON" else "Secret"
                                    },
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSecretBurn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        val charCount = draftText.length
                        val partsCount = remember(draftText) { SmsDispatchManager.estimateSmsPartsFast(draftText) }
                        if (charCount > 0) {
                            Text(
                                text = "$charCount • ${partsCount}p",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = wellBg,
                            border = BorderStroke(1.dp, wellBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp, max = 128.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (draftText.isEmpty()) {
                                    Text(
                                        text = if (isSw) "Andika ujumbe wa haraka hapa..." else "Type a quick message...",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
                                    )
                                }
                                BasicTextField(
                                    value = draftText,
                                    onValueChange = { draftText = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { triggerSend() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .testTag("quick_pop_message_input")
                                )
                            }
                        }

                        val canSend = draftText.isNotBlank() && !isSending
                        Surface(
                            onClick = { if (canSend) triggerSend() },
                            shape = RoundedCornerShape(18.dp),
                            color = if (canSend) MaterialTheme.colorScheme.primary else wellBg,
                            border = if (canSend) null else BorderStroke(0.9.dp, wellBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_pop_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = if (isSw) "Tuma SMS" else "Send SMS",
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // 7. Bottom Footer Row: Return to Dialer / Open Full App
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClose,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .testTag("quick_pop_back_to_dial_button")
                        ) {
                            Text(
                                text = if (isSw) "Rudi kwenye Simu" else "Back to Dialer",
                                fontFamily = OutfitFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onOpenFullApp(activePhone, resolvedContactName, draftText) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 44.dp)
                                .testTag("quick_pop_full_mengitex_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSw) "Fungua MengiTex" else "Open MengiTex",
                                fontFamily = OutfitFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
