package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DecryptedSmsMessage
import com.example.data.MessageDirection
import com.example.data.MessageReactionEntry
import com.example.service.ContactsLoader
import com.example.service.MengiTexNotificationManager
import com.example.service.SmsLinkDetector
import com.example.ui.components.MengiLuxuryAccelerate
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OutfitFontFamily

private data class EmojiCategoryTab(
    val iconEmoji: String,
    val labelSw: String,
    val labelEn: String,
    val emojis: List<String>
)

private val ALL_EMOJI_CATEGORIES = listOf(
    EmojiCategoryTab(
        iconEmoji = "😀",
        labelSw = "Hisia",
        labelEn = "Faces",
        emojis = listOf(
            "😀", "😃", "😄", "😁", "😆", "😂", "🤣", "😊",
            "😇", "🙂", "😉", "😌", "😍", "🥰", "😘", "😋",
            "😜", "🤪", "😎", "🤩", "🥳", "😏", "😒", "😞",
            "😔", "😟", "😕", "🙁", "😣", "😖", "😫", "😩",
            "🥺", "😢", "😭", "😤", "😠", "😡", "🤯", "😳",
            "🥵", "🥶", "😱", "😨", "🤔", "🤫", "🤭", "😴"
        )
    ),
    EmojiCategoryTab(
        iconEmoji = "❤️",
        labelSw = "Upendo",
        labelEn = "Hearts",
        emojis = listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
            "🤎", "💔", "❤️‍🔥", "💕", "💞", "💓", "💗", "💖",
            "💘", "💝", "💟", "🫶", "💋", "🌹", "💐", "💍"
        )
    ),
    EmojiCategoryTab(
        iconEmoji = "👍",
        labelSw = "Mikono",
        labelEn = "Hands",
        emojis = listOf(
            "👍", "👎", "👌", "🤌", "✌️", "🤞", "🤟", "🤘",
            "🤙", "👈", "👉", "👆", "👇", "☝️", "✋", "🤚",
            "🖐️", "🖖", "👋", "👏", "🙌", "👐", "🤲", "🤝",
            "🙏", "✍️", "💪", "🫡"
        )
    ),
    EmojiCategoryTab(
        iconEmoji = "🎉",
        labelSw = "Sherehe",
        labelEn = "Fun",
        emojis = listOf(
            "🎉", "🎊", "🎈", "🎁", "🎂", "🍰", "🥂", "🍾",
            "🏆", "🥇", "🎯", "🔥", "✨", "⭐", "🌟", "💫",
            "⚡", "💥", "☀️", "🌙", "🌈", "🎵", "🎶", "🚀"
        )
    ),
    EmojiCategoryTab(
        iconEmoji = "✅",
        labelSw = "Alama",
        labelEn = "Symbols",
        emojis = listOf(
            "✅", "❌", "⚠️", "💯", "💢", "💬", "💭", "🔔",
            "📌", "📍", "🔒", "🔑", "📱", "📞", "💰", "💵",
            "💳", "🚗", "✈️", "🏠", "⏰", "📅", "📝", "🙌"
        )
    )
)

/**
 * Small Inline Horizontal Pop Bar rendered directly BELOW the tapped text message bubble.
 * - Starts with a dedicated Emoji icon button; tapping it opens a compact categorized All-Emojis tray
 * - Followed by slim horizontal scrollable action pills right underneath the text
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InlineMessageHorizontalBar(
    message: DecryptedSmsMessage,
    currentReaction: MessageReactionEntry?,
    isPinned: Boolean = false,
    onReactEmoji: (String) -> Unit,
    onRemoveReaction: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onForward: () -> Unit,
    onMoveToTrash: () -> Unit,
    onQuoteReply: () -> Unit,
    onSelectPartialText: () -> Unit,
    onEditInComposer: () -> Unit,
    onSelectMultiple: () -> Unit,
    onScheduleMessage: () -> Unit,
    onTogglePinMessage: () -> Unit,
    onCopySpecificText: (String) -> Unit,
    onCallPhoneNumber: (String) -> Unit,
    onOpenLink: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isSw = s.btnCancel == "Ghairi"
    val isSecret = message.isSecretBurnAfterRead
    val isOutgoing = message.direction == MessageDirection.OUTGOING

    var showAllEmojis by remember(message.id) { mutableStateOf(false) }
    var selectedCategoryIdx by remember(message.id) { mutableIntStateOf(0) }

    val detectedPhones = remember(message.body, isSecret) {
        if (isSecret) emptyList() else ContactsLoader.extractPhoneNumbersFromText(message.body)
    }
    val detectedOtp = remember(message.body, isSecret) {
        if (isSecret) null else MengiTexNotificationManager.extractOtpCode(message.body)
    }
    val detectedLinks = remember(message.body, isSecret) {
        if (isSecret) emptyList() else SmsLinkDetector.extractLinksFromText(message.body)
    }

    val barBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val chipBg = MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. Small Slim Horizontal Action Pill Bar
        Surface(
            shape = RoundedCornerShape(50),
            color = barBg,
            border = BorderStroke(1.05.dp, luxuryVerticalRimBrush(highlighted = true)),
            tonalElevation = 0.dp,
            shadowElevation = 5.dp,
            modifier = Modifier.testTag("message_hold_pop_view")
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Dedicated Emoji Icon Button -> Tap to open ALL emojis
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (showAllEmojis) {
                        MaterialTheme.colorScheme.primary
                    } else if (currentReaction != null) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        chipBg
                    },
                    border = BorderStroke(
                        0.95.dp,
                        luxuryVerticalRimBrush(highlighted = showAllEmojis || currentReaction != null)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .premiumBounceClickable(pressedScale = 0.93f) {
                            showAllEmojis = !showAllEmojis
                        }
                        .testTag("reaction_more_emojis_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (currentReaction != null && !showAllEmojis) {
                            Text(
                                text = currentReaction.emoji,
                                fontSize = 13.5.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.EmojiEmotions,
                                contentDescription = if (isSw) "Emoji Zote" else "All Emojis",
                                tint = if (showAllEmojis) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "Emoji",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (showAllEmojis) {
                                MaterialTheme.colorScheme.onPrimary
                            } else if (currentReaction != null) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                    }
                }

                if (currentReaction != null) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .premiumBounceClickable(pressedScale = 0.9f) {
                                onRemoveReaction()
                                onDismiss()
                            }
                            .testTag("reaction_clear_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isSw) "Ondoa Emoji" else "Remove Emoji",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                // Subtle hairline divider
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .width(1.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                // Instant OTP / Phone chips if detected
                if (detectedOtp != null) {
                    InlineHorizontalChip(
                        icon = Icons.Filled.Key,
                        label = detectedOtp,
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer,
                        testTag = "pop_copy_otp_button",
                        onClick = { onCopySpecificText(detectedOtp) }
                    )
                }
                detectedPhones.take(1).forEach { num ->
                    InlineHorizontalChip(
                        icon = Icons.Filled.Call,
                        label = if (isSw) "Piga" else "Call",
                        bg = MaterialTheme.colorScheme.secondaryContainer,
                        fg = MaterialTheme.colorScheme.onSecondaryContainer,
                        testTag = "pop_call_number_button",
                        onClick = { onCallPhoneNumber(num) }
                    )
                }
                detectedLinks.take(1).forEach { link ->
                    InlineHorizontalChip(
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        label = if (isSw) "Fungua Link" else "Open Link",
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer,
                        testTag = "pop_open_link_button",
                        onClick = { onOpenLink(link.openUrl) }
                    )
                }

                // Horizontal Action Pills
                if (!isSecret) {
                    InlineHorizontalChip(
                        icon = Icons.AutoMirrored.Filled.Reply,
                        label = if (isSw) "Jibu" else "Reply",
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer,
                        testTag = "hold_action_quote_reply",
                        onClick = onQuoteReply
                    )
                    InlineHorizontalChip(
                        icon = Icons.Filled.ContentCopy,
                        label = if (isSw) "Nakili" else "Copy",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_copy",
                        onClick = onCopy
                    )
                    InlineHorizontalChip(
                        icon = Icons.AutoMirrored.Filled.Forward,
                        label = if (isSw) "Tuma" else "Forward",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_forward",
                        onClick = onForward
                    )
                }

                InlineHorizontalChip(
                    icon = Icons.Filled.PushPin,
                    label = if (isPinned) "Unpin" else "Pin",
                    bg = if (isPinned) MaterialTheme.colorScheme.tertiaryContainer else chipBg,
                    fg = if (isPinned) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
                    iconRotation = 45f,
                    testTag = "hold_action_pin_sms",
                    onClick = onTogglePinMessage
                )

                if (!isSecret) {
                    InlineHorizontalChip(
                        icon = Icons.Filled.Edit,
                        label = if (isSw) "Hariri" else "Edit",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_edit_composer",
                        onClick = onEditInComposer
                    )
                    InlineHorizontalChip(
                        icon = Icons.Filled.SelectAll,
                        label = if (isSw) "Maneno" else "Select",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_select_partial_text",
                        onClick = onSelectPartialText
                    )
                    InlineHorizontalChip(
                        icon = Icons.Filled.ScheduleSend,
                        label = if (isSw) "Panga" else "Schedule",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_schedule",
                        onClick = onScheduleMessage
                    )
                    InlineHorizontalChip(
                        icon = Icons.Filled.Share,
                        label = if (isSw) "Shiriki" else "Share",
                        bg = chipBg,
                        fg = MaterialTheme.colorScheme.onSurface,
                        testTag = "hold_action_share",
                        onClick = onShare
                    )
                }

                InlineHorizontalChip(
                    icon = Icons.Filled.CheckCircleOutline,
                    label = if (isSw) "Chagua" else "Multi",
                    bg = chipBg,
                    fg = MaterialTheme.colorScheme.onSurface,
                    testTag = "hold_action_select_multiple",
                    onClick = onSelectMultiple
                )

                InlineHorizontalChip(
                    icon = Icons.Filled.DeleteOutline,
                    label = s.btnDelete,
                    bg = MaterialTheme.colorScheme.errorContainer,
                    fg = MaterialTheme.colorScheme.onErrorContainer,
                    testTag = "hold_action_trash",
                    onClick = onMoveToTrash
                )
            }
        }

        // 2. Compact Categorized All-Emojis Tray (opens directly below when Emoji icon is tapped)
        AnimatedVisibility(
            visible = showAllEmojis,
            enter = expandVertically(tween(110, easing = MengiLuxuryDecelerate)) +
                fadeIn(tween(105, easing = MengiLuxuryDecelerate)),
            exit = shrinkVertically(tween(85, easing = MengiLuxuryAccelerate)) +
                fadeOut(tween(80, easing = MengiLuxuryAccelerate))
        ) {
            val activeCategory = ALL_EMOJI_CATEGORIES.getOrElse(selectedCategoryIdx) { ALL_EMOJI_CATEGORIES.first() }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = barBg,
                border = BorderStroke(1.05.dp, luxuryVerticalRimBrush(highlighted = true)),
                tonalElevation = 0.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = 328.dp)
                    .testTag("message_reaction_emoji_bar")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Horizontal Category Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ALL_EMOJI_CATEGORIES.forEachIndexed { idx, cat ->
                            val isSelectedTab = idx == selectedCategoryIdx
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelectedTab) MaterialTheme.colorScheme.primaryContainer else chipBg,
                                border = BorderStroke(
                                    0.9.dp,
                                    luxuryVerticalRimBrush(highlighted = isSelectedTab)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .premiumBounceClickable(pressedScale = 0.94f) {
                                        selectedCategoryIdx = idx
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = cat.iconEmoji, fontSize = 13.sp)
                                    Text(
                                        text = if (isSw) cat.labelSw else cat.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelectedTab) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Scrollable Compact Grid of Emojis in Selected Category
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        activeCategory.emojis.forEach { emoji ->
                            val isChosen = currentReaction?.emoji == emoji
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isChosen) MaterialTheme.colorScheme.primaryContainer
                                        else chipBg
                                    )
                                    .then(
                                        if (isChosen) {
                                            Modifier.border(0.9.dp, luxuryVerticalRimBrush(highlighted = true), CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .premiumBounceClickable(pressedScale = 0.88f) {
                                        onReactEmoji(emoji)
                                        showAllEmojis = false
                                        onDismiss()
                                    }
                                    .testTag("reaction_emoji_$emoji"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineHorizontalChip(
    icon: ImageVector,
    label: String,
    bg: Color,
    fg: Color,
    iconRotation: Float = 0f,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(0.85.dp, luxuryVerticalRimBrush()),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .premiumBounceClickable(pressedScale = 0.93f, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier
                    .size(14.dp)
                    .then(if (iconRotation != 0f) Modifier.rotate(iconRotation) else Modifier)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = fg,
                maxLines = 1
            )
        }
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
