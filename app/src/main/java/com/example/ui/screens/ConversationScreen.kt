package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.example.ui.components.ComposerDetectedLinkBanner
import com.example.ui.components.LUXURY_COMPOSER_HEIGHT
import com.example.ui.components.LinkHighlightVisualTransformation
import com.example.ui.components.LuxuryActionMode
import com.example.ui.components.LuxuryComposerActionButton
import com.example.ui.components.LuxuryComposerCapsule
import com.example.ui.components.LuxuryComposerLeadingOrb
import com.example.ui.components.LuxurySimSwitchPopup
import com.example.ui.components.MengiLuxuryAccelerate
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.MengiMotion
import com.example.ui.components.luxuryComposerBackdrop
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import com.example.service.MengiTexNotificationManager
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.RcsChatEngine
import com.example.service.RcsConversationSession
import com.example.service.RcsEngineTelemetry
import com.example.service.RcsNetworkSnapshot
import com.example.service.RcsTransportMode
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactItem
import com.example.data.DecryptedSmsMessage
import com.example.data.DecryptedTemplate
import com.example.data.MessageDirection
import com.example.data.MessageReactionEntry
import com.example.data.MessageStatus
import com.example.security.SecuritySettings
import com.example.security.VaultCryptoManager
import com.example.service.ContactsLoader
import com.example.service.DetectedLinkSpan
import com.example.service.DetectedSimCard
import com.example.service.SmsDispatchManager
import com.example.service.SmsLinkDetector
import com.example.service.VoiceDictationHelper
import com.example.ui.components.MengiStandardEasing
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.ReferenceOutlinedCircleButton
import com.example.ui.components.VoiceWaveformVisualizer
import com.example.ui.components.mengiExpandEnter
import com.example.ui.components.mengiExpandExit
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AuraMintOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MatteDeliveredAccentDark
import com.example.ui.theme.MatteDeliveredAccentLight
import com.example.ui.theme.MatteDeliveredAccentOnPrimary
import com.example.ui.theme.MatteLightGreyWhiteBar
import com.example.ui.theme.MatteLightGreyWhiteCanvas
import com.example.ui.theme.MatteLightGreyWhiteInput
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.android17AvatarColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val chatBubbleTimeFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
}

private val chatTimelineDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
}

private val chatDetailDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
}

private fun sculptedBubbleShape(
    isOutgoing: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean
): RoundedCornerShape {
    val outer = 20.dp
    val grouped = 6.dp
    val tail = 5.dp
    return if (isOutgoing) {
        RoundedCornerShape(
            topStart = outer,
            bottomStart = outer,
            topEnd = if (isFirstInGroup) outer else grouped,
            bottomEnd = if (isLastInGroup) tail else grouped
        )
    } else {
        RoundedCornerShape(
            topEnd = outer,
            bottomEnd = outer,
            topStart = if (isFirstInGroup) outer else grouped,
            bottomStart = if (isLastInGroup) tail else grouped
        )
    }
}

private sealed interface ChatTimelineItem {
    data class DateHeader(val label: String) : ChatTimelineItem
    data class MessageRow(
        val message: DecryptedSmsMessage,
        val isFirstInGroup: Boolean = true,
        val isLastInGroup: Boolean = true
    ) : ChatTimelineItem
}

/**
 * Premium Conversation Chat Screen:
 * - Luxury gradient outgoing bubbles & layered frosted incoming bubbles
 * - Centered date separator pills (Today / Yesterday / Date)
 * - Secret burn-after-read masked cards with FLAG_SECURE reader
 * - Tap any message bubble for full delivery report, SIM details, Copy & Move to Trash
 * - Floating unlimited-typing chat dock with Secret Burn toggle, Quick Templates, Voice Mic & SIM dispatch
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationScreen(
    contactName: String,
    phoneNumber: String,
    initialDraft: String = "",
    onConsumeInitialDraft: () -> Unit = {},
    initialFocusMessageId: Long? = null,
    initialSearchQuery: String = "",
    onConsumeInitialSearchFocus: () -> Unit = {},
    allActiveMessages: List<DecryptedSmsMessage> = emptyList(),
    preIndexedThreadMessages: List<DecryptedSmsMessage>? = null,
    fullThreadHistoryMessages: List<DecryptedSmsMessage> = emptyList(),
    inFlightOptimisticMessages: List<DecryptedSmsMessage> = emptyList(),
    realIdToStableKey: Map<Long, Long> = emptyMap(),
    messageReactions: Map<Long, MessageReactionEntry> = emptyMap(),
    isChatPinned: Boolean = false,
    pinnedMessages: Map<Long, Long> = emptyMap(),
    contacts: List<ContactItem> = emptyList(),
    templates: List<DecryptedTemplate>,
    detectedSims: List<DetectedSimCard>,
    settings: SecuritySettings,
    hasSmsPermission: Boolean,
    hasMicPermission: Boolean,
    activeSecretReader: DecryptedSmsMessage?,
    onSelectSim: (Int) -> Unit,
    onTogglePinChat: () -> Unit = {},
    onTogglePinMessage: (Long) -> Unit = {},
    onUnpinMessage: (Long) -> Unit = {},
    onToggleMessageReaction: (Long, String) -> Unit = { _, _ -> },
    onSetMessageReaction: (Long, String) -> Unit = { _, _ -> },
    onRemoveMessageReaction: (Long) -> Unit = {},
    onSendDirectMessage: (body: String, isSecretBurn: Boolean, fallbackIfDenied: Boolean) -> Unit,
    onForwardMessage: (recipients: List<ContactItem>, body: String, fallbackIfDenied: Boolean) -> Unit = { _, _, _ -> },
    onSaveContactName: (newName: String, phone: String) -> Unit = { _, _ -> },
    onScheduleDraft: (draftBody: String) -> Unit,
    onOpenSecretReader: (DecryptedSmsMessage) -> Unit,
    onCloseSecretReader: (burnNow: Boolean) -> Unit,
    onMoveToTrash: (DecryptedSmsMessage) -> Unit,
    onMoveMessagesToTrash: (List<DecryptedSmsMessage>) -> Unit = { list -> list.forEach(onMoveToTrash) },
    onToggleDeliveryReport: (Boolean) -> Unit = {},
    onToggleRcsChat: (Boolean) -> Unit = {},
    onToggleRcsReadReceipts: (Boolean) -> Unit = {},
    onToggleRcsTypingIndicators: (Boolean) -> Unit = {},
    onToggleRcsAutoFallbackSms: (Boolean) -> Unit = {},
    onRetryFailedMessage: (DecryptedSmsMessage, Boolean) -> Unit = { _, _ -> },
    onChatSizeScaleChange: (Float) -> Unit = {},
    onSendAttachment: (uri: Uri, mimeType: String, displayLabel: String, caption: String) -> Unit = { _, _, _, _ -> },
    onRequestMicPermission: () -> Unit,
    onShowMessage: (String) -> Unit,
    onCopiedSensitiveText: () -> Unit = {},
    onBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val normPhone = remember(phoneNumber, contactName) {
        ContactsLoader.resolveCanonicalThreadKey(phoneNumber, contactName)
    }

    var draftText by remember(normPhone) {
        val persisted = initialDraft.ifBlank {
            com.example.data.DraftMessageStore.getDraft(context, normPhone)
        }
        mutableStateOf(persisted)
    }
    LaunchedEffect(normPhone, initialDraft) {
        if (initialDraft.isNotBlank()) {
            draftText = initialDraft
            onConsumeInitialDraft()
        }
    }
    // Automatically remember typed draft text per conversation (debounced so typing stays 120fps)
    LaunchedEffect(normPhone, draftText) {
        if (draftText.isNotEmpty()) {
            delay(250L)
        }
        com.example.data.DraftMessageStore.saveDraft(context, normPhone, draftText)
    }
    var isSecretBurnArmed by remember { mutableStateOf(false) }
    var showTemplatesTray by remember { mutableStateOf(false) }
    var activePopMessage by remember { mutableStateOf<DecryptedSmsMessage?>(null) }
    var activePopAnchorYFraction by remember { mutableFloatStateOf(0.5f) }
    var showContactProfile by remember { mutableStateOf(false) }
    var showInChatSearch by remember(normPhone, initialSearchQuery) { mutableStateOf(initialSearchQuery.isNotBlank()) }
    var inChatSearchQuery by remember(normPhone, initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var pendingFocusMessageId by remember(normPhone, initialFocusMessageId) { mutableStateOf(initialFocusMessageId) }
    var activeSearchMatchIndex by remember(normPhone) { mutableIntStateOf(0) }
    var forwardingMessageBody by remember { mutableStateOf<String?>(null) }
    var activePhoneSheetTarget by remember { mutableStateOf<String?>(null) }
    var activeLinkSheetTarget by remember { mutableStateOf<DetectedLinkSpan?>(null) }
    var partialCopyTargetMessage by remember { mutableStateOf<DecryptedSmsMessage?>(null) }
    var showKeystoreSecurityDialog by remember { mutableStateOf(false) }
    val chatKeystoreFingerprint = remember(normPhone) {
        VaultCryptoManager.computeKeystoreFingerprint(normPhone)
    }
    val chatSizeScale = settings.chatSizeScale.coerceIn(0.75f, 1.45f)

    // Left-side `+` Attachment Picker state & zero-permission Android Photo/Document launchers
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showContactNumberPicker by remember { mutableStateOf(false) }
    var pendingAttachment by remember { mutableStateOf<PendingAttachment?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val (name, size) = resolveUriFileMeta(context, uri, s.attachPhoto)
            val mime = context.contentResolver.getType(uri) ?: "image/*"
            pendingAttachment = PendingAttachment(
                uri = uri,
                mimeType = mime,
                fileName = name,
                sizeLabel = size,
                isPhoto = true
            )
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val (name, size) = resolveUriFileMeta(context, uri, s.attachDocument)
            val mime = context.contentResolver.getType(uri) ?: "*/*"
            pendingAttachment = PendingAttachment(
                uri = uri,
                mimeType = mime,
                fileName = name,
                sizeLabel = size,
                isPhoto = false
            )
        }
    }

    // Hold Multi-Select state (Mark All • Unmark All • Delete All • Copy • Share • Forward)
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedMessageIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }

    BackHandler {
        when {
            activePopMessage != null -> {
                activePopMessage = null
            }
            isSelectionMode -> {
                isSelectionMode = false
                selectedMessageIds = emptySet()
            }
            showInChatSearch -> {
                showInChatSearch = false
                inChatSearchQuery = ""
            }
            else -> onBack()
        }
    }

    val cleanTargetName = remember(contactName, normPhone) {
        val cleaned = ContactsLoader.cleanSenderIdentifier(contactName)
        if (cleaned.equals(normPhone, ignoreCase = true)) "" else cleaned
    }

    // 6G O(1) Thread Resolution + Zero-Gap Optimistic & Full SQLite History Merge:
    // Renders instantly from pre-indexed RAM bucket, merges in-flight optimistic bubbles and
    // 100% of SQLite history by stable UI identity so newly sent bubbles NEVER vanish, flash,
    // duplicate, or downgrade status across tempId -> realId promotion.
    val liveThreadMessages = if (preIndexedThreadMessages != null) {
        remember(preIndexedThreadMessages, inFlightOptimisticMessages, normPhone, cleanTargetName) {
            if (inFlightOptimisticMessages.isEmpty()) {
                preIndexedThreadMessages
            } else {
                val matchingOptimistic = filterConversationMessagesFast(inFlightOptimisticMessages, normPhone, cleanTargetName)
                if (matchingOptimistic.isEmpty()) {
                    preIndexedThreadMessages
                } else {
                    val existingIds = preIndexedThreadMessages.mapTo(HashSet(preIndexedThreadMessages.size + 4)) { it.id }
                    val extras = matchingOptimistic.filter { it.id !in existingIds }
                    if (extras.isEmpty()) preIndexedThreadMessages else preIndexedThreadMessages + extras
                }
            }
        }
    } else if (allActiveMessages.size <= 6000) {
        remember(allActiveMessages, inFlightOptimisticMessages, normPhone, cleanTargetName) {
            val base = filterConversationMessagesFast(allActiveMessages, normPhone, cleanTargetName)
            if (inFlightOptimisticMessages.isEmpty()) base
            else {
                val matchingOptimistic = filterConversationMessagesFast(inFlightOptimisticMessages, normPhone, cleanTargetName)
                if (matchingOptimistic.isEmpty()) base else base + matchingOptimistic
            }
        }
    } else {
        val asyncFiltered by androidx.compose.runtime.produceState(
            initialValue = remember(normPhone, cleanTargetName) {
                filterConversationMessagesFast(allActiveMessages, normPhone, cleanTargetName)
            },
            key1 = allActiveMessages,
            key2 = normPhone,
            key3 = cleanTargetName
        ) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                filterConversationMessagesFast(allActiveMessages, normPhone, cleanTargetName)
            }
        }
        remember(asyncFiltered, inFlightOptimisticMessages, allActiveMessages, normPhone, cleanTargetName) {
            val optimisticSource = if (inFlightOptimisticMessages.isNotEmpty()) {
                inFlightOptimisticMessages
            } else {
                allActiveMessages.takeWhile { it.id < 0L }
            }
            if (optimisticSource.isEmpty()) {
                asyncFiltered
            } else {
                val matchingOptimistic = filterConversationMessagesFast(optimisticSource, normPhone, cleanTargetName)
                if (matchingOptimistic.isEmpty()) {
                    asyncFiltered
                } else {
                    val existingIds = asyncFiltered.mapTo(HashSet(asyncFiltered.size)) { it.id }
                    val extras = matchingOptimistic.filter { it.id !in existingIds }
                    if (extras.isEmpty()) asyncFiltered else asyncFiltered + extras
                }
            }
        }
    }

    val threadMessages = remember(liveThreadMessages, fullThreadHistoryMessages, realIdToStableKey) {
        mergeConversationThreadMessages(
            liveMessages = liveThreadMessages,
            fullHistoryMessages = fullThreadHistoryMessages,
            realIdToStableKey = realIdToStableKey
        )
    }

    val secretMessagesCount = remember(threadMessages) {
        threadMessages.count { it.isSecretBurnAfterRead }
    }

    val latestIncomingReplyTimestamp = remember(threadMessages) {
        threadMessages.lastOrNull { it.direction == MessageDirection.INCOMING }?.timestamp ?: 0L
    }

    val displayedMessages = threadMessages

    val inChatMatchedMessageIds = remember(threadMessages, inChatSearchQuery) {
        val q = inChatSearchQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            val tokens = q.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
            val ids = ArrayList<Long>()
            // Newest-first so index 0 is the latest match (matching reverseLayout = true)
            for (i in threadMessages.lastIndex downTo 0) {
                val m = threadMessages[i]
                if (!m.isSecretBurnAfterRead && tokens.all { tok -> m.body.contains(tok, ignoreCase = true) }) {
                    ids.add(m.id)
                }
            }
            ids
        }
    }

    val selectedMessages = remember(displayedMessages, selectedMessageIds) {
        displayedMessages.filter { it.id in selectedMessageIds }
    }

    val selectedPlainText = remember(selectedMessages) {
        selectedMessages.filter { !it.isSecretBurnAfterRead }.joinToString("\n") { it.body }
    }

    val timelineItems = remember(displayedMessages, s.convToday, s.convYesterday) {
        buildTimelineItems(displayedMessages, s.convToday, s.convYesterday)
    }
    // Reversed view for reverseLayout = true so index 0 is ALWAYS the newest message at the bottom
    // with ZERO scrollToItem() jump or double-layout pass when opening a conversation.
    val reversedTimelineItems = remember(timelineItems) {
        timelineItems.asReversed()
    }

    val pinnedThreadMessages = remember(threadMessages, pinnedMessages) {
        if (pinnedMessages.isEmpty()) emptyList()
        else threadMessages
            .filter { it.id in pinnedMessages }
            .sortedByDescending { pinnedMessages[it.id] ?: 0L }
    }
    var activePinnedBannerIndex by remember(normPhone, pinnedThreadMessages.size) { mutableIntStateOf(0) }
    var highlightedPinnedMessageId by remember(normPhone) { mutableStateOf<Long?>(null) }
    val scrollScope = rememberCoroutineScope()

    LaunchedEffect(highlightedPinnedMessageId) {
        if (highlightedPinnedMessageId != null) {
            delay(2200L)
            highlightedPinnedMessageId = null
        }
    }

    val activeSim = remember(detectedSims, settings.selectedSimSubId) {
        com.example.service.SimCardManager.resolveEffectiveSimFromList(
            detected = detectedSims,
            preferredSubId = settings.selectedSimSubId
        )
    }
    val rcsNetwork by RcsChatEngine.networkSnapshot.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        RcsChatEngine.ensureNetworkMonitorStarted(context)
    }
    val rcsSession = remember(
        phoneNumber,
        settings.rcsChatEnabled,
        settings.rcsReadReceiptsEnabled,
        settings.rcsTypingIndicatorsEnabled,
        settings.rcsAutoFallbackSms,
        activeSim,
        rcsNetwork
    ) {
        RcsChatEngine.resolveSession(context, phoneNumber, settings, activeSim, rcsNetwork)
    }

    val copyMessageBody: (String) -> Unit = { plainBody ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("MengiTex SMS", plainBody))
        onCopiedSensitiveText()
        onShowMessage(
            if (settings.language == AppLanguage.EN) {
                if (settings.clipboardAutoClearEnabled) "Message copied (auto-clears in 30s)."
                else "Message copied."
            } else {
                if (settings.clipboardAutoClearEnabled) "Ujumbe umenakiliwa (utafutwa clipboard baada ya sek 30)."
                else "Ujumbe umenakiliwa."
            }
        )
    }

    val shareMessageBody: (String) -> Unit = { plainBody ->
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, plainBody)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, s.convActionShare))
        }
    }

    val openLinkSafe: (String) -> Unit = { url ->
        if (!SmsLinkDetector.openLinkExternally(context, url)) {
            onShowMessage(
                if (settings.language == AppLanguage.SW) "Hakuna browser iliyopatikana kufungua link hii."
                else "No browser app found to open this link."
            )
        }
    }

    // Voice dictation inside conversation (with live partial transcript + system popup fallback)
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceRms by remember { mutableFloatStateOf(0f) }
    var partialVoicePreview by remember { mutableStateOf("") }
    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                draftText = if (draftText.isBlank()) spoken else "$draftText $spoken"
                onShowMessage(
                    if (settings.language == AppLanguage.SW) "Sauti imebadilishwa kuwa maandishi. Gusa Tuma."
                    else "Voice converted to SMS text. Tap Send."
                )
            }
        }
    }
    val launchSystemVoiceFallback: () -> Unit = {
        val launched = runCatching {
            systemVoiceLauncher.launch(VoiceDictationHelper.buildSystemVoiceIntent(settings.language))
        }.isSuccess
        if (!launched) {
            onShowMessage(
                if (settings.language == AppLanguage.SW) "Huduma ya sauti haipatikani kwenye simu hii."
                else "Voice recognition is unavailable on this device."
            )
        }
    }
    val voiceHelper = remember(context) {
        VoiceDictationHelper(
            context = context,
            onListeningChanged = { listening ->
                isListeningVoice = listening
                if (!listening) partialVoicePreview = ""
            },
            onRmsLevelChanged = { rms -> voiceRms = rms },
            onPartialTranscript = { partial -> partialVoicePreview = partial },
            onFinalTranscript = { spoken ->
                partialVoicePreview = ""
                val clean = spoken.trim()
                if (clean.isNotEmpty()) {
                    draftText = if (draftText.isBlank()) clean else "$draftText $clean"
                    onShowMessage(
                        if (settings.language == AppLanguage.SW) "Sauti imeingizwa kwenye ujumbe. Gusa Tuma."
                        else "Voice added to message. Tap Send."
                    )
                }
            },
            onError = { err -> onShowMessage(err) },
            onRequestSystemFallback = launchSystemVoiceFallback
        )
    }
    DisposableEffect(voiceHelper) {
        onDispose { voiceHelper.stopListening() }
    }

    val listState = rememberLazyListState()
    val newestMessageStableKey = displayedMessages.lastOrNull()?.let { msg ->
        realIdToStableKey[msg.id] ?: msg.id
    }
    var lastObservedNewestStableKey by remember(normPhone) { mutableStateOf(newestMessageStableKey) }
    LaunchedEffect(newestMessageStableKey) {
        val prev = lastObservedNewestStableKey
        lastObservedNewestStableKey = newestMessageStableKey
        if (prev != null &&
            newestMessageStableKey != null &&
            prev != newestMessageStableKey &&
            pendingFocusMessageId == null &&
            listState.firstVisibleItemIndex in 1..3
        ) {
            listState.animateScrollToItem(0)
        }
    }

    // Jump straight to a search-matched SMS as soon as the thread (or full SQLite history) contains it
    LaunchedEffect(pendingFocusMessageId, reversedTimelineItems) {
        val targetId = pendingFocusMessageId ?: return@LaunchedEffect
        val targetIndex = reversedTimelineItems.indexOfFirst {
            it is ChatTimelineItem.MessageRow && it.message.id == targetId
        }
        if (targetIndex >= 0) {
            val matchPos = inChatMatchedMessageIds.indexOf(targetId)
            if (matchPos >= 0) {
                activeSearchMatchIndex = matchPos
            }
            highlightedPinnedMessageId = targetId
            pendingFocusMessageId = null
            onConsumeInitialSearchFocus()
            listState.scrollToItem(targetIndex)
        }
    }

    // When typing inside the in-chat search bar, jump to the latest matching SMS automatically
    LaunchedEffect(inChatSearchQuery, inChatMatchedMessageIds) {
        if (inChatSearchQuery.isBlank() || pendingFocusMessageId != null) return@LaunchedEffect
        val firstMatchId = inChatMatchedMessageIds.firstOrNull() ?: return@LaunchedEffect
        activeSearchMatchIndex = 0
        val targetIndex = reversedTimelineItems.indexOfFirst {
            it is ChatTimelineItem.MessageRow && it.message.id == firstMatchId
        }
        if (targetIndex >= 0) {
            highlightedPinnedMessageId = firstMatchId
            listState.animateScrollToItem(targetIndex)
        }
    }

    // Zero-IPC pure-Kotlin part counter so typing and tapping Send never block the UI thread
    val partCount = remember(draftText) {
        if (draftText.isEmpty()) 0
        else SmsDispatchManager.estimateSmsPartsFast(draftText)
    }

    val isDarkTheme = LocalIsDarkTheme.current
    val chatCanvasBg = if (isDarkTheme) MaterialTheme.colorScheme.background else MatteLightGreyWhiteCanvas
    val chatChromeBg = if (isDarkTheme) MaterialTheme.colorScheme.surface else MatteLightGreyWhiteBar
    val chatInputBg = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MatteLightGreyWhiteInput
    val chatDividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDarkTheme) 0.55f else 0.72f)
    val (convAvatarBg, convAvatarFg) = remember(normPhone, isDarkTheme) {
        android17AvatarColors(normPhone, isDarkTheme)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(chatCanvasBg)
            .imePadding()
    ) {
        // 1. Clean Edge-to-Edge Matte Top Bar (Grey-White in Light Mode, Jet Dark Blue in Dark Mode)
        Surface(
            color = if (isSelectionMode) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                chatChromeBg
            },
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isSelectionMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    isSelectionMode = false
                                    selectedMessageIds = emptySet()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("selection_exit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = s.btnClose,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = s.convSelectedCount(selectedMessageIds.size),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                Text(
                                    text = "${selectedMessageIds.size}/${displayedMessages.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelectionTopChip(
                                icon = Icons.Filled.SelectAll,
                                label = s.convMarkAll,
                                accentColor = MaterialTheme.colorScheme.primary,
                                enabled = displayedMessages.isNotEmpty(),
                                onClick = {
                                    selectedMessageIds = displayedMessages.map { it.id }.toSet()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("selection_mark_all_button")
                            )
                            SelectionTopChip(
                                icon = Icons.Filled.Deselect,
                                label = s.convUnmarkAll,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                enabled = selectedMessageIds.isNotEmpty(),
                                onClick = {
                                    selectedMessageIds = emptySet()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("selection_unmark_all_button")
                            )
                            SelectionTopChip(
                                icon = Icons.Filled.DeleteSweep,
                                label = s.convDeleteAll,
                                accentColor = MaterialTheme.colorScheme.error,
                                enabled = displayedMessages.isNotEmpty(),
                                onClick = {
                                    if (selectedMessageIds.isEmpty()) {
                                        selectedMessageIds = displayedMessages.map { it.id }.toSet()
                                    }
                                    showDeleteSelectedConfirm = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("selection_delete_all_button")
                            )
                        }
                    }
                } else {
                    var showHeaderMoreMenu by remember { mutableStateOf(false) }
                    val isSw = settings.language == AppLanguage.SW
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                                .heightIn(min = 64.dp)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("conversation_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = s.cdBack,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showContactProfile = true }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("conversation_open_profile_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(convAvatarBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = extractInitials(contactName),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        ),
                                        color = convAvatarFg
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = contactName.ifBlank { phoneNumber },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 16.5.sp,
                                                lineHeight = 20.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isChatPinned) {
                                            Icon(
                                                imageVector = Icons.Filled.PushPin,
                                                contentDescription = if (isSw) "Imebandikwa" else "Pinned",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .size(13.dp)
                                                    .rotate(45f)
                                            )
                                        }
                                    }
                                    val subtitleText = buildString {
                                        if (contactName.isNotBlank() && contactName != phoneNumber) {
                                            append(phoneNumber)
                                        }
                                        if (activeSim != null) {
                                            if (isNotEmpty()) append("  ·  ")
                                            append("SIM ${activeSim.slotIndex}")
                                        }
                                    }
                                    if (subtitleText.isNotEmpty()) {
                                        Text(
                                            text = subtitleText,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 12.sp,
                                                lineHeight = 15.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    com.example.service.MengiCallBridge.launchCall(context, phoneNumber, contactName)
                                },
                                modifier = Modifier.testTag("conversation_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = if (isSw) "Piga Simu" else "Call",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { showHeaderMoreMenu = true },
                                    modifier = Modifier.testTag("conversation_more_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = if (isSw) "Zaidi" else "More",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showHeaderMoreMenu,
                                    onDismissRequest = { showHeaderMoreMenu = false },
                                    containerColor = chatInputBg,
                                    shape = RoundedCornerShape(22.dp),
                                    border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = true)),
                                    shadowElevation = 8.dp
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                s.convProfileSearch,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Filled.Search,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHeaderMoreMenu = false
                                            showInChatSearch = !showInChatSearch
                                            if (!showInChatSearch) inChatSearchQuery = ""
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (isSw) {
                                                    if (isChatPinned) "Ondoa bandiko" else "Bandika juu"
                                                } else {
                                                    if (isChatPinned) "Unpin chat" else "Pin chat"
                                                },
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isChatPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .rotate(45f)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHeaderMoreMenu = false
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTogglePinChat()
                                        }
                                    )
                                    if (detectedSims.size > 1 && activeSim != null) {
                                        val idx = detectedSims.indexOfFirst { it.subscriptionId == activeSim.subscriptionId }
                                        val nextSim = detectedSims[(idx + 1) % detectedSims.size]
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (isSw) "Badili kwenda SIM ${nextSim.slotIndex}" else "Switch to SIM ${nextSim.slotIndex}",
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
                                            leadingIcon = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Filled.SimCard,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            },
                                            onClick = {
                                                showHeaderMoreMenu = false
                                                onSelectSim(nextSim.subscriptionId)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            val stateLabel = if (settings.deliveryReportsEnabled) {
                                                if (isSw) "Imewashwa" else "On"
                                            } else {
                                                if (isSw) "Imezimwa" else "Off"
                                            }
                                            Text(
                                                "${s.settingsDeliveryReportTitle} ($stateLabel)",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Filled.DoneAll,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHeaderMoreMenu = false
                                            onToggleDeliveryReport(!settings.deliveryReportsEnabled)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                s.convProfileTitle,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Filled.Info,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHeaderMoreMenu = false
                                            showContactProfile = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isSw) "Usalama wa ujumbe" else "Encryption info",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHeaderMoreMenu = false
                                            showKeystoreSecurityDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.65.dp, color = chatDividerColor)
                }
            }
        }

        // 1a. Pinned SMS Banner (tap to jump smoothly to pinned SMS, cycles if multiple)
        AnimatedVisibility(
            visible = pinnedThreadMessages.isNotEmpty(),
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            val safeIdx = if (pinnedThreadMessages.isEmpty()) 0 else activePinnedBannerIndex % pinnedThreadMessages.size
            val currentPinnedMsg = pinnedThreadMessages.getOrNull(safeIdx)
            if (currentPinnedMsg != null) {
                val isSw = settings.language == AppLanguage.SW
                val pinPreviewText = if (currentPinnedMsg.isSecretBurnAfterRead) {
                    s.secretCardMask
                } else {
                    currentPinnedMsg.body.replace('\n', ' ').trim()
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = true)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .premiumBounceClickable(pressedScale = 0.985f) {
                            val targetIndex = reversedTimelineItems.indexOfFirst {
                                it is ChatTimelineItem.MessageRow && it.message.id == currentPinnedMsg.id
                            }
                            if (targetIndex >= 0) {
                                highlightedPinnedMessageId = currentPinnedMsg.id
                                scrollScope.launch {
                                    listState.animateScrollToItem(targetIndex)
                                }
                            }
                            if (pinnedThreadMessages.size > 1) {
                                activePinnedBannerIndex = (safeIdx + 1) % pinnedThreadMessages.size
                            }
                        }
                        .testTag("conversation_pinned_sms_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(15.dp)
                                    .rotate(45f)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = if (pinnedThreadMessages.size > 1) {
                                    if (isSw) "SMS Iliyobandikwa (${safeIdx + 1}/${pinnedThreadMessages.size})"
                                    else "Pinned SMS (${safeIdx + 1}/${pinnedThreadMessages.size})"
                                } else {
                                    if (isSw) "SMS Iliyobandikwa" else "Pinned SMS"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                            Text(
                                text = pinPreviewText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onUnpinMessage(currentPinnedMsg.id) },
                            modifier = Modifier.testTag("conversation_unpin_sms_banner_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isSw) "Ondoa Bandiko la SMS" else "Unpin SMS",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }

        // 1b. Optional Live In-Chat Search Pill
        AnimatedVisibility(
            visible = showInChatSearch,
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            var inChatSearchFocused by remember { mutableStateOf(false) }
            val isInChatSearchActive = inChatSearchFocused || inChatSearchQuery.isNotEmpty()
            val inChatBg by animateColorAsState(
                targetValue = when {
                    inChatSearchFocused -> MaterialTheme.colorScheme.surfaceContainerHigh
                    inChatSearchQuery.isNotEmpty() -> MaterialTheme.colorScheme.surfaceContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
                animationSpec = tween(160),
                label = "in_chat_search_bg"
            )
            val inChatBorder by animateColorAsState(
                targetValue = if (isInChatSearchActive) {
                    MaterialTheme.colorScheme.primary.copy(alpha = if (inChatSearchFocused) 0.78f else 0.50f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.68f)
                },
                animationSpec = tween(160),
                label = "in_chat_search_border"
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = inChatBg,
                border = BorderStroke(if (inChatSearchFocused) 1.35.dp else 1.dp, inChatBorder),
                tonalElevation = if (isInChatSearchActive) 2.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .heightIn(min = 52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 15.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = if (isInChatSearchActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(19.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(18.dp)
                            .background(
                                if (isInChatSearchActive) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f)
                                }
                            )
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (inChatSearchQuery.isEmpty()) {
                            Text(
                                text = s.convSearchInChatHint,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inChatSearchQuery,
                            onValueChange = { inChatSearchQuery = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .onFocusChanged { inChatSearchFocused = it.isFocused }
                                .testTag("conversation_search_input")
                        )
                    }
                    if (inChatSearchQuery.isNotEmpty()) {
                        val matchCount = inChatMatchedMessageIds.size
                        val displayIdx = if (matchCount == 0) 0 else (activeSearchMatchIndex % matchCount) + 1
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (matchCount == 0) "0" else "$displayIdx/$matchCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (matchCount > 1) {
                            IconButton(
                                onClick = {
                                    // Up = older match (higher index in newest-first list)
                                    val nextIdx = (activeSearchMatchIndex + 1) % matchCount
                                    activeSearchMatchIndex = nextIdx
                                    val targetId = inChatMatchedMessageIds[nextIdx]
                                    val tlIdx = reversedTimelineItems.indexOfFirst {
                                        it is ChatTimelineItem.MessageRow && it.message.id == targetId
                                    }
                                    if (tlIdx >= 0) {
                                        highlightedPinnedMessageId = targetId
                                        scrollScope.launch { listState.animateScrollToItem(tlIdx) }
                                    }
                                },
                                modifier = Modifier.testTag("conversation_search_prev_match")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowUp,
                                    contentDescription = if (settings.language == AppLanguage.SW) "Ujumbe uliopita" else "Previous match",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    // Down = newer match (lower index in newest-first list)
                                    val prevIdx = if (activeSearchMatchIndex <= 0) matchCount - 1 else activeSearchMatchIndex - 1
                                    activeSearchMatchIndex = prevIdx
                                    val targetId = inChatMatchedMessageIds[prevIdx]
                                    val tlIdx = reversedTimelineItems.indexOfFirst {
                                        it is ChatTimelineItem.MessageRow && it.message.id == targetId
                                    }
                                    if (tlIdx >= 0) {
                                        highlightedPinnedMessageId = targetId
                                        scrollScope.launch { listState.animateScrollToItem(tlIdx) }
                                    }
                                },
                                modifier = Modifier.testTag("conversation_search_next_match")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = if (settings.language == AppLanguage.SW) "Ujumbe unaofuata" else "Next match",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            inChatSearchQuery = ""
                            showInChatSearch = false
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = s.btnClose,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Conversation Timeline Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (timelineItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 28.dp)
                        .widthIn(max = 340.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(convAvatarBg)
                                .clickable { showContactProfile = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = extractInitials(contactName),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = convAvatarFg
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = contactName.ifBlank { phoneNumber },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (contactName.isNotBlank() && contactName != phoneNumber) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = phoneNumber,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = s.convNoMessagesYet,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp, Alignment.Bottom),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                    items(
                        items = reversedTimelineItems,
                        key = { item ->
                            when (item) {
                                is ChatTimelineItem.DateHeader -> "date_${item.label}"
                                is ChatTimelineItem.MessageRow -> {
                                    val stableKey = realIdToStableKey[item.message.id] ?: item.message.id
                                    "msg_$stableKey"
                                }
                            }
                        },
                        contentType = { item ->
                            when (item) {
                                is ChatTimelineItem.DateHeader -> "date_header"
                                is ChatTimelineItem.MessageRow -> if (item.message.direction == MessageDirection.OUTGOING) "outgoing" else "incoming"
                            }
                        }
                    ) { item ->
                        when (item) {
                            is ChatTimelineItem.DateHeader -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem(
                                            fadeInSpec = tween(210, easing = MengiLuxuryDecelerate),
                                            placementSpec = MengiMotion.intOffsetSpatialSilk(),
                                            fadeOutSpec = tween(150, easing = MengiLuxuryAccelerate)
                                        )
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(
                                            0.65.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                                        )
                                    ) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                letterSpacing = 0.3.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 4.5.dp)
                                        )
                                    }
                                }
                            }

                            is ChatTimelineItem.MessageRow -> {
                                val msgId = item.message.id
                                val isRowSelected = isSelectionMode && msgId in selectedMessageIds
                                val isMsgPinned = msgId in pinnedMessages
                                val isJumpHighlighted = highlightedPinnedMessageId == msgId
                                val isInlineBarOpen = !isSelectionMode && activePopMessage?.id == msgId
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem(
                                            fadeInSpec = tween(220, easing = MengiLuxuryDecelerate),
                                            placementSpec = MengiMotion.intOffsetSpatialSilk(),
                                            fadeOutSpec = tween(160, easing = MengiLuxuryAccelerate)
                                        )
                                        .padding(top = if (item.isFirstInGroup) 10.dp else 0.dp)
                                ) {
                                    PremiumChatBubble(
                                        message = item.message,
                                        isDarkTheme = isDarkTheme,
                                        isFirstInGroup = item.isFirstInGroup,
                                        isLastInGroup = item.isLastInGroup,
                                        reaction = messageReactions[msgId],
                                        isPinned = isMsgPinned,
                                        isJumpHighlighted = isJumpHighlighted,
                                        isSelectionMode = isSelectionMode,
                                        isSelected = isRowSelected,
                                        chatSizeScale = chatSizeScale,
                                        latestIncomingReplyTimestamp = latestIncomingReplyTimestamp,
                                        highlightQuery = inChatSearchQuery,
                                        onTapSecret = {
                                            if (isSelectionMode) {
                                                selectedMessageIds = if (isRowSelected) {
                                                    selectedMessageIds - msgId
                                                } else {
                                                    selectedMessageIds + msgId
                                                }
                                            } else {
                                                onOpenSecretReader(item.message)
                                            }
                                        },
                                        onTapNormal = { yFrac ->
                                            if (isSelectionMode) {
                                                selectedMessageIds = if (isRowSelected) {
                                                    selectedMessageIds - msgId
                                                } else {
                                                    selectedMessageIds + msgId
                                                }
                                            } else {
                                                activePopAnchorYFraction = yFrac
                                                activePopMessage = if (activePopMessage?.id == msgId) null else item.message
                                            }
                                        },
                                        onLongPress = { yFrac ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (isSelectionMode) {
                                                selectedMessageIds = if (isRowSelected) {
                                                    selectedMessageIds - msgId
                                                } else {
                                                    selectedMessageIds + msgId
                                                }
                                            } else {
                                                activePopAnchorYFraction = yFrac
                                                activePopMessage = if (activePopMessage?.id == msgId) null else item.message
                                            }
                                        },
                                        onCallPhoneNumber = { num ->
                                            com.example.service.MengiCallBridge.launchCall(context, num, contactName)
                                        },
                                        onCopyPhoneNumber = { num ->
                                            copyMessageBody(num)
                                        },
                                        onOpenPhoneNumberOptions = { num ->
                                            activePhoneSheetTarget = num
                                        },
                                        onOpenLink = { linkUrl ->
                                            openLinkSafe(linkUrl)
                                        },
                                        onCopyLink = { linkUrl ->
                                            copyMessageBody(linkUrl)
                                        },
                                        onOpenLinkOptions = { linkSpan ->
                                            activeLinkSheetTarget = linkSpan
                                        },
                                        onRetryMessage = { msg, forceSms ->
                                            onRetryFailedMessage(msg, forceSms)
                                        }
                                    )

                                    AnimatedVisibility(
                                        visible = isInlineBarOpen,
                                        enter = mengiExpandEnter(),
                                        exit = mengiExpandExit()
                                    ) {
                                        val msg = item.message
                                        InlineMessageHorizontalBar(
                                            message = msg,
                                            currentReaction = messageReactions[msgId],
                                            isPinned = isMsgPinned,
                                            onReactEmoji = { emoji ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onToggleMessageReaction(msgId, emoji)
                                            },
                                            onRemoveReaction = {
                                                onRemoveMessageReaction(msgId)
                                            },
                                            onCopy = {
                                                copyMessageBody(msg.body)
                                                activePopMessage = null
                                            },
                                            onShare = {
                                                shareMessageBody(msg.body)
                                                activePopMessage = null
                                            },
                                            onForward = {
                                                forwardingMessageBody = msg.body
                                                activePopMessage = null
                                            },
                                            onMoveToTrash = {
                                                onMoveToTrash(msg)
                                                activePopMessage = null
                                            },
                                            onQuoteReply = {
                                                val snippet = msg.body.replace('\n', ' ').take(90)
                                                val quoted = "\"$snippet\"\n"
                                                draftText = if (draftText.isBlank()) quoted else "$quoted$draftText"
                                                activePopMessage = null
                                            },
                                            onSelectPartialText = {
                                                partialCopyTargetMessage = msg
                                                activePopMessage = null
                                            },
                                            onEditInComposer = {
                                                draftText = if (draftText.isBlank()) msg.body else "$draftText\n${msg.body}"
                                                activePopMessage = null
                                            },
                                            onSelectMultiple = {
                                                isSelectionMode = true
                                                selectedMessageIds = selectedMessageIds + msgId
                                                activePopMessage = null
                                            },
                                            onScheduleMessage = {
                                                val bodyToSchedule = msg.body
                                                activePopMessage = null
                                                onScheduleDraft(bodyToSchedule)
                                            },
                                            onTogglePinMessage = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onTogglePinMessage(msgId)
                                                activePopMessage = null
                                            },
                                            onCopySpecificText = { specificText ->
                                                copyMessageBody(specificText)
                                                activePopMessage = null
                                            },
                                            onCallPhoneNumber = { num ->
                                                activePopMessage = null
                                                com.example.service.MengiCallBridge.launchCall(context, num, contactName)
                                            },
                                            onOpenLink = { linkUrl ->
                                                activePopMessage = null
                                                openLinkSafe(linkUrl)
                                            },
                                            onDismiss = { activePopMessage = null }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Optional Secret Burn Armed Strip
        AnimatedVisibility(
            visible = isSecretBurnArmed,
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.convSecretArmed,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 4. Optional Live Voice Waveform & Real-Time Transcript Bar (floating sculpted pill)
        AnimatedVisibility(
            visible = isListeningVoice,
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        0.95.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.50f)
                    ),
                    shadowElevation = if (isDarkTheme) 0.dp else 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PulsingStatusDot(
                            color = MaterialTheme.colorScheme.error,
                            size = 7.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = partialVoicePreview.ifBlank {
                                    if (settings.language == AppLanguage.SW) "Inasikiliza — ongea ujumbe wako…" else s.voiceListeningHint
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (settings.language == AppLanguage.SW) "Sauti → Maandishi ya SMS" else "Voice → SMS text",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        VoiceWaveformVisualizer(
                            rmsLevel = voiceRms,
                            color = MaterialTheme.colorScheme.primary,
                            barCount = 5
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { voiceHelper.finishListening() }
                                .testTag("conversation_voice_done_button")
                        ) {
                            Text(
                                text = if (settings.language == AppLanguage.SW) "Maliza" else "Done",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Optional Quick Templates Strip
        AnimatedVisibility(
            visible = showTemplatesTray && templates.isNotEmpty(),
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(templates, key = { it.id }) { tmpl ->
                    Surface(
                        onClick = {
                            draftText = if (draftText.isBlank()) tmpl.body else "$draftText ${tmpl.body}"
                            showTemplatesTray = false
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 196.dp)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = tmpl.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tmpl.body,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 6. Bottom Dock: Full-Width Android 17 Multi-Select Action Bar OR Composer Dock
        if (isSelectionMode) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val hasCopyableText = selectedPlainText.isNotBlank()
                    SelectionBottomActionButton(
                        icon = Icons.Filled.ContentCopy,
                        label = s.convActionCopy,
                        accentColor = MaterialTheme.colorScheme.primary,
                        enabled = hasCopyableText,
                        onClick = {
                            copyMessageBody(selectedPlainText)
                            isSelectionMode = false
                            selectedMessageIds = emptySet()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selection_action_copy")
                    )
                    SelectionBottomActionButton(
                        icon = Icons.Filled.Share,
                        label = s.convActionShare,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        enabled = hasCopyableText,
                        onClick = {
                            shareMessageBody(selectedPlainText)
                            isSelectionMode = false
                            selectedMessageIds = emptySet()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selection_action_share")
                    )
                    SelectionBottomActionButton(
                        icon = Icons.AutoMirrored.Filled.Forward,
                        label = s.convActionForward,
                        accentColor = MaterialTheme.colorScheme.onSurface,
                        enabled = hasCopyableText,
                        onClick = {
                            forwardingMessageBody = selectedPlainText
                            isSelectionMode = false
                            selectedMessageIds = emptySet()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selection_action_forward")
                    )
                    SelectionBottomActionButton(
                        icon = Icons.Filled.DeleteOutline,
                        label = s.btnDelete,
                        accentColor = MaterialTheme.colorScheme.error,
                        enabled = selectedMessages.isNotEmpty(),
                        onClick = { showDeleteSelectedConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selection_action_delete")
                    )
                }
            }
        } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryComposerBackdrop(chatCanvasBg)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            val isSw = settings.language == AppLanguage.SW
            var isComposerFocused by remember { mutableStateOf(false) }
            var showSendSimPopup by remember { mutableStateOf(false) }
            val composerPillFg = MaterialTheme.colorScheme.onSurface
            val composerPillHint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
            val canSend = draftText.isNotBlank() || pendingAttachment != null
            val draftLinks = remember(draftText) { SmsLinkDetector.extractLinksFromText(draftText) }
            val showTopUtilityRow = isSecretBurnArmed || draftText.length >= 120

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Status Pill flush over Send Jewel (only when Secret Burn is armed or long draft >= 120 chars)
                AnimatedVisibility(
                    visible = showTopUtilityRow,
                    enter = mengiExpandEnter(),
                    exit = mengiExpandExit()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier.width(LUXURY_COMPOSER_HEIGHT),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSecretBurnArmed) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable(
                                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = null,
                                            onClick = { isSecretBurnArmed = false }
                                        )
                                        .testTag("conversation_secret_toggle"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.tertiary,
                                        shadowElevation = if (isDarkTheme) 0.dp else 2.dp,
                                        modifier = Modifier
                                            .width(LUXURY_COMPOSER_HEIGHT)
                                            .height(36.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.LocalFireDepartment,
                                                contentDescription = s.secretBurnToggleTitle,
                                                tint = MaterialTheme.colorScheme.onTertiary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            if (draftText.length >= 120) {
                                                Text(
                                                    text = "${draftText.length}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = OutfitFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onTertiary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (draftText.length >= 120) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.85.dp, chatDividerColor),
                                    modifier = Modifier
                                        .width(LUXURY_COMPOSER_HEIGHT)
                                        .height(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (partCount > 1) "${draftText.length}·$partCount" else "${draftText.length}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Recognized Link Chip above composer when typing or pasting a link
                AnimatedVisibility(
                    visible = draftLinks.isNotEmpty(),
                    enter = mengiExpandEnter(),
                    exit = mengiExpandExit()
                ) {
                    ComposerDetectedLinkBanner(
                        links = draftLinks,
                        isSw = isSw,
                        onOpenLink = { link -> openLinkSafe(link.openUrl) },
                        onCopyLink = { link -> copyMessageBody(link.openUrl) },
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                // Pending Photo / Document Attachment Chip
                val attached = pendingAttachment
                AnimatedVisibility(
                    visible = attached != null,
                    enter = mengiExpandEnter(),
                    exit = mengiExpandExit()
                ) {
                    if (attached != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = chatInputBg,
                            border = BorderStroke(0.85.dp, chatDividerColor),
                            shadowElevation = if (isDarkTheme) 0.dp else 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (attached.isPhoto) Icons.Filled.PhotoLibrary else Icons.Filled.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = attached.fileName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = composerPillFg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (attached.sizeLabel.isNotEmpty()) {
                                        Text(
                                            text = attached.sizeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { pendingAttachment = null }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = s.btnClose,
                                        tint = composerPillHint,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Matched Signature Pair: Floating 58dp Input Capsule + Matched 58dp Sculpted Action Jewel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    LuxuryComposerCapsule(
                        isFocused = isComposerFocused,
                        isSecretBurnArmed = isSecretBurnArmed,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box {
                            val attachRotation by animateFloatAsState(
                                targetValue = if (showAttachmentSheet) 45f else 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.68f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "composer_attach_rot"
                            )
                            LuxuryComposerLeadingOrb(
                                icon = Icons.Filled.Add,
                                contentDescription = s.attachSheetTitle,
                                active = showAttachmentSheet,
                                iconRotationDeg = attachRotation,
                                testTag = "conversation_attach_button",
                                onClick = { showAttachmentSheet = !showAttachmentSheet }
                            )

                            if (showAttachmentSheet) {
                                ConversationAttachmentPopView(
                                    onPickPhoto = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onPickDocument = {
                                        documentPickerLauncher.launch(arrayOf("*/*"))
                                    },
                                    onPickContactNumber = {
                                        showContactNumberPicker = true
                                    },
                                    onOpenTemplates = {
                                        showTemplatesTray = true
                                    },
                                    onToggleSecret = {
                                        isSecretBurnArmed = !isSecretBurnArmed
                                    },
                                    onScheduleSms = {
                                        onScheduleDraft(draftText)
                                    },
                                    onDismiss = { showAttachmentSheet = false },
                                    isSecretBurnArmed = isSecretBurnArmed
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .align(Alignment.CenterVertically)
                                .padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (draftText.isEmpty()) {
                                Text(
                                    text = if (rcsSession.mode != RcsTransportMode.SMS_STANDARD) {
                                        if (isSw) rcsSession.composerHintSw else rcsSession.composerHintEn
                                    } else {
                                        s.convInputPlaceholder
                                    },
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 15.5.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = composerPillHint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                minLines = 1,
                                maxLines = 6,
                                visualTransformation = LinkHighlightVisualTransformation(MaterialTheme.colorScheme.primary),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    color = composerPillFg,
                                    fontSize = 15.5.sp,
                                    lineHeight = 21.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isComposerFocused = it.isFocused }
                                    .testTag("conversation_message_input")
                            )
                        }
                    }

                    val actionMode = when {
                        isListeningVoice -> LuxuryActionMode.VOICE_RECORDING
                        canSend -> LuxuryActionMode.SEND_READY
                        else -> LuxuryActionMode.VOICE_MIC
                    }
                    Box {
                        LuxuryComposerActionButton(
                            mode = actionMode,
                            isSecretBurnArmed = isSecretBurnArmed,
                            contentDescription = when (actionMode) {
                                LuxuryActionMode.VOICE_RECORDING -> s.btnClose
                                LuxuryActionMode.SEND_READY, LuxuryActionMode.SEND_DISABLED -> s.btnSendCount(1)
                                LuxuryActionMode.VOICE_MIC -> s.voiceDictateBtn
                            },
                            testTag = if (canSend) "conversation_send_button" else "conversation_mic_button",
                            onClick = {
                                if (canSend) {
                                    val currentAtt = pendingAttachment
                                    val textToSend = draftText
                                    if (currentAtt != null) {
                                        val label = if (currentAtt.sizeLabel.isNotEmpty()) {
                                            "${currentAtt.fileName} (${currentAtt.sizeLabel})"
                                        } else {
                                            currentAtt.fileName
                                        }
                                        pendingAttachment = null
                                        draftText = ""
                                        onSendAttachment(
                                            currentAtt.uri,
                                            currentAtt.mimeType,
                                            label,
                                            textToSend
                                        )
                                    } else {
                                        draftText = ""
                                        if (listState.firstVisibleItemIndex > 0) {
                                            scrollScope.launch { listState.scrollToItem(0) }
                                        }
                                        onSendDirectMessage(textToSend, isSecretBurnArmed, !hasSmsPermission)
                                    }
                                } else {
                                    if (!hasMicPermission) {
                                        onRequestMicPermission()
                                        return@LuxuryComposerActionButton
                                    }
                                    if (isListeningVoice) {
                                        voiceHelper.finishListening()
                                    } else {
                                        voiceHelper.startListening(settings.language)
                                    }
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showSendSimPopup = true
                            }
                        )

                        LuxurySimSwitchPopup(
                            expanded = showSendSimPopup,
                            sims = detectedSims,
                            activeSim = activeSim,
                            isSw = isSw,
                            onSelectSim = onSelectSim,
                            onDismiss = { showSendSimPopup = false }
                        )
                    }
                }
            }
        }
        }
    }

    // Batch Delete Selected Confirmation Dialog
    if (showDeleteSelectedConfirm && selectedMessages.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            title = { Text(s.convDeleteSelectedTitle) },
            text = { Text(s.convDeleteSelectedBody(selectedMessages.size)) },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = selectedMessages.toList()
                        showDeleteSelectedConfirm = false
                        isSelectionMode = false
                        selectedMessageIds = emptySet()
                        onMoveMessagesToTrash(toDelete)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(s.btnDelete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedConfirm = false }) {
                    Text(s.btnCancel)
                }
            }
        )
    }

    // Secret Burn-After-Read Reader Dialog
    if (activeSecretReader != null) {
        SecretBurnReaderDialog(
            message = activeSecretReader,
            autoBurnOnClose = activeSecretReader.isSecretBurnAfterRead || settings.autoDeleteSecretAfterRead,
            onClose = onCloseSecretReader
        )
    }

    // Contact Profile Sheet (tapping avatar/name in header)
    if (showContactProfile) {
        ContactProfileModalSheet(
            contactName = contactName,
            phoneNumber = phoneNumber,
            totalMessages = threadMessages.size,
            secretMessages = secretMessagesCount,
            activeSim = activeSim,
            onSearchInChat = { showInChatSearch = true },
            onScheduleSms = { onScheduleDraft(draftText) },
            onSaveContactName = { newName -> onSaveContactName(newName, phoneNumber) },
            onCopiedSensitiveText = onCopiedSensitiveText,
            onShowMessage = onShowMessage,
            onOpenAsBubble = {
                val lastMsg = displayedMessages.lastOrNull()?.body.orEmpty()
                MengiTexNotificationManager.launchConversationBubble(
                    context = context,
                    senderTitle = contactName,
                    phoneNumber = phoneNumber,
                    lastMessage = lastMsg,
                    settings = settings
                )
            },
            onDismiss = { showContactProfile = false }
        )
    }

    // Phone Number Quick Action Sheet (when tapping a phone number sent inside a chat message)
    val targetPhoneForSheet = activePhoneSheetTarget
    if (targetPhoneForSheet != null) {
        PhoneNumberQuickActionSheet(
            phoneNumber = targetPhoneForSheet,
            onCall = { num ->
                com.example.service.MengiCallBridge.launchCall(context, num, contactName)
            },
            onCopy = { num ->
                copyMessageBody(num)
            },
            onInsertInComposer = { num ->
                draftText = if (draftText.isBlank()) num else "$draftText $num"
            },
            onSaveToContacts = { num ->
                onSaveContactName(num, num)
            },
            onDismiss = { activePhoneSheetTarget = null }
        )
    }

    // Link Quick Action Sheet (when tapping a recognized link inside a chat message)
    val targetLinkForSheet = activeLinkSheetTarget
    if (targetLinkForSheet != null) {
        LinkQuickActionSheet(
            link = targetLinkForSheet,
            onOpenInBrowser = { linkUrl -> openLinkSafe(linkUrl) },
            onCopyLink = { linkUrl -> copyMessageBody(linkUrl) },
            onShareLink = { linkUrl -> shareMessageBody(linkUrl) },
            onInsertInComposer = { linkUrl ->
                draftText = if (draftText.isBlank()) linkUrl else "$draftText $linkUrl"
            },
            onDismiss = { activeLinkSheetTarget = null }
        )
    }

    // Select & Copy Part of Text / Numbers Dialog
    val partialMsg = partialCopyTargetMessage
    if (partialMsg != null) {
        SelectAndCopyPartialTextDialog(
            messageBody = partialMsg.body,
            onCopyText = { textToCopy ->
                copyMessageBody(textToCopy)
            },
            onCallPhone = { num ->
                com.example.service.MengiCallBridge.launchCall(context, num, contactName)
            },
            onDismiss = { partialCopyTargetMessage = null }
        )
    }

    // Forward Message Multi-Recipient Picker Sheet
    val forwardBody = forwardingMessageBody
    if (forwardBody != null) {
        ForwardMessageModalSheet(
            messageBody = forwardBody,
            contacts = contacts,
            onForwardTo = { recipients ->
                onForwardMessage(recipients, forwardBody, !hasSmsPermission)
                forwardingMessageBody = null
            },
            onDismiss = { forwardingMessageBody = null }
        )
    }

    // Pick Contact / Number Sheet (inserts formatted contact number into SMS composer)
    if (showContactNumberPicker) {
        ContactNumberPickerSheet(
            contacts = contacts,
            onInsertContactCard = { formatted ->
                draftText = if (draftText.isBlank()) formatted else "$draftText\n$formatted"
            },
            onDismiss = { showContactNumberPicker = false }
        )
    }

    // Real-Time Android Keystore AES-256-GCM AAD-v3 Chat Security Inspector Pop Dialog
    if (showKeystoreSecurityDialog) {
        KeystoreChatSecurityDialog(
            chatTitle = "${contactName.ifBlank { phoneNumber }} ($phoneNumber)",
            scopeKey = normPhone,
            encryptedMessageCount = threadMessages.size,
            isSecretBurnArmed = isSecretBurnArmed,
            onToggleSecretBurn = { isSecretBurnArmed = !isSecretBurnArmed },
            onCopyFingerprint = { fp ->
                copyMessageBody(fp)
            },
            onDismiss = { showKeystoreSecurityDialog = false }
        )
    }
}

@Composable
private fun SelectionTopChip(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = if (enabled) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SelectionBottomActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        shape = shape,
        color = if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PremiumChatBubble(
    message: DecryptedSmsMessage,
    isDarkTheme: Boolean = false,
    isFirstInGroup: Boolean = true,
    isLastInGroup: Boolean = true,
    reaction: MessageReactionEntry? = null,
    isPinned: Boolean = false,
    isJumpHighlighted: Boolean = false,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    chatSizeScale: Float = 1.0f,
    latestIncomingReplyTimestamp: Long = 0L,
    highlightQuery: String = "",
    onTapSecret: () -> Unit,
    onTapNormal: (Float) -> Unit,
    onLongPress: (Float) -> Unit,
    onCallPhoneNumber: (String) -> Unit = {},
    onCopyPhoneNumber: (String) -> Unit = {},
    onOpenPhoneNumberOptions: (String) -> Unit = {},
    onOpenLink: (String) -> Unit = {},
    onCopyLink: (String) -> Unit = {},
    onOpenLinkOptions: (DetectedLinkSpan) -> Unit = {},
    onRetryMessage: (DecryptedSmsMessage, Boolean) -> Unit = { _, _ -> }
) {
    val s = LocalAppStrings.current
    val isSw = s.btnCancel == "Ghairi"
    val view = LocalView.current
    val bubbleYFractionRef = remember { floatArrayOf(0.5f) }
    val isOutgoing = message.direction == MessageDirection.OUTGOING
    val timeText = remember(message.timestamp) {
        (chatBubbleTimeFormatter.get() ?: SimpleDateFormat("HH:mm", Locale.getDefault()))
            .format(Date(message.timestamp))
    }
    val detectedLinkSpans = remember(message.body, message.isSecretBurnAfterRead) {
        if (message.isSecretBurnAfterRead) emptyList()
        else SmsLinkDetector.extractLinkSpans(message.body)
    }
    val detectedLinks = remember(detectedLinkSpans) {
        if (detectedLinkSpans.isEmpty()) emptyList()
        else detectedLinkSpans.distinctBy { it.openUrl.lowercase(Locale.ROOT) }
    }
    val detectedPhoneSpans = remember(message.body, message.isSecretBurnAfterRead, detectedLinkSpans) {
        if (message.isSecretBurnAfterRead) emptyList()
        else {
            val linkRanges = detectedLinkSpans.map { it.startIndex until it.endIndex }
            ContactsLoader.extractPhoneNumberSpans(message.body).filter { phone ->
                val pRange = phone.startIndex until phone.endIndex
                linkRanges.none { lr -> pRange.first <= lr.last && lr.first <= pRange.last }
            }
        }
    }
    val detectedPhoneNumbers = remember(detectedPhoneSpans) {
        if (detectedPhoneSpans.isEmpty()) emptyList()
        else detectedPhoneSpans.map { it.rawMatch }.distinct()
    }

    val scaledMaxWidth = (292f * chatSizeScale).coerceIn(240f, 340f).dp
    val scaledHorizontalPad = (14f * chatSizeScale).coerceIn(11f, 18f).dp
    val scaledVerticalPad = (9.5f * chatSizeScale).coerceIn(7f, 13f).dp
    val scaledBodyFontSize = (15f * chatSizeScale).sp
    val scaledBodyLineHeight = (21.2f * chatSizeScale).sp
    val scaledMetaFontSize = (11f * chatSizeScale).coerceIn(10f, 13f).sp

    val bubbleShape = sculptedBubbleShape(
        isOutgoing = isOutgoing,
        isFirstInGroup = isFirstInGroup,
        isLastInGroup = isLastInGroup
    )
    val rowBgHighlight = when {
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.16f else 0.10f)
        isJumpHighlighted -> MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.14f else 0.08f)
        else -> MaterialTheme.colorScheme.background
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val h = view.height
                if (h > 0) {
                    bubbleYFractionRef[0] = ((coords.positionInWindow().y + coords.size.height * 0.5f) / h.toFloat())
                        .coerceIn(0.15f, 0.85f)
                }
            }
            .clip(RoundedCornerShape(16.dp))
            .background(rowBgHighlight)
            .then(
                if (isSelected || isJumpHighlighted) {
                    Modifier.border(
                        width = 0.85.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.34f else 0.24f),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = if (isSelectionMode || isJumpHighlighted) 4.dp else 0.dp, vertical = if (isSelected || isJumpHighlighted) 3.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start
    ) {
        if (isSelectionMode && !isOutgoing) {
            Icon(
                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(22.dp)
            )
        }
        if (message.isSecretBurnAfterRead) {
            Box(modifier = Modifier.widthIn(max = scaledMaxWidth)) {
                Surface(
                    shape = bubbleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .combinedClickable(
                            onClick = onTapSecret,
                            onLongClick = { onLongPress(bubbleYFractionRef[0]) }
                        )
                        .testTag("chat_secret_bubble_${message.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = s.filterSecret,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                        Text(
                            text = s.secretCardMask,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = scaledBodyFontSize,
                                lineHeight = scaledBodyLineHeight
                            ),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = scaledMetaFontSize,
                                letterSpacing = 0.2.sp
                            ),
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
                if (reaction != null) {
                    BubbleReactionBadge(
                        emoji = reaction.emoji,
                        messageId = message.id,
                        onClick = if (isSelectionMode) onTapSecret else { { onLongPress(bubbleYFractionRef[0]) } },
                        modifier = Modifier
                            .align(if (isOutgoing) Alignment.BottomStart else Alignment.BottomEnd)
                            .padding(horizontal = 8.dp)
                    )
                }
            }
        } else if (isOutgoing) {
            // Matte Android Vision Outgoing Bubble: Deep Slate Primary (Light) / Rich Slate Container (Dark)
            val outBubbleBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.primary
            }
            val outBubbleFg = if (isDarkTheme) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimary
            }
            val outBubbleBorder = if (isDarkTheme) {
                BorderStroke(0.65.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
            } else {
                null
            }
            val outMetaFg = outBubbleFg.copy(alpha = 0.68f)
            val outPhoneColor = outBubbleFg
            val outPhoneBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.secondary
            }
            val outHighlightColor = if (isDarkTheme) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
            val outHighlightBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val outLinkColor = if (isDarkTheme) {
                MaterialTheme.colorScheme.primary
            } else {
                Color(0xFFBBE2FF)
            }
            val outAnnotatedText = remember(
                message.body,
                highlightQuery,
                detectedPhoneSpans,
                detectedLinkSpans,
                isSelectionMode,
                outPhoneColor,
                outPhoneBg,
                outLinkColor,
                outHighlightColor,
                outHighlightBg
            ) {
                buildPhoneAndSearchHighlightedText(
                    text = message.body,
                    query = highlightQuery,
                    phoneColor = outPhoneColor,
                    phoneBg = outPhoneBg,
                    highlightColor = outHighlightColor,
                    highlightBg = outHighlightBg,
                    precomputedPhoneSpans = detectedPhoneSpans,
                    precomputedLinkSpans = detectedLinkSpans,
                    linkColor = outLinkColor,
                    enableLinkClick = !isSelectionMode,
                    onTapLink = onOpenLink
                )
            }
            Box(modifier = Modifier.widthIn(max = scaledMaxWidth)) {
                Box(
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .background(outBubbleBg)
                        .then(
                            if (outBubbleBorder != null) {
                                Modifier.border(outBubbleBorder, bubbleShape)
                            } else {
                                Modifier
                            }
                        )
                        .combinedClickable(
                            onClick = { onTapNormal(bubbleYFractionRef[0]) },
                            onLongClick = { onLongPress(bubbleYFractionRef[0]) }
                        )
                        .padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad)
                        .testTag("chat_bubble_${message.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.5.dp)) {
                        Text(
                            text = outAnnotatedText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = scaledBodyFontSize,
                                lineHeight = scaledBodyLineHeight
                            ),
                            color = outBubbleFg
                        )
                        if (detectedLinks.isNotEmpty()) {
                            DetectedLinksBubbleBar(
                                links = detectedLinks,
                                isOutgoingBubble = true,
                                isSw = isSw,
                                onOpenLink = onOpenLink,
                                onCopyLink = onCopyLink,
                                onOpenOptions = onOpenLinkOptions
                            )
                        }
                        if (detectedPhoneNumbers.isNotEmpty()) {
                            DetectedPhoneNumbersBubbleBar(
                                phoneNumbers = detectedPhoneNumbers,
                                isOutgoingBubble = true,
                                isSw = isSw,
                                onCall = onCallPhoneNumber,
                                onCopy = onCopyPhoneNumber,
                                onOpenOptions = onOpenPhoneNumberOptions
                            )
                        }

                        // Clean inline delivery metadata (✓ Sent -> ✓✓ Delivered); compact retry pill only on failure
                        val hasRepliedAfter = latestIncomingReplyTimestamp > message.timestamp
                        val isConfirmedDelivered = message.status == MessageStatus.DELIVERED ||
                            (message.status == MessageStatus.SENT && hasRepliedAfter)
                        val deliveredAccent = if (isDarkTheme) {
                            MatteDeliveredAccentDark
                        } else {
                            MatteDeliveredAccentOnPrimary
                        }
                        val isFailedDelivery = message.status == MessageStatus.FAILED
                        val isSendingDelivery = message.status == MessageStatus.SENDING
                        val (tickIcon, tickTint, deliveryLabel) = when {
                            isConfirmedDelivered -> Triple(
                                Icons.Filled.DoneAll,
                                deliveredAccent,
                                s.deliveryLabelDelivered
                            )
                            isSendingDelivery -> Triple(
                                Icons.Filled.Schedule,
                                com.example.ui.theme.NeonCherryRed,
                                s.deliveryLabelSending
                            )
                            isFailedDelivery -> Triple(
                                Icons.Filled.ErrorOutline,
                                MaterialTheme.colorScheme.onErrorContainer,
                                s.deliveryLabelFailed
                            )
                            else -> Triple(
                                Icons.Filled.Done,
                                outMetaFg,
                                s.deliveryLabelSent
                            )
                        }

                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isPinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = if (isSw) "SMS Imebandikwa" else "Pinned SMS",
                                    tint = outMetaFg,
                                    modifier = Modifier
                                        .size(11.dp)
                                        .rotate(45f)
                                )
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = scaledMetaFontSize,
                                    letterSpacing = 0.2.sp
                                ),
                                color = outMetaFg
                            )
                            if (isFailedDelivery) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .then(
                                            if (!isSelectionMode) {
                                                Modifier.clickable { onRetryMessage(message, true) }
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .testTag("chat_delivery_status_${message.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = deliveryLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = tickTint,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = tickIcon,
                                            contentDescription = deliveryLabel,
                                            tint = tickTint,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            } else if (isSendingDelivery) {
                                Box(modifier = Modifier.testTag("chat_delivery_status_${message.id}")) {
                                    com.example.ui.components.NeonCherrySendingLoader(
                                        size = 12.dp,
                                        strokeWidth = 1.05.dp,
                                        contentDesc = deliveryLabel
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = tickIcon,
                                    contentDescription = deliveryLabel,
                                    tint = tickTint,
                                    modifier = Modifier
                                        .size(if (isConfirmedDelivered) 15.dp else 13.5.dp)
                                        .testTag("chat_delivery_status_${message.id}")
                                )
                            }
                        }
                    }
                }
                if (reaction != null) {
                    BubbleReactionBadge(
                        emoji = reaction.emoji,
                        messageId = message.id,
                        onClick = { onTapNormal(bubbleYFractionRef[0]) },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 8.dp)
                    )
                }
            }
        } else {
            // Matte Incoming Bubble: Crisp lifted grey-white card (Light) / Velvet navy surface (Dark)
            val inBubbleBg = if (isDarkTheme) MaterialTheme.colorScheme.surface else MatteLightGreyWhiteInput
            val inBubbleFg = MaterialTheme.colorScheme.onSurface
            val inMetaFg = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.76f)
            val highlightColor = MaterialTheme.colorScheme.onPrimaryContainer
            val highlightBg = MaterialTheme.colorScheme.primaryContainer
            Box(modifier = Modifier.widthIn(max = scaledMaxWidth)) {
                Box(
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .background(inBubbleBg)
                        .border(
                            BorderStroke(0.65.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)),
                            bubbleShape
                        )
                        .combinedClickable(
                            onClick = { onTapNormal(bubbleYFractionRef[0]) },
                            onLongClick = { onLongPress(bubbleYFractionRef[0]) }
                        )
                        .testTag("chat_bubble_${message.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad),
                        verticalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        if (message.status == MessageStatus.BLOCKED_AD) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = "ADS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                        val inPhoneColor = MaterialTheme.colorScheme.onPrimaryContainer
                        val inPhoneBg = MaterialTheme.colorScheme.primaryContainer
                        val inLinkColor = MaterialTheme.colorScheme.primary
                        val inAnnotatedText = remember(
                            message.body,
                            highlightQuery,
                            detectedPhoneSpans,
                            detectedLinkSpans,
                            isSelectionMode,
                            inPhoneColor,
                            inPhoneBg,
                            inLinkColor,
                            highlightColor,
                            highlightBg
                        ) {
                            buildPhoneAndSearchHighlightedText(
                                text = message.body,
                                query = highlightQuery,
                                phoneColor = inPhoneColor,
                                phoneBg = inPhoneBg,
                                highlightColor = highlightColor,
                                highlightBg = highlightBg,
                                precomputedPhoneSpans = detectedPhoneSpans,
                                precomputedLinkSpans = detectedLinkSpans,
                                linkColor = inLinkColor,
                                enableLinkClick = !isSelectionMode,
                                onTapLink = onOpenLink
                            )
                        }
                        Text(
                            text = inAnnotatedText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = scaledBodyFontSize,
                                lineHeight = scaledBodyLineHeight
                            ),
                            color = inBubbleFg
                        )
                        if (detectedLinks.isNotEmpty()) {
                            DetectedLinksBubbleBar(
                                links = detectedLinks,
                                isOutgoingBubble = false,
                                isSw = isSw,
                                onOpenLink = onOpenLink,
                                onCopyLink = onCopyLink,
                                onOpenOptions = onOpenLinkOptions
                            )
                        }
                        if (detectedPhoneNumbers.isNotEmpty()) {
                            DetectedPhoneNumbersBubbleBar(
                                phoneNumbers = detectedPhoneNumbers,
                                isOutgoingBubble = false,
                                isSw = isSw,
                                onCall = onCallPhoneNumber,
                                onCopy = onCopyPhoneNumber,
                                onOpenOptions = onOpenPhoneNumberOptions
                            )
                        }
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isPinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = if (isSw) "SMS Imebandikwa" else "Pinned SMS",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(11.dp)
                                        .rotate(45f)
                                )
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = scaledMetaFontSize,
                                    letterSpacing = 0.2.sp
                                ),
                                color = inMetaFg
                            )
                        }
                    }
                }
                if (reaction != null) {
                    BubbleReactionBadge(
                        emoji = reaction.emoji,
                        messageId = message.id,
                        onClick = { onTapNormal(bubbleYFractionRef[0]) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 8.dp)
                    )
                }
            }
        }
        if (isSelectionMode && isOutgoing) {
            Icon(
                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(22.dp)
            )
        }
    }
}

@Composable
private fun BubbleReactionBadge(
    emoji: String,
    messageId: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = !LocalIsDarkTheme.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isLight) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.65.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.testTag("bubble_reaction_badge_$messageId")
    ) {
        Text(
            text = emoji,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/**
 * Interactive Phone Number Pill Bar rendered inside BOTH sent (outgoing) and received (incoming)
 * chat bubbles whenever the message contains one or more phone numbers.
 * Gives instant 1-tap Call ("Piga"), Copy ("Copy"), and Options ("Chaguo") for every number.
 */
@Composable
internal fun DetectedPhoneNumbersBubbleBar(
    phoneNumbers: List<String>,
    isOutgoingBubble: Boolean,
    isSw: Boolean,
    onCall: (String) -> Unit,
    onCopy: (String) -> Unit,
    onOpenOptions: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        phoneNumbers.forEach { phone ->
            val containerBg = if (isOutgoingBubble) {
                MaterialTheme.colorScheme.surfaceContainerLowest
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val numberTextColor = if (isOutgoingBubble) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }

            Surface(
                onClick = { onOpenOptions(phone) },
                shape = RoundedCornerShape(12.dp),
                color = containerBg,
                modifier = Modifier.testTag("bubble_phone_pill_$phone")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = numberTextColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = numberTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { onCall(phone) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("bubble_phone_call_$phone")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = if (isSw) "Piga" else "Call",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { onCopy(phone) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("bubble_phone_copy_$phone")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Web Link Pill Bar rendered inside BOTH sent (outgoing) and received (incoming)
 * chat bubbles whenever the message contains one or more URLs.
 * Gives instant 1-tap Open ("Fungua"), Copy ("Copy"), and Options ("Chaguo") for every link.
 */
@Composable
internal fun DetectedLinksBubbleBar(
    links: List<DetectedLinkSpan>,
    isOutgoingBubble: Boolean,
    isSw: Boolean,
    onOpenLink: (String) -> Unit,
    onCopyLink: (String) -> Unit,
    onOpenOptions: (DetectedLinkSpan) -> Unit
) {
    Column(
        modifier = Modifier.padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        links.forEach { link ->
            val containerBg = if (isOutgoingBubble) {
                MaterialTheme.colorScheme.surfaceContainerLowest
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val linkTextColor = if (isOutgoingBubble) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }

            Surface(
                onClick = { onOpenOptions(link) },
                shape = RoundedCornerShape(12.dp),
                color = containerBg,
                modifier = Modifier.testTag("bubble_link_pill_${link.hostLabel}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = linkTextColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = link.hostLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = linkTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { onOpenLink(link.openUrl) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("bubble_link_open_${link.hostLabel}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = if (isSw) "Fungua" else "Open",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(12.5.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { onCopyLink(link.openUrl) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("bubble_link_copy_${link.hostLabel}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun buildPhoneAndSearchHighlightedText(
    text: String,
    query: String,
    phoneColor: Color,
    phoneBg: Color,
    highlightColor: Color,
    highlightBg: Color,
    precomputedPhoneSpans: List<ContactsLoader.DetectedPhoneSpan>? = null,
    precomputedLinkSpans: List<DetectedLinkSpan> = emptyList(),
    linkColor: Color = phoneColor,
    enableLinkClick: Boolean = false,
    onTapLink: ((String) -> Unit)? = null
): androidx.compose.ui.text.AnnotatedString {
    val phoneSpans = precomputedPhoneSpans ?: ContactsLoader.extractPhoneNumberSpans(text)
    if (phoneSpans.isEmpty() && precomputedLinkSpans.isEmpty() && query.isBlank()) {
        return androidx.compose.ui.text.AnnotatedString(text)
    }
    return androidx.compose.ui.text.buildAnnotatedString {
        append(text)
        for (link in precomputedLinkSpans) {
            if (link.startIndex in 0 until text.length && link.endIndex <= text.length && link.startIndex < link.endIndex) {
                val linkStyle = androidx.compose.ui.text.SpanStyle(
                    color = linkColor,
                    fontWeight = FontWeight.Bold,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
                if (enableLinkClick && onTapLink != null) {
                    addLink(
                        clickable = androidx.compose.ui.text.LinkAnnotation.Clickable(
                            tag = "SMS_LINK",
                            styles = androidx.compose.ui.text.TextLinkStyles(style = linkStyle),
                            linkInteractionListener = { onTapLink(link.openUrl) }
                        ),
                        start = link.startIndex,
                        end = link.endIndex
                    )
                } else {
                    addStyle(
                        style = linkStyle,
                        start = link.startIndex,
                        end = link.endIndex
                    )
                }
            }
        }
        for (span in phoneSpans) {
            if (span.startIndex in 0 until text.length && span.endIndex <= text.length && span.startIndex < span.endIndex) {
                addStyle(
                    style = androidx.compose.ui.text.SpanStyle(
                        color = phoneColor,
                        background = phoneBg,
                        fontWeight = FontWeight.Bold,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                    ),
                    start = span.startIndex,
                    end = span.endIndex
                )
            }
        }
        val q = query.trim()
        if (q.isNotEmpty()) {
            var startIdx = text.indexOf(q, ignoreCase = true)
            while (startIdx >= 0) {
                val endIdx = (startIdx + q.length).coerceAtMost(text.length)
                addStyle(
                    style = androidx.compose.ui.text.SpanStyle(
                        color = highlightColor,
                        background = highlightBg,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    start = startIdx,
                    end = endIdx
                )
                startIdx = text.indexOf(q, startIdx + q.length, ignoreCase = true)
            }
        }
    }
}

internal fun mergeConversationThreadMessages(
    liveMessages: List<DecryptedSmsMessage>,
    fullHistoryMessages: List<DecryptedSmsMessage>,
    realIdToStableKey: Map<Long, Long>
): List<DecryptedSmsMessage> {
    if (liveMessages.isEmpty() && fullHistoryMessages.isEmpty()) return emptyList()

    fun stableKeyOf(m: DecryptedSmsMessage): Long = realIdToStableKey[m.id] ?: m.id

    fun choosePreferred(existing: DecryptedSmsMessage, candidate: DecryptedSmsMessage): DecryptedSmsMessage {
        // Always prefer the persisted positive Room ID over its negative optimistic placeholder
        if (existing.id <= 0L && candidate.id > 0L) return candidate
        if (existing.id > 0L && candidate.id <= 0L) return existing
        // Preserve a fresh manual Retry (SENDING with strictly newer timestamp) over an older FAILED snapshot
        if (candidate.status == MessageStatus.SENDING &&
            existing.status == MessageStatus.FAILED &&
            candidate.timestamp > existing.timestamp
        ) {
            return candidate
        }
        if (existing.status == MessageStatus.SENDING &&
            candidate.status == MessageStatus.FAILED &&
            existing.timestamp > candidate.timestamp
        ) {
            return existing
        }
        // Between two copies of the same persisted message, prefer the higher delivery status rank
        val existingRank = com.example.data.LiveSmsEventBus.statusRank(existing.status)
        val candidateRank = com.example.data.LiveSmsEventBus.statusRank(candidate.status)
        if (candidateRank > existingRank) return candidate
        if (existingRank > candidateRank) return existing
        // Prefer read=true or newer timestamp if ranks match
        if (!existing.isRead && candidate.isRead) return candidate
        return if (candidate.timestamp >= existing.timestamp) candidate else existing
    }

    val byStableKey = LinkedHashMap<Long, DecryptedSmsMessage>(
        maxOf(liveMessages.size, fullHistoryMessages.size) + 8
    )
    for (i in 0 until fullHistoryMessages.size) {
        val m = fullHistoryMessages[i]
        val key = stableKeyOf(m)
        val prev = byStableKey[key]
        byStableKey[key] = if (prev == null) m else choosePreferred(prev, m)
    }
    for (i in 0 until liveMessages.size) {
        val m = liveMessages[i]
        val key = stableKeyOf(m)
        val prev = byStableKey[key]
        byStableKey[key] = if (prev == null) m else choosePreferred(prev, m)
    }
    val merged = ArrayList<DecryptedSmsMessage>(byStableKey.size)
    merged.addAll(byStableKey.values)
    merged.sortWith(
        compareBy<DecryptedSmsMessage> { it.timestamp }
            .thenBy { stableKeyOf(it) }
    )
    return merged
}

private fun filterConversationMessagesFast(
    allActiveMessages: List<DecryptedSmsMessage>,
    normPhone: String,
    cleanTargetName: String
): List<DecryptedSmsMessage> {
    if (allActiveMessages.isEmpty()) return emptyList()
    val hasNameMatch = cleanTargetName.isNotEmpty()
    val matched = ArrayList<DecryptedSmsMessage>(64)
    var prevTs = Long.MIN_VALUE
    var needsSort = false
    // Iterate backwards because activeMessages is ordered by timestamp DESC, so reversing gives ascending chronological order without sorting!
    for (i in allActiveMessages.size - 1 downTo 0) {
        val m = allActiveMessages[i]
        if (m.canonicalThreadKey == normPhone ||
            (hasNameMatch && m.contactName.equals(cleanTargetName, ignoreCase = true))
        ) {
            if (m.timestamp < prevTs) {
                needsSort = true
            }
            prevTs = m.timestamp
            matched.add(m)
        }
    }
    if (needsSort && matched.size > 1) {
        matched.sortBy { it.timestamp }
    }
    return matched
}

private fun buildTimelineItems(
    messages: List<DecryptedSmsMessage>,
    todayLabel: String,
    yesterdayLabel: String
): List<ChatTimelineItem> {
    val count = messages.size
    if (count == 0) return emptyList()

    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val todayStartMs = cal.timeInMillis
    val yesterdayStartMs = todayStartMs - 86_400_000L
    val tz = cal.timeZone

    val dateFmt = chatTimelineDateFormatter.get() ?: SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val reusableDate = Date(0L)
    val result = ArrayList<ChatTimelineItem>(count + 8)
    var lastDayKey = Long.MIN_VALUE
    var currentDayStartMs = Long.MIN_VALUE
    var currentDayEndMs = Long.MIN_VALUE
    val groupWindowMs = 180_000L

    for (i in 0 until count) {
        val msg = messages[i]
        val ts = msg.timestamp
        val dayKey: Long = when {
            ts >= todayStartMs && ts < todayStartMs + 86_400_000L -> {
                currentDayStartMs = todayStartMs
                currentDayEndMs = todayStartMs + 86_400_000L
                -1L
            }
            ts >= yesterdayStartMs && ts < todayStartMs -> {
                currentDayStartMs = yesterdayStartMs
                currentDayEndMs = todayStartMs
                -2L
            }
            ts in currentDayStartMs until currentDayEndMs -> lastDayKey
            else -> {
                val offset = tz.getOffset(ts)
                (ts + offset) / 86_400_000L
            }
        }

        val isNewDay = (dayKey != lastDayKey)
        if (isNewDay) {
            lastDayKey = dayKey
            val headerLabel = when (dayKey) {
                -1L -> todayLabel
                -2L -> yesterdayLabel
                else -> {
                    cal.timeInMillis = ts
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    currentDayStartMs = cal.timeInMillis
                    currentDayEndMs = currentDayStartMs + 86_400_000L
                    reusableDate.time = ts
                    dateFmt.format(reusableDate)
                }
            }
            result.add(ChatTimelineItem.DateHeader(headerLabel))
        }

        val prevMsg = if (i > 0) messages[i - 1] else null
        val nextMsg = if (i + 1 < count) messages[i + 1] else null

        val sameGroupAsPrev = !isNewDay &&
            prevMsg != null &&
            prevMsg.direction == msg.direction &&
            !prevMsg.isSecretBurnAfterRead &&
            !msg.isSecretBurnAfterRead &&
            kotlin.math.abs(ts - prevMsg.timestamp) <= groupWindowMs

        val sameGroupAsNext = nextMsg != null &&
            nextMsg.direction == msg.direction &&
            !nextMsg.isSecretBurnAfterRead &&
            !msg.isSecretBurnAfterRead &&
            kotlin.math.abs(nextMsg.timestamp - ts) <= groupWindowMs &&
            nextMsg.timestamp in currentDayStartMs until currentDayEndMs

        result.add(
            ChatTimelineItem.MessageRow(
                message = msg,
                isFirstInGroup = !sameGroupAsPrev,
                isLastInGroup = !sameGroupAsNext
            )
        )
    }
    return result
}

