package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DecryptedSmsMessage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.extractInitials
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.android17AvatarColors
import kotlinx.coroutines.delay

/**
 * 2026 In-App Floating Pop Message Overlay:
 * - Shows a clear Pop Message Icon badge + Sender Monogram Avatar so the user immediately knows
 *   WHICH incoming message popped in (always preserving the sender's exact name, even for ads/services).
 * - Includes an expandable inline "Pop Reply" box so the user can reply right from the pop banner.
 * - Tapping the banner opens the conversation directly.
 */
@Composable
fun InAppPopMessageOverlay(
    message: DecryptedSmsMessage?,
    hidePreviewForPrivacy: Boolean,
    autoDismissSeconds: Int = 8,
    onOpenConversation: (contactName: String, phoneNumber: String) -> Unit,
    onSendPopReply: (contactName: String, phoneNumber: String, replyBody: String) -> Unit,
    onDismiss: () -> Unit,
    onReplyingStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var showReplyInput by remember(message?.id) { mutableStateOf(false) }
    var replyText by remember(message?.id) { mutableStateOf("") }
    val replyFocusRequester = remember { FocusRequester() }

    LaunchedEffect(showReplyInput, message?.id) {
        onReplyingStateChange(message != null && showReplyInput)
        if (message != null && showReplyInput) {
            runCatching { replyFocusRequester.requestFocus() }
        }
    }

    // Auto-dismiss after configured duration unless user is actively typing a Pop Reply
    LaunchedEffect(message?.id, showReplyInput, autoDismissSeconds) {
        if (message != null && !showReplyInput) {
            delay(autoDismissSeconds.coerceIn(3, 20) * 1000L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(
            animationSpec = MengiMotion.intOffsetSpatialFast(),
            initialOffsetY = { -it }
        ) + scaleIn(
            initialScale = 0.94f,
            animationSpec = MengiMotion.spatialBouncy()
        ) + fadeIn(tween(130, easing = MengiLuxuryDecelerate)),
        exit = slideOutVertically(
            animationSpec = tween(115, easing = MengiLuxuryAccelerate),
            targetOffsetY = { -it }
        ) + scaleOut(
            targetScale = 0.95f,
            animationSpec = tween(100, easing = MengiLuxuryAccelerate)
        ) + fadeOut(tween(90)),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        val msg = message ?: return@AnimatedVisibility
        val displaySender = msg.contactName.ifBlank { msg.phoneNumber }
        val isDark = LocalIsDarkTheme.current
        val (avatarBg, avatarFg) = remember(msg.phoneNumber, isDark) {
            android17AvatarColors(msg.phoneNumber, isDark)
        }
        val shape = RoundedCornerShape(26.dp)
        val colorScheme = MaterialTheme.colorScheme
        val popBg = if (isDark) {
            lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.78f)
        } else {
            lerp(colorScheme.surface, Color.White, 0.94f)
        }
        val borderColor = colorScheme.outlineVariant
        Surface(
            shape = shape,
            color = popBg,
            border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = false)),
            tonalElevation = 0.dp,
            shadowElevation = if (isDark) 8.dp else 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .testTag("in_app_pop_message_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenConversation(displaySender, msg.phoneNumber)
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(avatarBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = extractInitials(displaySender),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = avatarFg
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MarkChatUnread,
                                contentDescription = s.popBadgeLabel,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp)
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
                                text = displaySender,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = s.popBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = if (hidePreviewForPrivacy || msg.isSecretBurnAfterRead) {
                                s.secretCardMask
                            } else {
                                msg.body
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pop_dismiss_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = s.btnClose,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Quick Action Row: Pop Reply + Open Chat
                if (!showReplyInput) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .premiumBounceClickable(pressedScale = 0.95f) { showReplyInput = true }
                                .testTag("pop_reply_expand_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Reply,
                                    contentDescription = s.popReplyBtn,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.popReplyBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .premiumBounceClickable(pressedScale = 0.95f) {
                                    onDismiss()
                                    onOpenConversation(displaySender, msg.phoneNumber.ifBlank { displaySender })
                                }
                                .testTag("pop_open_chat_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s.popOpenChat,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Expandable Inline Pop Reply Composer
                AnimatedVisibility(
                    visible = showReplyInput,
                    enter = mengiExpandEnter(),
                    exit = mengiExpandExit()
                ) {
                    val targetPhone = msg.phoneNumber.ifBlank { displaySender }
                    val dispatchPopReply: () -> Unit = {
                        val outgoing = replyText.trim()
                        if (outgoing.isNotEmpty() && targetPhone.isNotBlank()) {
                            replyText = ""
                            showReplyInput = false
                            onReplyingStateChange(false)
                            onSendPopReply(displaySender, targetPhone, outgoing)
                            onDismiss()
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (replyText.isEmpty()) {
                                    Text(
                                        text = s.popReplyPlaceholder,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = replyText,
                                    onValueChange = { replyText = it },
                                    maxLines = 3,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { dispatchPopReply() }),
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(replyFocusRequester)
                                        .testTag("pop_reply_text_input")
                                )
                            }
                        }

                        val canSend = replyText.isNotBlank() && targetPhone.isNotBlank()
                        val sendShape = RoundedCornerShape(18.dp)
                        val sendGradStart = if (canSend) {
                            colorScheme.primary
                        } else {
                            colorScheme.surfaceContainerHigh
                        }
                        val sendGradEnd = if (canSend) {
                            lerp(colorScheme.primary, if (isDark) colorScheme.primaryContainer else Color.Black, if (isDark) 0.26f else 0.20f)
                        } else {
                            colorScheme.surfaceContainerLow
                        }
                        val sendRim = if (canSend) {
                            Color.White.copy(alpha = if (isDark) 0.55f else 0.22f)
                        } else {
                            colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(sendShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(sendGradStart, sendGradEnd),
                                        start = Offset(0f, 0f),
                                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                                    )
                                )
                                .luxurySheenSweep(
                                    enabled = canSend,
                                    peakAlpha = if (isDark) 0.58f else 0.42f,
                                    cycleMillis = 4400,
                                    cornerRadius = 18.dp,
                                    strokeWidth = 1.3.dp
                                )
                                .border(
                                    width = 0.9.dp,
                                    brush = Brush.verticalGradient(listOf(sendRim, sendRim.copy(alpha = 0.25f))),
                                    shape = sendShape
                                )
                                .premiumBounceClickable(enabled = canSend, pressedScale = 0.90f) { dispatchPopReply() }
                                .testTag("pop_reply_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = s.popReplySend,
                                tint = if (canSend) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
