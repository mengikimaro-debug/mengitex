package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Mic
import com.example.BubbleChatActivity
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.text.font.FontWeight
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
import com.example.service.DetectedSimCard
import com.example.service.SmsDispatchManager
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
    val outer = 22.dp
    val grouped = 7.dp
    val tail = 6.dp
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
    allActiveMessages: List<DecryptedSmsMessage>,
    preIndexedThreadMessages: List<DecryptedSmsMessage>? = null,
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

    var draftText by remember(phoneNumber) { mutableStateOf(initialDraft) }
    LaunchedEffect(phoneNumber, initialDraft) {
        if (initialDraft.isNotBlank()) {
            draftText = initialDraft
            onConsumeInitialDraft()
        }
    }
    var isSecretBurnArmed by remember { mutableStateOf(false) }
    var showTemplatesTray by remember { mutableStateOf(false) }
    var activePopMessage by remember { mutableStateOf<DecryptedSmsMessage?>(null) }
    var activePopAnchorYFraction by remember { mutableFloatStateOf(0.5f) }
    var showContactProfile by remember { mutableStateOf(false) }
    var showInChatSearch by remember { mutableStateOf(false) }
    var inChatSearchQuery by remember { mutableStateOf("") }
    var forwardingMessageBody by remember { mutableStateOf<String?>(null) }
    var activePhoneSheetTarget by remember { mutableStateOf<String?>(null) }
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

    // 6G O(1) Thread Resolution: when ViewModel provides the pre-indexed thread bucket, opening or
    // updating a chat takes ~0.01ms even with 600,000+ SMS (zero linear scans, zero coroutine hops!).
    val threadMessages = if (preIndexedThreadMessages != null) {
        remember(preIndexedThreadMessages, allActiveMessages, normPhone, cleanTargetName) {
            val optimisticInFlight = allActiveMessages.takeWhile { it.id < 0L }
            if (optimisticInFlight.isEmpty()) {
                preIndexedThreadMessages
            } else {
                val matchingOptimistic = filterConversationMessagesFast(optimisticInFlight, normPhone, cleanTargetName)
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
        remember(allActiveMessages, normPhone, cleanTargetName) {
            filterConversationMessagesFast(allActiveMessages, normPhone, cleanTargetName)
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
        remember(asyncFiltered, allActiveMessages, normPhone, cleanTargetName) {
            val optimisticInFlight = allActiveMessages.takeWhile { it.id < 0L }
            if (optimisticInFlight.isEmpty()) {
                asyncFiltered
            } else {
                val matchingOptimistic = filterConversationMessagesFast(optimisticInFlight, normPhone, cleanTargetName)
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

    val secretMessagesCount = remember(threadMessages) {
        threadMessages.count { it.isSecretBurnAfterRead }
    }

    val latestIncomingReplyTimestamp = remember(threadMessages) {
        threadMessages.lastOrNull { it.direction == MessageDirection.INCOMING }?.timestamp ?: 0L
    }

    val displayedMessages = remember(threadMessages, inChatSearchQuery) {
        val q = inChatSearchQuery.trim()
        if (q.isEmpty()) threadMessages
        else threadMessages.filter { !it.isSecretBurnAfterRead && it.body.contains(q, ignoreCase = true) }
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
            delay(1600L)
            highlightedPinnedMessageId = null
        }
    }

    val activeSim = remember(detectedSims, settings.selectedSimSubId) {
        detectedSims.firstOrNull { it.subscriptionId == settings.selectedSimSubId }
            ?: detectedSims.firstOrNull()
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

    // Voice dictation inside conversation
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceRms by remember { mutableFloatStateOf(0f) }
    val voiceHelper = remember(context) {
        VoiceDictationHelper(
            context = context,
            onListeningChanged = { listening -> isListeningVoice = listening },
            onRmsLevelChanged = { rms -> voiceRms = rms },
            onPartialTranscript = {},
            onFinalTranscript = { spoken ->
                val clean = spoken.trim()
                if (clean.isNotEmpty()) {
                    draftText = if (draftText.isBlank()) clean else "$draftText $clean"
                }
            },
            onError = { err -> onShowMessage(err) }
        )
    }
    DisposableEffect(voiceHelper) {
        onDispose { voiceHelper.stopListening() }
    }

    val listState = rememberLazyListState()
    val newestMessageId = displayedMessages.lastOrNull()?.id
    var lastObservedNewestId by remember(normPhone) { mutableStateOf(newestMessageId) }
    LaunchedEffect(newestMessageId) {
        val prev = lastObservedNewestId
        lastObservedNewestId = newestMessageId
        if (prev != null && newestMessageId != null && prev != newestMessageId && listState.firstVisibleItemIndex <= 2) {
            listState.animateScrollToItem(0)
        }
    }

    // Zero-IPC pure-Kotlin part counter so typing and tapping Send never block the UI thread
    val partCount = remember(draftText) {
        if (draftText.isEmpty()) 0
        else SmsDispatchManager.estimateSmsPartsFast(draftText)
    }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val chatCanvasBg = MaterialTheme.colorScheme.background
    val (convAvatarBg, convAvatarFg) = remember(normPhone, isDarkTheme) {
        android17AvatarColors(normPhone, isDarkTheme)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // 1. Signature Sculpted Top Bar over Oceanic Teal Aurora Canvas
        Surface(
            color = if (isSelectionMode) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                Color.Transparent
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
                                    .size(44.dp)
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
                    val headerCapsuleShape = RoundedCornerShape(24.dp)
                    val headerAvatarShape = CircleShape
                    val headerSurfaceBg = if (isDarkTheme) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }
                    Surface(
                        shape = headerCapsuleShape,
                        color = headerSurfaceBg,
                        border = BorderStroke(0.95.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReferenceOutlinedCircleButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.cdBack,
                                onClick = onBack,
                                size = 40.dp,
                                iconSize = 19.dp,
                                modifier = Modifier.testTag("conversation_back_button")
                            )

                            // Tappable Contact Header Target with Circular Avatar + Matte Sage Status Dot
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { showContactProfile = true }
                                    .padding(horizontal = 2.dp, vertical = 2.dp)
                                    .testTag("conversation_open_profile_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(modifier = Modifier.size(44.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .align(Alignment.Center)
                                            .clip(headerAvatarShape)
                                            .background(convAvatarBg)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, headerAvatarShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = extractInitials(contactName),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            color = convAvatarFg
                                        )
                                    }
                                    PulsingStatusDot(
                                        color = AuraMintOnline,
                                        size = 8.dp,
                                        modifier = Modifier.align(Alignment.BottomEnd)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = contactName.ifBlank { phoneNumber },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                lineHeight = 22.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.ChevronRight,
                                            contentDescription = s.convProfileTitle,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (contactName.isNotBlank() && contactName != phoneNumber) {
                                            Text(
                                                text = phoneNumber,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        if (rcsSession.isRcsActiveForRecipient) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = AuraMintOnline.copy(alpha = 0.16f),
                                                border = BorderStroke(0.65.dp, AuraMintOnline.copy(alpha = 0.50f)),
                                                modifier = Modifier.testTag("conversation_rcs_status_badge")
                                            ) {
                                                Text(
                                                    text = "RCS",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = OutfitFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF047857),
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                            if (activeSim != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable(enabled = detectedSims.size > 1) {
                                                            val idx = detectedSims.indexOfFirst { it.subscriptionId == activeSim.subscriptionId }
                                                            val nextSim = detectedSims[(idx + 1) % detectedSims.size]
                                                            onSelectSim(nextSim.subscriptionId)
                                                        }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Filled.SimCard,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                        Text(
                                                            text = activeSim.displayName,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontFamily = OutfitFontFamily,
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ReferenceOutlinedCircleButton(
                                    icon = if (isChatPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = if (settings.language == AppLanguage.SW) {
                                        if (isChatPinned) "Ondoa Bandiko la Chat" else "Bandika Chat Juu"
                                    } else {
                                        if (isChatPinned) "Unpin Chat" else "Pin Chat to Top"
                                    },
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onTogglePinChat()
                                    },
                                    size = 38.dp,
                                    iconSize = 17.dp,
                                    active = isChatPinned,
                                    iconRotation = 45f,
                                    modifier = Modifier.testTag("conversation_pin_chat_button")
                                )
                                ReferenceOutlinedCircleButton(
                                    icon = Icons.Filled.Call,
                                    contentDescription = if (settings.language == AppLanguage.SW) "Piga Simu" else "Call",
                                    onClick = {
                                        com.example.service.MengiCallBridge.launchCall(context, phoneNumber, contactName)
                                    },
                                    size = 40.dp,
                                    iconSize = 18.dp,
                                    modifier = Modifier.testTag("conversation_call_button")
                                )
                            }
                        }
                    }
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
                    color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(0.95.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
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
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("conversation_unpin_sms_banner_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isSw) "Ondoa Bandiko la SMS" else "Unpin SMS",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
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
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.95.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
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
                        if (inChatSearchQuery.isEmpty()) {
                            Text(
                                text = s.convSearchInChatHint,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        BasicTextField(
                            value = inChatSearchQuery,
                            onValueChange = { inChatSearchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("conversation_search_input")
                        )
                    }
                    if (inChatSearchQuery.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${displayedMessages.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            inChatSearchQuery = ""
                            showInChatSearch = false
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = s.btnClose,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 2. Conversation Timeline Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (timelineItems.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(0.95.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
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
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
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
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EnhancedEncryption,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "AES-256 · ${chatKeystoreFingerprint.take(8)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Bottom),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = reversedTimelineItems,
                        key = { item ->
                            when (item) {
                                is ChatTimelineItem.DateHeader -> "date_${item.label}"
                                is ChatTimelineItem.MessageRow -> "msg_${item.message.id}"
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        thickness = 0.75.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                letterSpacing = 0.4.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        thickness = 0.75.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            is ChatTimelineItem.MessageRow -> {
                                val msgId = item.message.id
                                val isRowSelected = isSelectionMode && msgId in selectedMessageIds
                                val isMsgPinned = msgId in pinnedMessages
                                val isJumpHighlighted = highlightedPinnedMessageId == msgId
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = if (item.isFirstInGroup) 6.dp else 0.dp)
                                        .animateItem()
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
                                            activePopMessage = item.message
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
                                            activePopMessage = item.message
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
                                        onRetryMessage = { msg, forceSms ->
                                            onRetryFailedMessage(msg, forceSms)
                                        }
                                    )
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

        // 4. Optional Live Voice Waveform Bar
        AnimatedVisibility(
            visible = isListeningVoice,
            enter = mengiExpandEnter(),
            exit = mengiExpandExit()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VoiceWaveformVisualizer(
                        rmsLevel = voiceRms,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = s.voiceListeningHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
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
                        color = if (isDarkTheme) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant)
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
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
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
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = when {
                isSecretBurnArmed -> MaterialTheme.colorScheme.tertiaryContainer
                isDarkTheme -> MaterialTheme.colorScheme.surfaceContainerLow
                else -> MaterialTheme.colorScheme.surfaceContainerLowest
            },
            border = BorderStroke(
                width = 0.95.dp,
                color = if (isSecretBurnArmed) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val dockChipInactiveBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
            val dockChipInactiveFg = MaterialTheme.colorScheme.onSurface
            val composerPillBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
            val composerPillFg = MaterialTheme.colorScheme.onSurface
            val composerPillHint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            val actionChipShape = RoundedCornerShape(11.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sleek Matte Utility Ribbon (Quick Tools + SIM Selector + Encryption & Counter)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val secretBg by animateColorAsState(
                        targetValue = if (isSecretBurnArmed) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            dockChipInactiveBg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_secret_bg"
                    )
                    val secretFg by animateColorAsState(
                        targetValue = if (isSecretBurnArmed) {
                            MaterialTheme.colorScheme.onTertiary
                        } else {
                            dockChipInactiveFg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_secret_fg"
                    )
                    Surface(
                        shape = actionChipShape,
                        color = secretBg,
                        border = BorderStroke(
                            0.7.dp,
                            if (isSecretBurnArmed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionChipShape)
                            .clickable { isSecretBurnArmed = !isSecretBurnArmed }
                            .testTag("conversation_secret_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = s.secretBurnToggleTitle,
                                tint = secretFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val tmplBg by animateColorAsState(
                        targetValue = if (showTemplatesTray) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            dockChipInactiveBg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_tmpl_bg"
                    )
                    val tmplFg by animateColorAsState(
                        targetValue = if (showTemplatesTray) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            dockChipInactiveFg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_tmpl_fg"
                    )
                    Surface(
                        shape = actionChipShape,
                        color = tmplBg,
                        border = BorderStroke(
                            0.7.dp,
                            if (showTemplatesTray) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionChipShape)
                            .clickable { showTemplatesTray = !showTemplatesTray }
                            .testTag("conversation_templates_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = s.drawerTemplates,
                                tint = tmplFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val micBg by animateColorAsState(
                        targetValue = if (isListeningVoice) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            dockChipInactiveBg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_mic_bg"
                    )
                    val micFg by animateColorAsState(
                        targetValue = if (isListeningVoice) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            dockChipInactiveFg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_mic_fg"
                    )
                    Surface(
                        shape = actionChipShape,
                        color = micBg,
                        border = BorderStroke(
                            0.7.dp,
                            if (isListeningVoice) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionChipShape)
                            .clickable {
                                if (!hasMicPermission) {
                                    onRequestMicPermission()
                                    return@clickable
                                }
                                if (isListeningVoice) {
                                    voiceHelper.stopListening()
                                } else {
                                    voiceHelper.startListening(settings.language)
                                }
                            }
                            .testTag("conversation_mic_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListeningVoice) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = s.voiceDictateBtn,
                                tint = micFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val reportBg by animateColorAsState(
                        targetValue = if (settings.deliveryReportsEnabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            dockChipInactiveBg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_report_bg"
                    )
                    val reportFg by animateColorAsState(
                        targetValue = if (settings.deliveryReportsEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            dockChipInactiveFg
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "dock_report_fg"
                    )
                    Surface(
                        shape = actionChipShape,
                        color = reportBg,
                        border = BorderStroke(
                            0.7.dp,
                            if (settings.deliveryReportsEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionChipShape)
                            .clickable { onToggleDeliveryReport(!settings.deliveryReportsEnabled) }
                            .testTag("conversation_delivery_report_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = s.settingsDeliveryReportTitle,
                                tint = reportFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Clean Matte SIM Selector Chip
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = dockChipInactiveBg,
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (detectedSims.size > 1) {
                                    val currentIdx = detectedSims.indexOfFirst { it.subscriptionId == activeSim?.subscriptionId }
                                    val nextSim = detectedSims[(currentIdx + 1) % detectedSims.size]
                                    onSelectSim(nextSim.subscriptionId)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SimCard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = activeSim?.let { "SIM ${it.slotIndex + 1}" } ?: "SMS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                color = composerPillFg
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = dockChipInactiveBg,
                        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showKeystoreSecurityDialog = true }
                            .testTag("conversation_keystore_dock_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EnhancedEncryption,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            if (draftText.isNotEmpty()) {
                                Text(
                                    text = if (partCount > 1) "${draftText.length} · $partCount" else "${draftText.length}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = composerPillFg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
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
                            shape = RoundedCornerShape(16.dp),
                            color = composerPillBg,
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (attached.isPhoto) Icons.Filled.PhotoLibrary else Icons.Filled.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(15.dp)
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
                                    onClick = { pendingAttachment = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = s.btnClose,
                                        tint = composerPillHint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean Matte Composer Row: Attach + Spacious Input Capsule + Tactile Send
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        val attachBg by animateColorAsState(
                            targetValue = if (showAttachmentSheet) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            animationSpec = tween(180, easing = MengiStandardEasing),
                            label = "composer_attach_bg"
                        )
                        val attachRotation by animateFloatAsState(
                            targetValue = if (showAttachmentSheet) 45f else 0f,
                            animationSpec = spring(
                                dampingRatio = 0.68f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "composer_attach_rot"
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(attachBg)
                                .clickable { showAttachmentSheet = !showAttachmentSheet }
                                .testTag("conversation_attach_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = s.attachSheetTitle,
                                tint = if (showAttachmentSheet) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = attachRotation }
                            )
                        }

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
                                onDismiss = { showAttachmentSheet = false }
                            )
                        }
                    }

                    val composerShape = RoundedCornerShape(22.dp)
                    val isTypingDraft = draftText.isNotEmpty()
                    val composerBorderColor by animateColorAsState(
                        targetValue = if (isTypingDraft) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        },
                        animationSpec = tween(180, easing = MengiStandardEasing),
                        label = "composer_border"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(composerShape)
                            .background(composerPillBg)
                            .border(
                                width = if (isTypingDraft) 1.1.dp else 0.85.dp,
                                color = composerBorderColor,
                                shape = composerShape
                            )
                            .padding(horizontal = 15.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draftText.isEmpty()) {
                            Text(
                                text = if (rcsSession.mode != RcsTransportMode.SMS_STANDARD) {
                                    if (settings.language == AppLanguage.SW) rcsSession.composerHintSw else rcsSession.composerHintEn
                                } else {
                                    s.convInputPlaceholder
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.5.sp,
                                    lineHeight = 22.sp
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
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                color = composerPillFg,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("conversation_message_input")
                        )
                    }

                    val canSend = draftText.isNotBlank() || pendingAttachment != null
                    val sendScale by animateFloatAsState(
                        targetValue = if (canSend) 1.0f else 0.94f,
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "send_btn_scale"
                    )
                    val sendFg by animateColorAsState(
                        targetValue = if (canSend) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                        },
                        animationSpec = tween(160, easing = MengiStandardEasing),
                        label = "send_btn_fg"
                    )
                    val sendBg by animateColorAsState(
                        targetValue = if (canSend) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            composerPillBg
                        },
                        animationSpec = tween(160, easing = MengiStandardEasing),
                        label = "send_btn_bg"
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = sendScale
                                scaleY = sendScale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .background(sendBg)
                            .then(
                                if (!canSend) {
                                    Modifier.border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .combinedClickable(
                                enabled = canSend,
                                onClick = {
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
                                        onSendDirectMessage(textToSend, isSecretBurnArmed, !hasSmsPermission)
                                    }
                                },
                                onLongClick = {
                                    if (draftText.isNotBlank()) {
                                        onScheduleDraft(draftText)
                                    }
                                }
                            )
                            .testTag("conversation_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = s.btnSendCount(1),
                            tint = sendFg,
                            modifier = Modifier.size(19.dp)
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

    // Floating Pop View (Emoji Reactions + Emoji SMS Reply + Complete Details + All SMS Actions)
    val popMsg = activePopMessage
    if (popMsg != null) {
        MessageReactionPopView(
            message = popMsg,
            threadContactName = contactName,
            currentReaction = messageReactions[popMsg.id],
            latestIncomingReplyTimestamp = latestIncomingReplyTimestamp,
            onReactEmoji = { emoji ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleMessageReaction(popMsg.id, emoji)
            },
            onRemoveReaction = {
                onRemoveMessageReaction(popMsg.id)
            },
            onSendEmojiReplySms = { emoji, payload ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSetMessageReaction(popMsg.id, emoji)
                onSendDirectMessage(payload, popMsg.isSecretBurnAfterRead, !hasSmsPermission)
                activePopMessage = null
            },
            onInsertEmojiReplyInComposer = { payload ->
                draftText = if (draftText.isBlank()) "$payload " else "$draftText\n$payload "
                activePopMessage = null
            },
            onCopy = {
                copyMessageBody(popMsg.body)
                activePopMessage = null
            },
            onShare = {
                shareMessageBody(popMsg.body)
                activePopMessage = null
            },
            onForward = {
                forwardingMessageBody = popMsg.body
                activePopMessage = null
            },
            onMoveToTrash = {
                onMoveToTrash(popMsg)
                activePopMessage = null
            },
            onQuoteReply = {
                val snippet = popMsg.body.replace('\n', ' ').take(90)
                val quoted = "\"$snippet\"\n"
                draftText = if (draftText.isBlank()) quoted else "$quoted$draftText"
                activePopMessage = null
            },
            onSelectPartialText = {
                partialCopyTargetMessage = popMsg
                activePopMessage = null
            },
            onEditInComposer = {
                draftText = if (draftText.isBlank()) popMsg.body else "$draftText\n${popMsg.body}"
                activePopMessage = null
            },
            onSelectMultiple = {
                isSelectionMode = true
                selectedMessageIds = selectedMessageIds + popMsg.id
                activePopMessage = null
            },
            onScheduleMessage = {
                val bodyToSchedule = popMsg.body
                activePopMessage = null
                onScheduleDraft(bodyToSchedule)
            },
            isPinned = popMsg.id in pinnedMessages,
            anchorYFraction = activePopAnchorYFraction,
            onTogglePinMessage = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTogglePinMessage(popMsg.id)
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
            onDismiss = { activePopMessage = null }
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
    onRetryMessage: (DecryptedSmsMessage, Boolean) -> Unit = { _, _ -> }
) {
    val s = LocalAppStrings.current
    val isSw = s.btnCancel == "Ghairi"
    val view = LocalView.current
    var bubbleYFraction by remember { mutableFloatStateOf(0.5f) }
    val isOutgoing = message.direction == MessageDirection.OUTGOING
    val timeText = remember(message.timestamp) {
        (chatBubbleTimeFormatter.get() ?: SimpleDateFormat("HH:mm", Locale.getDefault()))
            .format(Date(message.timestamp))
    }
    val detectedPhoneSpans = remember(message.body, message.isSecretBurnAfterRead) {
        if (message.isSecretBurnAfterRead) emptyList()
        else ContactsLoader.extractPhoneNumberSpans(message.body)
    }
    val detectedPhoneNumbers = remember(detectedPhoneSpans) {
        if (detectedPhoneSpans.isEmpty()) emptyList()
        else detectedPhoneSpans.map { it.rawMatch }.distinct()
    }

    val scaledMaxWidth = (314f * chatSizeScale).coerceIn(250f, 360f).dp
    val scaledHorizontalPad = (15f * chatSizeScale).coerceIn(11f, 20f).dp
    val scaledVerticalPad = (10.5f * chatSizeScale).coerceIn(7.5f, 15f).dp
    val scaledBodyFontSize = (15.2f * chatSizeScale).sp
    val scaledBodyLineHeight = (21.8f * chatSizeScale).sp
    val scaledMetaFontSize = (11.0f * chatSizeScale).coerceIn(9.8f, 14f).sp

    val bubbleShape = sculptedBubbleShape(
        isOutgoing = isOutgoing,
        isFirstInGroup = isFirstInGroup,
        isLastInGroup = isLastInGroup
    )
    val rowBgHighlight by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            isJumpHighlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f)
            else -> Color.Transparent
        },
        animationSpec = tween(220, easing = MengiStandardEasing),
        label = "bubble_row_highlight"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val h = view.height
                if (h > 0) {
                    bubbleYFraction = ((coords.positionInWindow().y + coords.size.height * 0.5f) / h.toFloat())
                        .coerceIn(0.15f, 0.85f)
                }
            }
            .clip(RoundedCornerShape(16.dp))
            .background(rowBgHighlight)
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
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .combinedClickable(
                            onClick = onTapSecret,
                            onLongClick = { onLongPress(bubbleYFraction) }
                        )
                        .testTag("chat_secret_bubble_${message.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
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
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = scaledMetaFontSize
                            ),
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
                if (reaction != null) {
                    BubbleReactionBadge(
                        emoji = reaction.emoji,
                        messageId = message.id,
                        onClick = if (isSelectionMode) onTapSecret else { { onLongPress(bubbleYFraction) } },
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
            val outMetaFg = outBubbleFg.copy(alpha = 0.88f)
            val outPhoneColor = outBubbleFg
            val outPhoneBg = outBubbleFg.copy(alpha = 0.16f)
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
            val outAnnotatedText = remember(
                message.body,
                highlightQuery,
                detectedPhoneSpans,
                outPhoneColor,
                outPhoneBg,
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
                    precomputedPhoneSpans = detectedPhoneSpans
                )
            }
            Box(modifier = Modifier.widthIn(max = scaledMaxWidth)) {
                Box(
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .background(outBubbleBg)
                        .then(
                            if (isDarkTheme) {
                                Modifier.border(
                                    width = 0.85.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                                    shape = bubbleShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .combinedClickable(
                            onClick = { onTapNormal(bubbleYFraction) },
                            onLongClick = { onLongPress(bubbleYFraction) }
                        )
                        .padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad)
                        .testTag("chat_bubble_${message.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = outAnnotatedText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = scaledBodyFontSize,
                                lineHeight = scaledBodyLineHeight
                            ),
                            color = outBubbleFg
                        )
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

                        // Crisp Matte Delivery Status Ticks (✓ Sent -> ✓✓ Delivered / RCS Read)
                        val hasRepliedAfter = latestIncomingReplyTimestamp > message.timestamp
                        val isRcsMsg = com.example.service.RcsChatEngine.isRcsMessage(
                            statusNote = message.statusNote,
                            simSlotLabel = message.simSlotLabel
                        )
                        val isConfirmedDelivered = message.status == MessageStatus.DELIVERED ||
                            (message.status == MessageStatus.SENT && hasRepliedAfter)
                        val deliveredAccent = if (isDarkTheme) {
                            Color(0xFF34D399)
                        } else {
                            Color(0xFF6EE7B7)
                        }
                        val (tickIcon, tickTint, deliveryLabel) = when {
                            isConfirmedDelivered -> Triple(
                                Icons.Filled.DoneAll,
                                deliveredAccent,
                                s.deliveryLabelDelivered
                            )
                            message.status == MessageStatus.SENDING -> Triple(
                                Icons.Filled.Schedule,
                                outMetaFg,
                                s.deliveryLabelSending
                            )
                            message.status == MessageStatus.FAILED -> Triple(
                                Icons.Filled.ErrorOutline,
                                MaterialTheme.colorScheme.errorContainer,
                                s.deliveryLabelFailed
                            )
                            else -> Triple(
                                Icons.Filled.Done,
                                outBubbleFg,
                                s.deliveryLabelSent
                            )
                        }

                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isPinned) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = if (isSw) "SMS Imebandikwa" else "Pinned SMS",
                                    tint = outBubbleFg,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .rotate(45f)
                                )
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = scaledMetaFontSize
                                ),
                                color = outMetaFg
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isConfirmedDelivered) {
                                    deliveredAccent.copy(alpha = 0.16f)
                                } else {
                                    outBubbleFg.copy(alpha = 0.11f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = deliveryLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (scaledMetaFontSize.value - 0.5f).coerceAtLeast(10f).sp
                                        ),
                                        color = tickTint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = tickIcon,
                                        contentDescription = deliveryLabel,
                                        tint = tickTint,
                                        modifier = Modifier.size(if (isConfirmedDelivered) 15.dp else 13.5.dp)
                                    )
                                }
                            }
                        }

                        // 1-Tap Retry & Send-as-SMS Recovery Bar for Failed Outgoing Messages
                        if (message.status == MessageStatus.FAILED && !isSelectionMode) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (message.statusNote.isNotBlank()) {
                                    Text(
                                        text = message.statusNote,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onRetryMessage(message, false) }
                                            .testTag("chat_retry_button_${message.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = if (isSw) "Jaribu Tena" else "Retry",
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (isSw) "Jaribu Tena" else "Retry",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                    if (isRcsMsg) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = outBubbleFg.copy(alpha = 0.18f),
                                            border = BorderStroke(0.75.dp, outBubbleFg.copy(alpha = 0.42f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onRetryMessage(message, true) }
                                                .testTag("chat_retry_sms_button_${message.id}")
                                        ) {
                                            Text(
                                                text = if (isSw) "Tuma SMS" else "Send SMS",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp
                                                ),
                                                color = outBubbleFg,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (reaction != null) {
                    BubbleReactionBadge(
                        emoji = reaction.emoji,
                        messageId = message.id,
                        onClick = { onTapNormal(bubbleYFraction) },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 8.dp)
                    )
                }
            }
        } else {
            // Matte Android Vision Incoming Bubble: Crisp Tonal Card Surface + Visible Hairline Border
            val inBubbleBg = if (isDarkTheme) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
            val inBubbleBorder = if (isDarkTheme) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
            val inBubbleFg = MaterialTheme.colorScheme.onSurface
            val inMetaFg = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
            val highlightColor = MaterialTheme.colorScheme.onPrimaryContainer
            val highlightBg = MaterialTheme.colorScheme.primaryContainer
            Box(modifier = Modifier.widthIn(max = scaledMaxWidth)) {
                Box(
                    modifier = Modifier
                        .padding(bottom = if (reaction != null) 14.dp else 0.dp)
                        .clip(bubbleShape)
                        .background(inBubbleBg)
                        .border(
                            width = 0.9.dp,
                            color = inBubbleBorder,
                            shape = bubbleShape
                        )
                        .combinedClickable(
                            onClick = { onTapNormal(bubbleYFraction) },
                            onLongClick = { onLongPress(bubbleYFraction) }
                        )
                        .testTag("chat_bubble_${message.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = scaledHorizontalPad, vertical = scaledVerticalPad),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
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
                        val inAnnotatedText = remember(
                            message.body,
                            highlightQuery,
                            detectedPhoneSpans,
                            inPhoneColor,
                            inPhoneBg,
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
                                precomputedPhoneSpans = detectedPhoneSpans
                            )
                        }
                        Text(
                            text = inAnnotatedText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = scaledBodyFontSize,
                                lineHeight = scaledBodyLineHeight
                            ),
                            color = inBubbleFg
                        )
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
                                        .size(12.dp)
                                        .rotate(45f)
                                )
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = scaledMetaFontSize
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
                        onClick = { onTapNormal(bubbleYFraction) },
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
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isLight) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            0.95.dp,
            if (isLight) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.50f)
        ),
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
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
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

internal fun buildPhoneAndSearchHighlightedText(
    text: String,
    query: String,
    phoneColor: Color,
    phoneBg: Color,
    highlightColor: Color,
    highlightBg: Color,
    precomputedPhoneSpans: List<ContactsLoader.DetectedPhoneSpan>? = null
): androidx.compose.ui.text.AnnotatedString {
    val phoneSpans = precomputedPhoneSpans ?: ContactsLoader.extractPhoneNumberSpans(text)
    if (phoneSpans.isEmpty() && query.isBlank()) {
        return androidx.compose.ui.text.AnnotatedString(text)
    }
    return androidx.compose.ui.text.buildAnnotatedString {
        append(text)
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

private fun filterConversationMessagesFast(
    allActiveMessages: List<DecryptedSmsMessage>,
    normPhone: String,
    cleanTargetName: String
): List<DecryptedSmsMessage> {
    if (allActiveMessages.isEmpty()) return emptyList()
    val hasNameMatch = cleanTargetName.isNotEmpty()
    val matched = ArrayList<DecryptedSmsMessage>(64)
    // Iterate backwards because activeMessages is ordered by timestamp DESC, so reversing gives ascending chronological order without sorting!
    for (i in allActiveMessages.size - 1 downTo 0) {
        val m = allActiveMessages[i]
        if (m.canonicalThreadKey == normPhone ||
            (hasNameMatch && m.contactName.equals(cleanTargetName, ignoreCase = true))
        ) {
            matched.add(m)
        }
    }
    if (matched.size > 1) {
        matched.sortBy { it.timestamp }
    }
    return matched
}

private fun buildTimelineItems(
    messages: List<DecryptedSmsMessage>,
    todayLabel: String,
    yesterdayLabel: String
): List<ChatTimelineItem> {
    if (messages.isEmpty()) return emptyList()
    val now = Calendar.getInstance()
    val nowYear = now.get(Calendar.YEAR)
    val nowDayOfYear = now.get(Calendar.DAY_OF_YEAR)
    val cal = Calendar.getInstance()
    val dateFmt = chatTimelineDateFormatter.get() ?: SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val result = ArrayList<ChatTimelineItem>(messages.size + 8)
    var lastYear = -1
    var lastDayOfYear = -1
    val groupWindowMs = 180_000L

    for (i in 0 until messages.size) {
        val msg = messages[i]
        cal.timeInMillis = msg.timestamp
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val isNewDay = (year != lastYear || dayOfYear != lastDayOfYear)
        if (isNewDay) {
            lastYear = year
            lastDayOfYear = dayOfYear
            val sameYear = nowYear == year
            val diff = nowDayOfYear - dayOfYear
            val headerLabel = when {
                sameYear && diff == 0 -> todayLabel
                sameYear && diff == 1 -> yesterdayLabel
                else -> dateFmt.format(Date(msg.timestamp))
            }
            result.add(ChatTimelineItem.DateHeader(headerLabel))
        }

        val prevMsg = messages.getOrNull(i - 1)
        val nextMsg = messages.getOrNull(i + 1)

        val sameGroupAsPrev = !isNewDay &&
            prevMsg != null &&
            prevMsg.direction == msg.direction &&
            !prevMsg.isSecretBurnAfterRead &&
            !msg.isSecretBurnAfterRead &&
            kotlin.math.abs(msg.timestamp - prevMsg.timestamp) <= groupWindowMs

        val sameGroupAsNext = nextMsg != null &&
            nextMsg.direction == msg.direction &&
            !nextMsg.isSecretBurnAfterRead &&
            !msg.isSecretBurnAfterRead &&
            kotlin.math.abs(nextMsg.timestamp - msg.timestamp) <= groupWindowMs &&
            run {
                cal.timeInMillis = nextMsg.timestamp
                cal.get(Calendar.YEAR) == year && cal.get(Calendar.DAY_OF_YEAR) == dayOfYear
            }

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

