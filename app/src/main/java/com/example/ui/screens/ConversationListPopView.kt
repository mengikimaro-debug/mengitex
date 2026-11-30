package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Native Android System Options Pop View shown when long-pressing a conversation thread.
 */
@Composable
fun ConversationListPopViewDialog(
    anchorThread: ConversationThread,
    selectedCount: Int,
    totalCount: Int,
    isAllSelected: Boolean,
    isAnchorMuted: Boolean,
    isAnchorPinned: Boolean = false,
    isSw: Boolean,
    canCallAnchor: Boolean,
    onMarkAll: () -> Unit,
    onUnmarkAll: () -> Unit,
    onSelectMoreOnList: () -> Unit,
    onTogglePinSelected: () -> Unit = {},
    onDeleteSelected: () -> Unit,
    onMarkSelectedRead: () -> Unit,
    onToggleMuteSelected: () -> Unit,
    onOpenAnchorChat: () -> Unit,
    onViewAnchorProfile: () -> Unit,
    onCallAnchor: () -> Unit,
    onCopyAnchorNumber: () -> Unit,
    onAllowBlockedAd: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val activeCount = selectedCount.coerceAtLeast(1)
    val isSingle = activeCount == 1
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val popBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val headerBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val popBorder = BorderStroke(
        0.95.dp,
        if (isLightSurface) {
            MaterialTheme.colorScheme.outlineVariant
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        }
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = popBg,
            border = popBorder,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 310.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .testTag("conversation_list_pop_view")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 6.dp)
            ) {
                // Clean Android System Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSingle) {
                                anchorThread.displayName.trim().take(2).uppercase().ifEmpty { "SM" }
                            } else {
                                activeCount.toString()
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSingle) {
                                anchorThread.displayName
                            } else {
                                if (isSw) "Mazungumzo $activeCount" else "$activeCount Selected"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSingle) {
                                val msgWord = if (isSw) "ujumbe" else "msgs"
                                "${anchorThread.phoneNumber} • ${anchorThread.messageCount} $msgWord"
                            } else {
                                "$activeCount / $totalCount"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("pop_view_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isSw) "Funga" else "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                if (isSingle) {
                    SystemListOptionRow(
                        icon = Icons.Filled.Chat,
                        title = if (isSw) "Fungua mazungumzo" else "Open conversation",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onOpenAnchorChat,
                        modifier = Modifier.testTag("pop_view_open_chat_button")
                    )
                }

                SystemListOptionRow(
                    icon = Icons.Filled.PushPin,
                    title = if (isAnchorPinned) {
                        if (isSw) "Ondoa bandiko" else "Unpin"
                    } else {
                        if (isSw) "Bandika juu" else "Pin to top"
                    },
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onTogglePinSelected,
                    modifier = Modifier.testTag("pop_view_pin_chat_button")
                )

                SystemListOptionRow(
                    icon = Icons.Filled.MarkChatRead,
                    title = if (isSw) "Weka imesomwa" else "Mark as read",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onMarkSelectedRead,
                    modifier = Modifier.testTag("pop_view_mark_read_button")
                )

                SystemListOptionRow(
                    icon = if (isAnchorMuted) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                    title = if (isAnchorMuted) {
                        if (isSw) "Washa arifa" else "Unmute notifications"
                    } else {
                        if (isSw) "Nyamazisha arifa" else "Mute notifications"
                    },
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onToggleMuteSelected,
                    modifier = Modifier.testTag("pop_view_mute_button")
                )

                if (isSingle && onAllowBlockedAd != null) {
                    SystemListOptionRow(
                        icon = Icons.Filled.VerifiedUser,
                        title = if (isSw) "Ruhusu mtumaji" else "Allow sender",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onAllowBlockedAd,
                        modifier = Modifier.testTag("pop_view_allow_ad_button")
                    )
                }

                if (isSingle) {
                    if (canCallAnchor) {
                        SystemListOptionRow(
                            icon = Icons.Filled.Call,
                            title = if (isSw) "Piga simu" else "Call",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = onCallAnchor,
                            modifier = Modifier.testTag("pop_view_call_button")
                        )
                    }
                    SystemListOptionRow(
                        icon = Icons.Filled.ContentCopy,
                        title = if (isSw) "Nakili namba" else "Copy number",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onCopyAnchorNumber,
                        modifier = Modifier.testTag("pop_view_copy_button")
                    )
                    SystemListOptionRow(
                        icon = Icons.Filled.AccountCircle,
                        title = if (isSw) "Taarifa za contact" else "Contact info",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onViewAnchorProfile,
                        modifier = Modifier.testTag("pop_view_profile_button")
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )

                SystemListOptionRow(
                    icon = Icons.Filled.Checklist,
                    title = if (isSw) "Chagua nyingi" else "Select multiple",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onSelectMoreOnList,
                    modifier = Modifier.testTag("pop_view_select_more_button")
                )

                SystemListOptionRow(
                    icon = Icons.Filled.SelectAll,
                    title = if (isSw) "Chagua zote" else "Select all",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onMarkAll,
                    modifier = Modifier.testTag("pop_view_mark_all_button")
                )

                if (isAllSelected || selectedCount > 1) {
                    SystemListOptionRow(
                        icon = Icons.Filled.Deselect,
                        title = if (isSw) "Ondoa alama zote" else "Deselect all",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onUnmarkAll,
                        modifier = Modifier.testTag("pop_view_unmark_all_button")
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )

                SystemListOptionRow(
                    icon = Icons.Filled.DeleteOutline,
                    title = if (isSingle) {
                        if (isSw) "Futa" else "Delete"
                    } else {
                        if (isSw) "Futa ($activeCount)" else "Delete ($activeCount)"
                    },
                    tint = MaterialTheme.colorScheme.error,
                    isDestructive = true,
                    onClick = onDeleteSelected,
                    modifier = Modifier.testTag("pop_view_delete_button")
                )
            }
        }
    }
}

/**
 * Floating Action Bar displayed while multi-selecting conversations on the list.
 */
@Composable
fun ConversationMultiSelectFloatingBar(
    selectedCount: Int,
    totalCount: Int,
    isAllSelected: Boolean,
    allSelectedPinned: Boolean = false,
    isSw: Boolean,
    onMarkAllToggle: () -> Unit,
    onTogglePin: () -> Unit = {},
    onMarkRead: () -> Unit,
    onDelete: () -> Unit,
    onOpenMorePopView: () -> Unit,
    onExitSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val barBg = if (isLightSurface) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val barBorder = BorderStroke(
        0.95.dp,
        if (isLightSurface) {
            MaterialTheme.colorScheme.outlineVariant
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        }
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = barBg,
        border = barBorder,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("conversation_multiselect_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onExitSelection,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("multiselect_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (isSw) "Funga" else "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = if (isSw) "$selectedCount / $totalCount Zimechaguliwa"
                    else "$selectedCount / $totalCount Selected",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onMarkAllToggle)
                        .testTag("multiselect_mark_all_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isAllSelected) Icons.Filled.Deselect else Icons.Filled.SelectAll,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isAllSelected) {
                                if (isSw) "Ondoa Zote" else "Unmark All"
                            } else {
                                if (isSw) "Chagua Zote" else "Mark All"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PopQuickPillButton(
                    icon = Icons.Filled.PushPin,
                    label = if (allSelectedPinned) "Unpin" else if (isSw) "Bandika" else "Pin",
                    highlighted = !allSelectedPinned,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onTogglePin,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multiselect_pin_button")
                )
                PopQuickPillButton(
                    icon = Icons.Filled.MarkChatRead,
                    label = if (isSw) "Imesomwa" else "Read",
                    highlighted = false,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onMarkRead,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multiselect_read_button")
                )
                PopQuickPillButton(
                    icon = Icons.Filled.Delete,
                    label = if (isSw) "Futa ($selectedCount)" else "Delete ($selectedCount)",
                    highlighted = true,
                    accentColor = MaterialTheme.colorScheme.error,
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("multiselect_delete_button")
                )
                PopQuickPillButton(
                    icon = Icons.Filled.MoreHoriz,
                    label = if (isSw) "Zaidi" else "More",
                    highlighted = false,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenMorePopView,
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("multiselect_more_button")
                )
            }
        }
    }
}

@Composable
private fun SystemListOptionRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.1.sp
            ),
            color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PopQuickPillButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        highlighted && accentColor == MaterialTheme.colorScheme.error -> MaterialTheme.colorScheme.errorContainer
        highlighted -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fg = when {
        highlighted && accentColor == MaterialTheme.colorScheme.error -> MaterialTheme.colorScheme.onErrorContainer
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        shape = shape,
        color = bg,
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) fg else accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
