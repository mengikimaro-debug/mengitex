package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.SecuritySettings
import com.example.service.DetectedSimCard
import com.example.ui.DrawerDestination
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.securityLevelColor
import kotlin.math.roundToInt

/**
 * Clean Matte Right-Side Pop View Menu with smooth spring animations and crisp cards.
 */
@Composable
fun SecurityDrawerContent(
    settings: SecuritySettings,
    detectedSims: List<DetectedSimCard>,
    scheduledCount: Int,
    trashCount: Int,
    hiddenFilesCount: Int,
    totalMessagesCount: Int = 0,
    isDefaultSmsApp: Boolean = false,
    hasUpgradeAvailable: Boolean = false,
    latestUpgradeTag: String = "",
    onSecurityLevelChange: (Int) -> Unit,
    onNavigateDestination: (DrawerDestination) -> Unit,
    onClose: (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val targetLevelColor = securityLevelColor(settings.securityLevel, isDark)
    val levelAccent by animateColorAsState(
        targetValue = targetLevelColor,
        animationSpec = tween(260, easing = MengiStandardEasing),
        label = "drawer_level_accent"
    )

    val drawerSolidBg = MaterialTheme.colorScheme.background
    val drawerCardBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val drawerCardBorder = MaterialTheme.colorScheme.outlineVariant
    val drawerTitleColor = MaterialTheme.colorScheme.onSurface
    val drawerSubColor = MaterialTheme.colorScheme.onSurfaceVariant
    var securityLevelExpanded by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (securityLevelExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "drawer_sec_chevron"
    )

    val popShape = RoundedCornerShape(28.dp)
    Surface(
        modifier = Modifier
            .widthIn(min = 296.dp, max = 336.dp)
            .fillMaxWidth(0.88f)
            .testTag("right_pop_view_menu"),
        shape = popShape,
        color = drawerSolidBg,
        contentColor = drawerTitleColor,
        border = BorderStroke(1.dp, drawerCardBorder),
        tonalElevation = 0.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Matte Android Vision Brand Hero Card (Clean Non-Crowded Typography)
            val heroShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(heroShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = heroShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MengiTexLogoMark(
                        size = 42.dp,
                        cornerRadius = 13.dp,
                        showGlow = false,
                        modifier = Modifier.testTag("drawer_brand_logo")
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "MengiTex",
                            fontFamily = OutfitFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "v${com.example.BuildConfig.VERSION_NAME}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (detectedSims.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SimCard,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = detectedSims.joinToString(" • ") { it.displayName },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .testTag("right_pop_menu_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = s.btnClose,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Smooth Expandable Security Level Control Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = drawerCardBg,
                border = BorderStroke(0.85.dp, drawerCardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { securityLevelExpanded = !securityLevelExpanded }
                            .padding(vertical = 2.dp)
                            .testTag("drawer_security_level_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(levelAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = levelAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.drawerSecurityLevel,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.5.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = drawerTitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = s.levelTitle(settings.securityLevel),
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    color = levelAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = levelAccent.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${settings.securityLevel}/5",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 16.sp,
                                    color = levelAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = s.settingsMinimizedTapHint,
                                tint = drawerSubColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(chevronRotation)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = securityLevelExpanded,
                        enter = mengiExpandEnter(),
                        exit = mengiExpandExit()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (seg in 1..5) {
                                    val active = seg <= settings.securityLevel
                                    val segColor by animateColorAsState(
                                        targetValue = if (active) securityLevelColor(seg, isDark) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        animationSpec = tween(220, easing = MengiStandardEasing),
                                        label = "seg_color_$seg"
                                    )
                                    val segHeight by animateDpAsState(
                                        targetValue = if (active) 5.5.dp else 3.5.dp,
                                        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                                        label = "seg_height_$seg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(segHeight)
                                            .clip(RoundedCornerShape(50))
                                            .background(segColor)
                                    )
                                }
                            }

                            Slider(
                                value = settings.securityLevel.toFloat(),
                                onValueChange = { onSecurityLevelChange(it.roundToInt()) },
                                valueRange = 1f..5f,
                                steps = 3,
                                colors = SliderDefaults.colors(
                                    thumbColor = levelAccent,
                                    activeTrackColor = levelAccent,
                                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("drawer_security_level_slider")
                            )
                        }
                    }
                }
            }

            DrawerGroupCard(
                title = s.drawerSectionTools,
                cardBg = drawerCardBg,
                borderColor = drawerCardBorder
            ) {
                DrawerActionTile(
                    icon = Icons.Filled.EditNote,
                    title = s.drawerCompose,
                    subtitle = null,
                    badgeText = null,
                    accentColor = MaterialTheme.colorScheme.primary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_compose_button",
                    onClick = { onNavigateDestination(DrawerDestination.COMPOSE) }
                )
                DrawerSubtleDivider(borderColor = drawerCardBorder)
                DrawerActionTile(
                    icon = Icons.Filled.ScheduleSend,
                    title = s.drawerSchedule,
                    subtitle = null,
                    badgeText = if (scheduledCount > 0) scheduledCount.toString() else null,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_schedule_button",
                    onClick = { onNavigateDestination(DrawerDestination.SCHEDULE) }
                )
                DrawerSubtleDivider(borderColor = drawerCardBorder)
                DrawerActionTile(
                    icon = Icons.Filled.Description,
                    title = s.drawerTemplates,
                    subtitle = null,
                    badgeText = null,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_templates_button",
                    onClick = { onNavigateDestination(DrawerDestination.TEMPLATES) }
                )
                DrawerSubtleDivider(borderColor = drawerCardBorder)
                DrawerActionTile(
                    icon = Icons.Filled.BarChart,
                    title = s.drawerUsageDashboard,
                    subtitle = null,
                    badgeText = if (totalMessagesCount > 0) totalMessagesCount.toString() else null,
                    accentColor = MaterialTheme.colorScheme.primary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_usage_dashboard_button",
                    onClick = { onNavigateDestination(DrawerDestination.USAGE_DASHBOARD) }
                )
            }

            DrawerGroupCard(
                title = s.drawerSectionVault,
                cardBg = drawerCardBg,
                borderColor = drawerCardBorder
            ) {
                DrawerActionTile(
                    icon = Icons.Filled.DeleteOutline,
                    title = s.drawerTrash,
                    subtitle = null,
                    badgeText = if (trashCount > 0) trashCount.toString() else null,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_trash_button",
                    onClick = { onNavigateDestination(DrawerDestination.TRASH) }
                )
                DrawerSubtleDivider(borderColor = drawerCardBorder)
                DrawerActionTile(
                    icon = Icons.Filled.SystemUpdate,
                    title = s.drawerUpgrade,
                    subtitle = if (hasUpgradeAvailable && latestUpgradeTag.isNotBlank()) latestUpgradeTag else null,
                    badgeText = if (hasUpgradeAvailable) s.drawerUpgradeAvailableBadge else null,
                    accentColor = if (hasUpgradeAvailable) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_upgrade_button",
                    onClick = { onNavigateDestination(DrawerDestination.UPGRADE) }
                )
                DrawerSubtleDivider(borderColor = drawerCardBorder)
                DrawerActionTile(
                    icon = Icons.Filled.Settings,
                    title = s.drawerSettings,
                    subtitle = null,
                    badgeText = null,
                    accentColor = MaterialTheme.colorScheme.primary,
                    titleColor = drawerTitleColor,
                    subColor = drawerSubColor,
                    testTag = "drawer_settings_button",
                    onClick = { onNavigateDestination(DrawerDestination.SETTINGS) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DrawerSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = OutfitFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.75.sp,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun DrawerGroupCard(
    title: String,
    cardBg: Color,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DrawerSectionHeader(title)
        val groupShape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(groupShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(0.85.dp, MaterialTheme.colorScheme.outlineVariant, groupShape)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun DrawerSubtleDivider(borderColor: Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp, end = 14.dp),
        thickness = 0.7.dp,
        color = borderColor.copy(alpha = 0.75f)
    )
}

@Composable
private fun DrawerActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    badgeText: String?,
    accentColor: Color,
    titleColor: Color,
    subColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.5.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (badgeText != null) {
                Badge(
                    containerColor = accentColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = OutfitFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = subColor.copy(alpha = 0.80f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
