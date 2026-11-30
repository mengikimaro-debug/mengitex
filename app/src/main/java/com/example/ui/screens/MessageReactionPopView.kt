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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Key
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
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

private val QUICK_REACTION_EMOJIS = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
private val EXTRA_REACTION_EMOJIS = listOf(
    "🔥", "👏", "🎉", "💯", "😍", "😭",
    "🤔", "😎", "🫶", "✨", "👌", "💪",
    "🤝", "🙌", "✅", "❌", "💔", "😡"
)

/**
 * Clean Native Android / One UI Floating Context Pop View when holding/tapping a message.
 * Displays a compact emoji reaction pill above a crisp, borderless action menu (no Details clutter).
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

    val scaleAnim = remember { Animatable(0.92f) }
    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(message.id) {
        scaleAnim.snapTo(0.92f)
        alphaAnim.snapTo(0f)
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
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

    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val popCardBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val popHeaderBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val popControlBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val popCardBorder = BorderStroke(
        0.75.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isLightSurface) 0.9f else 0.7f)
    )

    val verticalBias = remember(anchorYFraction) {
        ((anchorYFraction - 0.5f) * 2f).coerceIn(-0.72f, 0.72f)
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
                .systemBarsPadding()
                .clickable(
                    interactionSource = backdropInteraction,
                    indication = null,
                    onClick = onDismiss
                )
                .padding(
                    start = if (isOutgoing) 48.dp else 12.dp,
                    end = if (isOutgoing) 12.dp else 48.dp,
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
                    .widthIn(max = 276.dp)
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
                shape = RoundedCornerShape(26.dp),
                color = popCardBg,
                border = popCardBorder,
                tonalElevation = 0.dp,
                shadowElevation = 10.dp,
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
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(popControlBg)
                                    .clickable {
                                        onRemoveReaction()
                                        onDismiss()
                                    }
                                    .testTag("reaction_clear_pill"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isSw) "Ondoa" else "Remove",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showMoreEmojis) MaterialTheme.colorScheme.primaryContainer
                                    else popControlBg
                                )
                                .clickable { showMoreEmojis = !showMoreEmojis }
                                .testTag("reaction_more_emojis_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (showMoreEmojis) Icons.Filled.ExpandLess else Icons.Filled.Add,
                                contentDescription = if (isSw) "Emoji Zaidi" else "More Emojis",
                                tint = if (showMoreEmojis) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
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

            // 2. Clean Floating Action Menu (Crisp Pop Surface + Native Android SansSerif)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = popCardBg,
                border = popCardBorder,
                tonalElevation = 0.dp,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .testTag("message_hold_pop_view")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 6.dp)
                ) {
                    if (!isSecret && message.body.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(popHeaderBg)
                                .padding(horizontal = 16.dp, vertical = 11.dp)
                        ) {
                            Text(
                                text = message.body.replace('\n', ' ').trim(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    } else {
                        Box(modifier = Modifier.padding(top = 6.dp))
                    }

                    if (detectedOtp != null) {
                        PopMenuRow(
                            icon = Icons.Filled.Key,
                            title = if (isSw) "Nakili Kodi: $detectedOtp" else "Copy OTP: $detectedOtp",
                            tint = MaterialTheme.colorScheme.primary,
                            testTag = "pop_copy_otp_button",
                            onClick = { onCopySpecificText(detectedOtp) }
                        )
                    }

                    detectedPhones.take(2).forEach { num ->
                        PopMenuRow(
                            icon = Icons.Filled.Call,
                            title = if (isSw) "Piga $num" else "Call $num",
                            tint = MaterialTheme.colorScheme.primary,
                            testTag = "pop_call_number_button",
                            onClick = { onCallPhoneNumber(num) }
                        )
                    }

                    if (!isSecret) {
                        PopMenuRow(
                            icon = Icons.AutoMirrored.Filled.Reply,
                            title = if (isSw) "Jibu" else "Reply",
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_quote_reply",
                            onClick = onQuoteReply
                        )
                        PopMenuRow(
                            icon = Icons.Filled.ContentCopy,
                            title = s.convActionCopy,
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_copy",
                            onClick = onCopy
                        )
                        PopMenuRow(
                            icon = Icons.Filled.SelectAll,
                            title = if (isSw) "Chagua sehemu ya maneno" else "Select text",
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_select_partial_text",
                            onClick = onSelectPartialText
                        )
                        PopMenuRow(
                            icon = Icons.AutoMirrored.Filled.Forward,
                            title = s.convActionForward,
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_forward",
                            onClick = onForward
                        )
                        PopMenuRow(
                            icon = Icons.Filled.Share,
                            title = s.convActionShare,
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_share",
                            onClick = onShare
                        )
                    }

                    PopMenuRow(
                        icon = Icons.Filled.PushPin,
                        title = if (isPinned) {
                            if (isSw) "Ondoa bandiko" else "Unpin"
                        } else {
                            if (isSw) "Bandika juu" else "Pin"
                        },
                        tint = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_pin_sms",
                        onClick = onTogglePinMessage
                    )

                    if (!isSecret) {
                        PopMenuRow(
                            icon = Icons.Filled.Edit,
                            title = if (isSw) "Hariri kwenye ujumbe" else "Edit in composer",
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_edit_composer",
                            onClick = onEditInComposer
                        )
                        PopMenuRow(
                            icon = Icons.Filled.ScheduleSend,
                            title = if (isSw) "Panga muda wa kutuma" else "Schedule",
                            tint = MaterialTheme.colorScheme.onSurface,
                            testTag = "hold_action_schedule",
                            onClick = onScheduleMessage
                        )
                    }

                    PopMenuRow(
                        icon = Icons.Filled.CheckCircleOutline,
                        title = if (isSw) "Chagua jumbe nyingi" else "Select multiple",
                        tint = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_select_multiple",
                        onClick = onSelectMultiple
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    PopMenuRow(
                        icon = Icons.Filled.DeleteOutline,
                        title = s.btnDelete,
                        tint = MaterialTheme.colorScheme.error,
                        isDestructive = true,
                        testTag = "hold_action_trash",
                        onClick = onMoveToTrash
                    )
                }
            }
        }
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
    isDestructive: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.SansSerif,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.1.sp
            ),
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
