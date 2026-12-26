package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val popBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val groupBg = MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = MaterialTheme.colorScheme.outlineVariant

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = popBg,
            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.72f)),
            tonalElevation = 0.dp,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(min = 308.dp, max = 388.dp)
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("conversation_list_pop_view")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header card strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(groupBg)
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pop_view_close_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)),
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

                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = borderColor.copy(alpha = 0.65f)
                )

                // Group 1: Thread & Contact Actions
                PopOptionGroupCard(
                    bg = groupBg,
                    borderColor = borderColor,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    if (isSingle) {
                        SystemListOptionRow(
                            icon = Icons.Filled.Chat,
                            title = if (isSw) "Fungua mazungumzo" else "Open conversation",
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenAnchorChat,
                            modifier = Modifier.testTag("pop_view_open_chat_button")
                        )
                        PopRowDivider(borderColor)
                    }

                    SystemListOptionRow(
                        icon = Icons.Filled.PushPin,
                        title = if (isAnchorPinned) {
                            if (isSw) "Ondoa bandiko" else "Unpin"
                        } else {
                            if (isSw) "Bandika juu" else "Pin to top"
                        },
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onTogglePinSelected,
                        modifier = Modifier.testTag("pop_view_pin_chat_button")
                    )
                    PopRowDivider(borderColor)

                    SystemListOptionRow(
                        icon = Icons.Filled.MarkChatRead,
                        title = if (isSw) "Weka imesomwa" else "Mark as read",
                        tint = MaterialTheme.colorScheme.secondary,
                        onClick = onMarkSelectedRead,
                        modifier = Modifier.testTag("pop_view_mark_read_button")
                    )
                    PopRowDivider(borderColor)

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
                        PopRowDivider(borderColor)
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
                            PopRowDivider(borderColor)
                            SystemListOptionRow(
                                icon = Icons.Filled.Call,
                                title = if (isSw) "Piga simu" else "Call",
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = onCallAnchor,
                                modifier = Modifier.testTag("pop_view_call_button")
                            )
                        }
                        PopRowDivider(borderColor)
                        SystemListOptionRow(
                            icon = Icons.Filled.ContentCopy,
                            title = if (isSw) "Nakili namba" else "Copy number",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = onCopyAnchorNumber,
                            modifier = Modifier.testTag("pop_view_copy_button")
                        )
                        PopRowDivider(borderColor)
                        SystemListOptionRow(
                            icon = Icons.Filled.AccountCircle,
                            title = if (isSw) "Taarifa za contact" else "Contact info",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = onViewAnchorProfile,
                            modifier = Modifier.testTag("pop_view_profile_button")
                        )
                    }
                }

                // Group 2: Multi-Select Tools
                PopOptionGroupCard(
                    bg = groupBg,
                    borderColor = borderColor,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    SystemListOptionRow(
                        icon = Icons.Filled.Checklist,
                        title = if (isSw) "Chagua nyingi" else "Select multiple",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onSelectMoreOnList,
                        modifier = Modifier.testTag("pop_view_select_more_button")
                    )
                    PopRowDivider(borderColor)
                    SystemListOptionRow(
                        icon = Icons.Filled.SelectAll,
                        title = if (isSw) "Chagua zote" else "Select all",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = onMarkAll,
                        modifier = Modifier.testTag("pop_view_mark_all_button")
                    )

                    if (isAllSelected || selectedCount > 1) {
                        PopRowDivider(borderColor)
                        SystemListOptionRow(
                            icon = Icons.Filled.Deselect,
                            title = if (isSw) "Ondoa alama zote" else "Deselect all",
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = onUnmarkAll,
                            modifier = Modifier.testTag("pop_view_unmark_all_button")
                        )
                    }
                }

                // Group 3: Destructive Action
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    SystemListOptionRow(
                        icon = Icons.Filled.DeleteOutline,
                        title = if (isSingle) {
                            if (isSw) "Futa" else "Delete"
                        } else {
                            if (isSw) "Futa ($activeCount)" else "Delete ($activeCount)"
                        },
                        tint = MaterialTheme.colorScheme.error,
                        isDestructive = true,
                        showChevron = false,
                        onClick = onDeleteSelected,
                        modifier = Modifier.testTag("pop_view_delete_button")
                    )
                }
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
    val barBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = barBg,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.72f)),
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .navigationBarsPadding()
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onExitSelection,
                    modifier = Modifier.testTag("multiselect_exit_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.55f)),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = if (isSw) "Funga" else "Close",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Text(
                    text = if (isSw) "$selectedCount / $totalCount Zimechaguliwa"
                    else "$selectedCount / $totalCount Selected",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onMarkAllToggle)
                        .testTag("multiselect_mark_all_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
private fun PopOptionGroupCard(
    bg: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.55f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) {
        Column(content = content)
    }
}

@Composable
private fun PopRowDivider(borderColor: Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp, end = 14.dp),
        thickness = 0.7.dp,
        color = borderColor.copy(alpha = 0.5f)
    )
}

@Composable
private fun SystemListOptionRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    isDestructive: Boolean = false,
    showChevron: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (isDestructive) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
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
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        }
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
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val fg = when {
        highlighted && accentColor == MaterialTheme.colorScheme.error -> MaterialTheme.colorScheme.onErrorContainer
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderColor = when {
        highlighted && accentColor == MaterialTheme.colorScheme.error -> MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        highlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    }
    Surface(
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) fg else accentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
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
