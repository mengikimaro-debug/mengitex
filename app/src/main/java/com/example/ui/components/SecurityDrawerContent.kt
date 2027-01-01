package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.lerp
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
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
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
    val levelAccent = MaterialTheme.colorScheme.primary

    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val drawerSolidBg = colorScheme.background
    val drawerCardBg = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.72f)
    } else {
        lerp(colorScheme.surface, Color.White, 0.92f)
    }
    val drawerCardBorder = colorScheme.outlineVariant
    val drawerTitleColor = colorScheme.onSurface
    val drawerSubColor = colorScheme.onSurfaceVariant
    var securityLevelExpanded by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (securityLevelExpanded) 180f else 0f,
        animationSpec = MengiMotion.spatialFast(),
        label = "drawer_sec_chevron"
    )

    val popShape = RoundedCornerShape(28.dp)
    Surface(
        modifier = Modifier
            .widthIn(min = 290.dp, max = 330.dp)
            .fillMaxWidth(0.86f)
            .testTag("right_pop_view_menu"),
        shape = popShape,
        color = drawerSolidBg,
        contentColor = drawerTitleColor,
        border = BorderStroke(1.05.dp, luxuryVerticalRimBrush(highlighted = true)),
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 10.dp else 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Matte Android Vision Brand Hero Card (Clean Non-Crowded Typography)
            val heroShape = RoundedCornerShape(20.dp)
            Surface(
                shape = heroShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(0.95.dp, luxuryVerticalRimBrush(highlighted = true)),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .luxuryEntrance(index = 0, stepDelayMs = 14L, initialTranslationY = 12f, initialScale = 0.97f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                        if (detectedSims.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SimCard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = detectedSims.joinToString(" • ") { it.displayName },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("right_pop_menu_close_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, drawerCardBorder.copy(alpha = 0.65f)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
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
                }
            }

            // 2. Smooth Expandable Security Level Control Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .luxuryEntrance(index = 1, stepDelayMs = 14L, initialTranslationY = 12f, initialScale = 0.97f),
                shape = RoundedCornerShape(24.dp),
                color = drawerCardBg,
                border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = securityLevelExpanded)),
                tonalElevation = 0.dp,
                shadowElevation = if (isDark) 2.dp else 4.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .premiumBounceClickable(pressedScale = 0.985f) {
                                securityLevelExpanded = !securityLevelExpanded
                            }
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(0.75.dp, luxuryVerticalRimBrush(), CircleShape),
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
                                color = MaterialTheme.colorScheme.primaryContainer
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
                                    val segColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                    val segHeight by animateDpAsState(
                                        targetValue = if (active) 5.5.dp else 3.5.dp,
                                        animationSpec = MengiMotion.spatialBouncy(),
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
                borderColor = drawerCardBorder,
                entranceIndex = 2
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
                borderColor = drawerCardBorder,
                entranceIndex = 3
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

            // Featured Standalone Update Spotlight Card
            val updateAccent = if (hasUpgradeAvailable) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.primary
            }
            val updateOnAccent = if (hasUpgradeAvailable) {
                MaterialTheme.colorScheme.onTertiary
            } else {
                MaterialTheme.colorScheme.onPrimary
            }
            val cleanTag = latestUpgradeTag.trim().removePrefix("v").removePrefix("V")
            val autoUpdateLabel = when {
                hasUpgradeAvailable && cleanTag.isNotBlank() -> "v$cleanTag • ${s.drawerUpgradeAvailableBadge}"
                settings.githubAutoCheckUpdates && cleanTag.isNotBlank() -> "v$cleanTag • Auto"
                settings.githubAutoCheckUpdates -> "Auto-update"
                cleanTag.isNotBlank() -> "v$cleanTag"
                else -> s.drawerUpgrade
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = drawerCardBg,
                border = BorderStroke(
                    if (hasUpgradeAvailable) 1.15.dp else 1.dp,
                    luxuryVerticalRimBrush(highlighted = hasUpgradeAvailable, accent = updateAccent)
                ),
                tonalElevation = 0.dp,
                shadowElevation = if (isDark) 2.dp else 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .luxuryEntrance(index = 4, stepDelayMs = 14L, initialTranslationY = 12f, initialScale = 0.97f)
                    .clip(RoundedCornerShape(24.dp))
                    .premiumBounceClickable(pressedScale = 0.978f) {
                        onNavigateDestination(DrawerDestination.UPGRADE)
                    }
                    .testTag("drawer_upgrade_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UpgradeOrbitalCore(
                        accentColor = updateAccent,
                        isUpdateAvailable = hasUpgradeAvailable,
                        isBusy = false,
                        isCompleted = false,
                        progressFraction = 0f,
                        diameter = 42.dp,
                        showTicks = false,
                        showPercentText = false
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = s.drawerUpgrade,
                            fontFamily = OutfitFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = drawerTitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = autoUpdateLabel,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = drawerSubColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (hasUpgradeAvailable) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = updateAccent
                        ) {
                            Text(
                                text = s.drawerUpgradeAvailableBadge,
                                fontFamily = OutfitFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = updateOnAccent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = drawerSubColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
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
    entranceIndex: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .luxuryEntrance(index = entranceIndex, stepDelayMs = 14L, initialTranslationY = 12f, initialScale = 0.97f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DrawerSectionHeader(title)
        val isDark = LocalIsDarkTheme.current
        val groupShape = RoundedCornerShape(24.dp)
        Surface(
            shape = groupShape,
            color = cardBg,
            border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
            tonalElevation = 0.dp,
            shadowElevation = if (isDark) 2.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(groupShape)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun DrawerSubtleDivider(borderColor: Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 66.dp, end = 14.dp),
        thickness = 0.6.dp,
        color = borderColor.copy(alpha = 0.52f)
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
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .premiumBounceClickable(pressedScale = 0.978f, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f))
                    .border(0.75.dp, luxuryVerticalRimBrush(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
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
                    tint = subColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
