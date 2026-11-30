package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DecryptedSmsMessage
import com.example.data.MessageDirection
import com.example.data.MessageReactionEntry
import com.example.service.ContactsLoader
import com.example.service.MengiTexNotificationManager
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val QUICK_REACTION_EMOJIS = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
private val EXTRA_REACTION_EMOJIS = listOf(
    "🔥", "👏", "🎉", "💯", "😍", "😭",
    "🤔", "😎", "🫶", "✨", "👌", "💪",
    "🤝", "🙌", "✅", "❌", "💔", "😡"
)

/**
 * Matte Android Vision Floating Context Pop View opened when touching or holding an SMS.
 * Combines a crisp emoji reaction bar, quoted preview card with sender & time,
 * 4-tile quick action bar, grouped secondary actions, and high-contrast typography.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageReactionPopView(
    message: DecryptedSmsMessage,
    threadContactName: String,
    currentReaction: MessageReactionEntry?,
    latestIncomingReplyTimestamp: Long,
    onReactEmoji: (String) -> Unit,
    onRemoveReaction: () -> Unit,
    onSendEmojiReplySms: (emoji: String, payload: String) -> Unit,
    onInsertEmojiReplyInComposer: (String) -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onForward: () -> Unit,
    onMoveToTrash: () -> Unit,
    onQuoteReply: () -> Unit,
    onSelectPartialText: () -> Unit,
    onEditInComposer: () -> Unit,
    onSelectMultiple: () -> Unit,
    onScheduleMessage: () -> Unit,
    isPinned: Boolean = false,
    anchorYFraction: Float = 0.5f,
    onTogglePinMessage: () -> Unit = {},
    onCopySpecificText: (String) -> Unit,
    onCallPhoneNumber: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isSw = s.btnCancel == "Ghairi"
    val isSecret = message.isSecretBurnAfterRead
    val isOutgoing = message.direction == MessageDirection.OUTGOING

    val scaleAnim = remember { Animatable(0.93f) }
    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(message.id) {
        scaleAnim.snapTo(0.93f)
        alphaAnim.snapTo(0f)
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium)
        )
    }
    LaunchedEffect(message.id) {
        alphaAnim.animateTo(1f, animationSpec = tween(120))
    }

    var showMoreEmojis by remember { mutableStateOf(false) }

    val detectedPhones = remember(message.body, isSecret) {
        if (isSecret) emptyList() else ContactsLoader.extractPhoneNumbersFromText(message.body)
    }
    val detectedOtp = remember(message.body, isSecret) {
        if (isSecret) null else MengiTexNotificationManager.extractOtpCode(message.body)
    }
    val formattedTime = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val popShellBg = MaterialTheme.colorScheme.background
    val popCardBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val popHeaderBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val popControlBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val popBorderColor = if (isLightSurface) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }
    val popCardBorder = BorderStroke(0.95.dp, popBorderColor)

    val verticalBias = remember(anchorYFraction) {
        ((anchorYFraction - 0.5f) * 2f).coerceIn(-0.68f, 0.68f)
    }
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isLightSurface) 0.24f else 0.50f))
                .systemBarsPadding()
                .clickable(
                    interactionSource = backdropInteraction,
                    indication = null,
                    onClick = onDismiss
                )
                .padding(
                    start = if (isOutgoing) 26.dp else 14.dp,
                    end = if (isOutgoing) 14.dp else 26.dp,
                    top = 16.dp,
                    bottom = 16.dp
                ),
            contentAlignment = BiasAlignment(
                horizontalBias = if (isOutgoing) 1f else -1f,
                verticalBias = verticalBias
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 328.dp)
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {}
                    )
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        alpha = alphaAnim.value
                        transformOrigin = TransformOrigin(
                            pivotFractionX = if (isOutgoing) 1f else 0f,
                            pivotFractionY = anchorYFraction.coerceIn(0.15f, 0.85f)
                        )
                    },
                horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Crisp Floating Emoji Reaction Pill
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = popCardBg,
                    border = popCardBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("message_reaction_emoji_bar")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QUICK_REACTION_EMOJIS.forEach { emoji ->
                                val isChosen = currentReaction?.emoji == emoji
                                EmojiReactionChip(
                                    emoji = emoji,
                                    selected = isChosen,
                                    onClick = {
                                        onReactEmoji(emoji)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("reaction_emoji_$emoji")
                                )
                            }
                            if (currentReaction != null) {
                                Surface(
                                    onClick = {
                                        onRemoveReaction()
                                        onDismiss()
                                    },
                                    shape = CircleShape,
                                    color = popControlBg,
                                    border = BorderStroke(0.75.dp, popBorderColor),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("reaction_clear_pill")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = if (isSw) "Ondoa" else "Remove",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = { showMoreEmojis = !showMoreEmojis },
                                shape = CircleShape,
                                color = if (showMoreEmojis) MaterialTheme.colorScheme.primaryContainer else popControlBg,
                                border = BorderStroke(0.75.dp, popBorderColor),
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("reaction_more_emojis_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (showMoreEmojis) Icons.Filled.ExpandLess else Icons.Filled.Add,
                                        contentDescription = if (isSw) "Emoji Zaidi" else "More Emojis",
                                        tint = if (showMoreEmojis) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showMoreEmojis,
                            enter = expandVertically(tween(140)) + fadeIn(tween(140)),
                            exit = shrinkVertically(tween(110))
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EXTRA_REACTION_EMOJIS.forEach { emoji ->
                                    val isChosen = currentReaction?.emoji == emoji
                                    EmojiReactionChip(
                                        emoji = emoji,
                                        selected = isChosen,
                                        onClick = {
                                            onReactEmoji(emoji)
                                            onDismiss()
                                        },
                                        modifier = Modifier.testTag("reaction_emoji_$emoji")
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Crisp Matte Android Vision Options Pop View
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = popShellBg,
                    border = popCardBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .testTag("message_hold_pop_view")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        // Quoted Message Preview Card (Sender + Time + High-Contrast Text)
                        val senderTitle = if (isOutgoing) {
                            if (isSw) "Ujumbe Wako" else "You"
                        } else {
                            threadContactName.ifBlank { message.phoneNumber }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = popHeaderBg,
                            border = BorderStroke(0.85.dp, popBorderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSecret) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isSecret) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = senderTitle,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp
                                                ),
                                                color = if (isSecret) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                        )
                                    }
                                    Text(
                                        text = if (isSecret) s.secretCardMask else message.body.replace('\n', ' ').trim(),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Smart Instant Chips (OTP Code & Detected Phone Numbers)
                        if (detectedOtp != null) {
                            Surface(
                                onClick = { onCopySpecificText(detectedOtp) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pop_copy_otp_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Key,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSw) "Nakili Kodi: $detectedOtp" else "Copy OTP: $detectedOtp",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        detectedPhones.take(2).forEach { num ->
                            Surface(
                                onClick = { onCallPhoneNumber(num) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(0.85.dp, popBorderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pop_call_number_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSw) "Piga $num" else "Call $num",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        // Primary 4-Tile Quick Actions Bar (Reply • Copy • Forward • Share)
                        if (!isSecret) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                PopQuickActionTile(
                                    icon = Icons.AutoMirrored.Filled.Reply,
                                    label = if (isSw) "Jibu" else "Reply",
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    cardBg = popCardBg,
                                    borderColor = popBorderColor,
                                    testTag = "hold_action_quote_reply",
                                    onClick = onQuoteReply,
                                    modifier = Modifier.weight(1f)
                                )
                                PopQuickActionTile(
                                    icon = Icons.Filled.ContentCopy,
                                    label = if (isSw) "Nakili" else "Copy",
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    cardBg = popCardBg,
                                    borderColor = popBorderColor,
                                    testTag = "hold_action_copy",
                                    onClick = onCopy,
                                    modifier = Modifier.weight(1f)
                                )
                                PopQuickActionTile(
                                    icon = Icons.AutoMirrored.Filled.Forward,
                                    label = if (isSw) "Tuma" else "Forward",
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    cardBg = popCardBg,
                                    borderColor = popBorderColor,
                                    testTag = "hold_action_forward",
                                    onClick = onForward,
                                    modifier = Modifier.weight(1f)
                                )
                                PopQuickActionTile(
                                    icon = Icons.Filled.Share,
                                    label = if (isSw) "Shiriki" else "Share",
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                    cardBg = popCardBg,
                                    borderColor = popBorderColor,
                                    testTag = "hold_action_share",
                                    onClick = onShare,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Grouped Secondary Actions Card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = popCardBg,
                            border = popCardBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (!isSecret) {
                                    PopMenuRow(
                                        icon = Icons.Filled.SelectAll,
                                        title = if (isSw) "Chagua sehemu ya maneno" else "Select text",
                                        tint = MaterialTheme.colorScheme.primary,
                                        testTag = "hold_action_select_partial_text",
                                        onClick = onSelectPartialText
                                    )
                                    PopSectionDivider()
                                }

                                PopMenuRow(
                                    icon = Icons.Filled.PushPin,
                                    title = if (isPinned) {
                                        if (isSw) "Ondoa bandiko" else "Unpin"
                                    } else {
                                        if (isSw) "Bandika juu" else "Pin"
                                    },
                                    tint = if (isPinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    iconRotation = 45f,
                                    testTag = "hold_action_pin_sms",
                                    onClick = onTogglePinMessage
                                )

                                if (!isSecret) {
                                    PopSectionDivider()
                                    PopMenuRow(
                                        icon = Icons.Filled.Edit,
                                        title = if (isSw) "Hariri kwenye ujumbe" else "Edit in composer",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        testTag = "hold_action_edit_composer",
                                        onClick = onEditInComposer
                                    )
                                    PopSectionDivider()
                                    PopMenuRow(
                                        icon = Icons.Filled.ScheduleSend,
                                        title = if (isSw) "Panga muda wa kutuma" else "Schedule",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        testTag = "hold_action_schedule",
                                        onClick = onScheduleMessage
                                    )
                                }

                                PopSectionDivider()
                                PopMenuRow(
                                    icon = Icons.Filled.CheckCircleOutline,
                                    title = if (isSw) "Chagua jumbe nyingi" else "Select multiple",
                                    tint = MaterialTheme.colorScheme.primary,
                                    testTag = "hold_action_select_multiple",
                                    onClick = onSelectMultiple
                                )
                            }
                        }

                        // Separated Destructive Delete Pill
                        Surface(
                            onClick = onMoveToTrash,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = if (isLightSurface) 0.65f else 0.45f),
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hold_action_trash")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                                Box(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.btnDelete,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PopSectionDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp, end = 14.dp),
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    )
}

@Composable
private fun PopQuickActionTile(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    cardBg: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(0.9.dp, borderColor),
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmojiReactionChip(
    emoji: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = emoji, fontSize = 20.sp)
        }
    }
}

@Composable
private fun PopMenuRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    iconRotation: Float = 0f,
    isDestructive: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(18.dp)
                    .then(if (iconRotation != 0f) Modifier.rotate(iconRotation) else Modifier)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.1.sp
            ),
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            modifier = Modifier.size(16.dp)
        )
    }
}

internal data class SmsTextMetrics(
    val charCount: Int,
    val wordCount: Int,
    val lineCount: Int,
    val isGsm7: Boolean,
    val encodingLabel: String
)

private const val GSM7_BASIC_AND_EXT_CHARS =
    "@£\$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡" +
        "ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà" +
        "^{}\\[~]|€"

internal fun computeSmsMetrics(body: String): SmsTextMetrics {
    val chars = body.length
    val words = if (body.isBlank()) 0 else body.trim().split(Regex("\\s+")).size
    val lines = if (body.isEmpty()) 0 else body.count { it == '\n' } + 1
    var allGsm7 = true
    for (i in 0 until body.length) {
        if (GSM7_BASIC_AND_EXT_CHARS.indexOf(body[i]) < 0) {
            allGsm7 = false
            break
        }
    }
    val enc = if (allGsm7) "GSM-7 (160/part)" else "Unicode UCS-2 (70/part)"
    return SmsTextMetrics(
        charCount = chars,
        wordCount = words,
        lineCount = lines,
        isGsm7 = allGsm7,
        encodingLabel = enc
    )
}
