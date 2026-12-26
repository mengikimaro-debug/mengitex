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
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.data.ContactItem
import com.example.data.DecryptedSmsMessage
import com.example.data.LiveSmsEventBus
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.data.SiriSmsRepository
import com.example.data.SmsInstantCache
import com.example.security.SecurityPreferences
import com.example.security.SecuritySettings
import com.example.service.AndroidSystemDbBridge
import com.example.service.ChatEngineRuntime
import com.example.service.ContactsLoader
import com.example.service.DefaultAppRoleHelper
import com.example.service.DetectedSimCard
import com.example.service.MengiCallBridge
import com.example.service.RcsChatEngine
import com.example.service.RcsTransportMode
import com.example.service.SimCardManager
import com.example.service.SmsDispatchManager
import com.example.service.SmsStealthReceiver
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.extractInitials
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MatteDeliveredAccentDark
import com.example.ui.theme.MatteDeliveredAccentLight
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
 * Adaptive Android System Quick Message Pop View for MengiCall & Phone Dial.
 * Auto-sizes dynamically to the available viewport above the soft keyboard so the
 * scrollable chat timeline always remains clearly visible while typing.
 */
class QuickSmsPopActivity : ComponentActivity() {

    private var targetPhoneState by mutableStateOf("")
    private var targetNameState by mutableStateOf("")
    private var initialDraftState by mutableStateOf("")
    private var intentVersionState by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        extractTarget(intent)

        val appContext = applicationContext
        val repository = ChatEngineRuntime.repository(appContext)
        val preferences = SecurityPreferences(appContext)
        RcsChatEngine.ensureNetworkMonitorStarted(appContext)

        setContent {
            val settings by preferences.settingsFlow.collectAsState(
                initial = LiveSmsEventBus.cachedSettings ?: SecuritySettings()
            )
            val allMessages by repository.activeMessages.collectAsState(initial = emptyList())
            val systemIsDark = isSystemInDarkTheme()
            val resolvedDark = settings.resolveIsDarkTheme(systemIsDark)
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
    val density = LocalDensity.current
    val isSw = settings.language == AppLanguage.SW
    val isDark = LocalIsDarkTheme.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    var activePhone by remember(intentVersion) { mutableStateOf(initialPhone) }
    var manualRecipientInput by remember(intentVersion) { mutableStateOf(initialPhone) }
    var draftText by remember(intentVersion) { mutableStateOf(initialDraft) }
    var isSecretBurn by remember { mutableStateOf(false) }
    var revealMaskedPreview by remember { mutableStateOf(false) }
    var errorNotice by remember { mutableStateOf<String?>(null) }
    var isSending by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val chatListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        visible = true
    }

    // SIM cards
    val detectedSims by produceState(initialValue = emptyList<DetectedSimCard>()) {
        value = withContext(Dispatchers.IO) { SimCardManager.detectSimCards(context) }
    }
    val defaultResolvedSim = remember(detectedSims, settings.selectedSimSubId) {
        SimCardManager.resolveEffectiveSimFromList(detectedSims, settings.selectedSimSubId)
    }
    var selectedSimSubId by remember(settings.selectedSimSubId, detectedSims) {
        val initial = defaultResolvedSim?.subscriptionId ?: settings.selectedSimSubId
        mutableIntStateOf(initial)
    }
    val activeSim = remember(detectedSims, selectedSimSubId) {
        SimCardManager.resolveEffectiveSimFromList(detectedSims, selectedSimSubId)
    }

    // Contacts for lookup & recipient search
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

    // Live scrollable conversation messages (newest first for reverseLayout = true)
    val activeCanonicalKey = remember(activePhone, resolvedContactName) {
        if (activePhone.isBlank()) "" else ContactsLoader.resolveCanonicalThreadKey(activePhone, resolvedContactName)
    }
    val threadMessagesNewestFirst = remember(allMessages, activeCanonicalKey) {
        if (activeCanonicalKey.isEmpty()) emptyList()
        else allMessages
            .asSequence()
            .filter { it.canonicalThreadKey == activeCanonicalKey }
            .distinctBy { it.id }
            .sortedByDescending { it.timestamp }
            .take(50)
            .map { LiveSmsEventBus.applyHigherStatusOverride(it) }
            .toList()
    }

    // Keep newest message anchored cleanly in view when IME opens or new message arrives
    LaunchedEffect(threadMessagesNewestFirst.firstOrNull()?.id, isImeVisible) {
        if (threadMessagesNewestFirst.isNotEmpty()) {
            chatListState.scrollToItem(0)
        }
    }

    // Quick contact suggestions when opened without a prefilled number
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

    val liveStatusOverrides = remember { mutableStateMapOf<Long, String>() }
    var lastSentMsgId by remember { mutableStateOf<Long?>(null) }
    val currentThreadMsgIds by rememberUpdatedState(
        remember(threadMessagesNewestFirst) { threadMessagesNewestFirst.mapTo(HashSet()) { it.id } }
    )

    LaunchedEffect(Unit) {
        LiveSmsEventBus.statusUpdates.collect { update ->
            val existing = liveStatusOverrides[update.messageId]
            if (existing == null ||
                update.status == MessageStatus.SENDING ||
                LiveSmsEventBus.statusRank(update.status) >= LiveSmsEventBus.statusRank(existing)
            ) {
                liveStatusOverrides[update.messageId] = update.status
            }
        }
    }

    val rcsNetwork by RcsChatEngine.networkSnapshot.collectAsState()
    val rcsSession = remember(activePhone, settings, activeSim, rcsNetwork) {
        RcsChatEngine.resolveSession(context, activePhone, settings, activeSim, rcsNetwork)
    }

    var pendingSendAfterPermission by remember { mutableStateOf<String?>(null) }
    fun dispatchQuickSms(messageText: String) {
        val cleanBody = messageText.trim()
        val targetPhone = activePhone.trim()
        if (targetPhone.isBlank() || cleanBody.isBlank() || isSending) return

        val subId = activeSim?.subscriptionId ?: -1
        val simLabel = activeSim?.displayName ?: "SIM 1"
        val recipientName = resolvedContactName.ifBlank { targetPhone }
        val useRcs = rcsSession.mode == RcsTransportMode.RCS_ACTIVE
        val transportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, simLabel)
        val fastParts = SmsDispatchManager.estimateSmsPartsFast(cleanBody)
        val sendingNote = RcsChatEngine.formatStatusNote(
            status = MessageStatus.SENDING,
            useRcs = useRcs,
            readReceiptsEnabled = settings.rcsReadReceiptsEnabled,
            isEnglish = !isSw
        )

        isSending = true
        draftText = ""
        errorNotice = null

        scope.launch(Dispatchers.IO) {
            try {
                val appCtx = context.applicationContext
                val threadKey = ContactsLoader.resolveCanonicalThreadKey(targetPhone, recipientName)
                ChatEngineRuntime.withThreadSendLock(threadKey) {
                    val now = System.currentTimeMillis()
                    LiveSmsEventBus.rememberLocalMessage(threadKey, MessageDirection.OUTGOING, cleanBody, now)
                    AndroidSystemDbBridge.markSelfSmsProviderWrite()
                    val msgId = repository.insertOutgoingOrScheduled(
                        contactName = recipientName,
                        phoneNumber = targetPhone,
                        plainBody = cleanBody,
                        status = MessageStatus.SENDING,
                        statusNote = sendingNote,
                        simSlotLabel = transportTag,
                        simSubId = subId,
                        partCount = fastParts,
                        isSecretBurnAfterRead = isSecretBurn,
                        timestamp = now
                    )
                    withContext(Dispatchers.Main) {
                        lastSentMsgId = msgId
                    }
                    runCatching {
                        repository.getMessageByIdDecrypted(msgId)?.let { dec ->
                            SmsInstantCache.prependMessageMemoryOnly(dec)
                            LiveSmsEventBus.emitIncoming(dec)
                        }
                    }
                    val dispatchSubId = if (
                        settings.selectedSimSubId > 0 ||
                        (defaultResolvedSim != null && selectedSimSubId != defaultResolvedSim.subscriptionId)
                    ) {
                        subId
                    } else {
                        -1
                    }
                    val result = SmsDispatchManager.sendMultipartSms(
                        context = appCtx,
                        messageId = msgId,
                        phoneNumber = targetPhone,
                        body = cleanBody,
                        simSubId = dispatchSubId,
                        requestDeliveryReport = settings.deliveryReportsEnabled,
                        useRcsTransport = useRcs
                    )
                    if (result.isFailure) {
                        SmsDispatchManager.awaitMinimumLoadingPhase(msgId, minDurationMs = 750L)
                        SmsDispatchManager.clearDispatchStartTimestamp(msgId)
                        val err = result.exceptionOrNull()?.message.orEmpty().ifBlank { "Failed" }
                        repository.updateMessageStatus(msgId, MessageStatus.FAILED, err)
                        SmsInstantCache.updateMessageStatus(
                            appCtx, repository.getCrypto(), msgId, MessageStatus.FAILED, err, persistToDisk = false
                        )
                        LiveSmsEventBus.emitStatusUpdate(msgId, MessageStatus.FAILED, err)
                        withContext(Dispatchers.Main) {
                            isSending = false
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            isSending = false
                        }
                    }
                    SmsInstantCache.scheduleDebouncedDiskPersist(appCtx, repository.getCrypto())
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    isSending = false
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
            errorNotice = if (isSw) "Ruhusa ya SMS inahitajika" else "SMS permission required"
        }
    }

    fun triggerSend() {
        val body = draftText.trim()
        if (activePhone.isBlank()) {
            val candidate = manualRecipientInput.trim()
            if (candidate.any { it.isDigit() }) {
                activePhone = candidate
            } else {
                errorNotice = if (isSw) "Weka namba ya simu" else "Enter phone number"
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

    val cardBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val wellBg = MaterialTheme.colorScheme.surfaceContainerLow
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val deliveredAccent = if (isDark) MatteDeliveredAccentDark else MatteDeliveredAccentLight
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val quickReplies = remember(isSw) {
        if (isSw) {
            listOf("Nitakupigia", "Niko njiani", "Sawa")
        } else {
            listOf("Call you back", "On my way", "Okay")
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp, vertical = if (isImeVisible) 6.dp else 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Dynamically size the Pop View to the exact space above the keyboard so the chat is NEVER clipped
        val targetCardMaxHeight = if (isImeVisible) {
            (maxHeight - 4.dp).coerceAtLeast(220.dp)
        } else {
            (maxHeight * 0.78f).coerceIn(360.dp, 640.dp)
        }
        val targetCardMinHeight = if (activePhone.isNotBlank()) {
            minOf(targetCardMaxHeight, if (isImeVisible) 240.dp else 360.dp)
        } else {
            220.dp
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
                initialOffsetY = { it / 4 }
            )
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cardBg,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)),
                tonalElevation = 0.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(min = targetCardMinHeight, max = targetCardMaxHeight)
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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. Compact Header (Avatar + Name/Number + RCS + Call + Expand + Close)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val displayTitle = if (activePhone.isNotBlank()) {
                            resolvedContactName.ifBlank { activePhone }
                        } else {
                            if (isSw) "Ujumbe" else "Message"
                        }
                        val (avatarBg, avatarFg) = remember(activePhone, isDark) {
                            android17AvatarColors(activePhone.ifBlank { "MengiTex" }, isDark)
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(avatarBg),
                            contentAlignment = Alignment.Center
                        ) {
                            if (activePhone.isNotBlank()) {
                                Text(
                                    text = extractInitials(displayTitle),
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = avatarFg
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.MarkChatUnread,
                                    contentDescription = null,
                                    tint = avatarFg,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (activePhone.isNotBlank() && !displayTitle.equals(activePhone, ignoreCase = true)) {
                                Text(
                                    text = activePhone,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (activePhone.isNotBlank() && settings.securityLevel >= 4 && threadMessagesNewestFirst.isNotEmpty()) {
                            IconButton(
                                onClick = { revealMaskedPreview = !revealMaskedPreview }
                            ) {
                                Icon(
                                    imageVector = if (revealMaskedPreview) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (isSw) "Onyesha" else "Toggle preview",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (activePhone.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    MengiCallBridge.launchCall(context, activePhone, resolvedContactName)
                                },
                                modifier = Modifier.testTag("quick_pop_call_mengicall_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = if (isSw) "Piga Simu" else "Call",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onOpenFullApp(activePhone, resolvedContactName, draftText) },
                            modifier = Modifier.testTag("quick_pop_open_full_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = if (isSw) "Fungua" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("quick_pop_close_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = wellBg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = if (isSw) "Funga" else "Close",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor)

                    // 2. Recipient Picker (only when opened without a target phone number)
                    if (activePhone.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = wellBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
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
                                            text = if (isSw) "Namba au jina..." else "Number or name...",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PersonAdd,
                                            contentDescription = if (isSw) "Chagua" else "Select",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (quickRecipientSuggestions.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                itemsIndexed(
                                    quickRecipientSuggestions,
                                    key = { idx, item -> "${item.second}_$idx" }
                                ) { _, (cName, cPhone) ->
                                    Surface(
                                        onClick = {
                                            activePhone = cPhone
                                            manualRecipientInput = cPhone
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = wellBg,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val (sBg, sFg) = android17AvatarColors(cPhone, isDark)
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(sBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = extractInitials(cName),
                                                    fontFamily = OutfitFontFamily,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = sFg
                                                )
                                            }
                                            Text(
                                                text = cName,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Full Scrollable Live Chat Area (weight(1f) keeps messages clearly visible even when keyboard is open)
                    if (activePhone.isNotBlank()) {
                        val isMasked = settings.securityLevel >= 4 && !revealMaskedPreview
                        LazyColumn(
                            state = chatListState,
                            reverseLayout = true,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .heightIn(min = 96.dp)
                                .testTag("quick_pop_chat_list")
                        ) {
                            items(threadMessagesNewestFirst, key = { it.id }) { msg ->
                                val isOut = msg.direction == MessageDirection.OUTGOING
                                val previewText = if (msg.isSecretBurnAfterRead || isMasked) {
                                    if (isSw) "••• Siri •••" else "••• Secret •••"
                                } else {
                                    msg.body
                                }
                                val overrideStatus = liveStatusOverrides[msg.id]
                                val effectiveStatus = if (
                                    overrideStatus != null &&
                                    LiveSmsEventBus.statusRank(overrideStatus) >= LiveSmsEventBus.statusRank(msg.status)
                                ) overrideStatus else msg.status
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isOut) 14.dp else 4.dp,
                                            bottomEnd = if (isOut) 4.dp else 14.dp
                                        ),
                                        color = if (isOut) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            wellBg
                                        },
                                        modifier = Modifier.widthIn(max = 286.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = previewText,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 14.sp,
                                                lineHeight = 19.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isOut) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.align(Alignment.End),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = timeFmt.format(Date(msg.timestamp)),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 11.sp,
                                                    color = if (isOut) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isOut) {
                                                    if (effectiveStatus == MessageStatus.SENDING) {
                                                        Text(
                                                            text = if (isSw) "Inatuma..." else "Sending...",
                                                            fontFamily = OutfitFontFamily,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = com.example.ui.theme.NeonCherryRed
                                                        )
                                                        com.example.ui.components.NeonCherrySendingLoader(
                                                            size = 12.dp,
                                                            strokeWidth = 1.05.dp
                                                        )
                                                    } else {
                                                        val (icon, tint) = when (effectiveStatus) {
                                                            MessageStatus.DELIVERED -> Icons.Filled.DoneAll to deliveredAccent
                                                            MessageStatus.FAILED -> Icons.Filled.ErrorOutline to MaterialTheme.colorScheme.error
                                                            else -> Icons.Filled.Done to MaterialTheme.colorScheme.onPrimaryContainer
                                                        }
                                                        Icon(
                                                            imageVector = icon,
                                                            contentDescription = null,
                                                            tint = tint,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Compact Quick Replies (auto-hidden when typing or keyboard is open so chat stays big)
                    if (!isImeVisible && draftText.isEmpty() && activePhone.isNotBlank()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = chipText,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 5. Compact Error Line (only shown if sending actually failed)
                    if (!errorNotice.isNullOrBlank()) {
                        Text(
                            text = errorNotice.orEmpty(),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // 6. Clean Single-Row Composer Bar (Optional SIM + Secret icon + Input + Send)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (detectedSims.size > 1) {
                            Surface(
                                onClick = {
                                    val idx = detectedSims.indexOfFirst { it.subscriptionId == selectedSimSubId }
                                    val next = detectedSims[(idx + 1).mod(detectedSims.size)]
                                    selectedSimSubId = next.subscriptionId
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = wellBg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SimCard,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${(activeSim?.slotIndex ?: 0) + 1}",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { isSecretBurn = !isSecretBurn },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSecretBurn) MaterialTheme.colorScheme.primaryContainer else wellBg,
                            border = BorderStroke(
                                1.dp,
                                if (isSecretBurn) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                }
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_pop_secret_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EnhancedEncryption,
                                    contentDescription = if (isSw) "Siri" else "Secret",
                                    tint = if (isSecretBurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = wellBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp, max = 108.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 13.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (draftText.isEmpty()) {
                                    Text(
                                        text = if (isSw) rcsSession.composerHintSw else rcsSession.composerHintEn,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                            shape = RoundedCornerShape(16.dp),
                            color = if (canSend) MaterialTheme.colorScheme.primary else wellBg,
                            border = if (canSend) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_pop_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = if (isSw) "Tuma" else "Send",
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
