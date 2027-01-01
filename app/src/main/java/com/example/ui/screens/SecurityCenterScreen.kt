package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentPasteOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.security.LauncherIconMode
import com.example.security.SecuritySettings
import com.example.security.VaultFolderStats
import com.example.service.DetectedSimCard
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.MengiMotion
import com.example.ui.components.NextGenGlassSurface
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.matteSwitchColors
import kotlin.math.roundToInt

@Composable
fun SecurityCenterScreen(
    settings: SecuritySettings,
    detectedSims: List<DetectedSimCard>,
    simStateSummary: String,
    vaultStats: VaultFolderStats,
    isCallScreeningRoleHeld: Boolean,
    trashCount: Int,
    onBack: () -> Unit,
    onSecurityLevelChange: (Int) -> Unit,
    onSilentUnknownSmsChange: (Boolean) -> Unit,
    onAutoBlockAdsChange: (Boolean) -> Unit = {},
    onAutoSweepAdsNow: () -> Unit = {},
    onBlockUnknownCallsChange: (Boolean) -> Unit,
    onRequestCallScreeningRole: () -> Unit,
    onAutoDeleteSecretChange: (Boolean) -> Unit,
    onBlockScreenshotsChange: (Boolean) -> Unit,
    onPrivacyCurtainChange: (Boolean) -> Unit,
    onClipboardAutoClearChange: (Boolean) -> Unit,
    onRefreshSims: () -> Unit,
    onOpenIconStealthDialog: () -> Unit,
    onOpenHiddenLogs: () -> Unit,
    onOpenTrash: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = LocalAppStrings.current
    val successGreen = MaterialTheme.colorScheme.primary

    var fortressExpanded by remember { mutableStateOf(true) }
    var stealthExpanded by remember { mutableStateOf(!isCallScreeningRoleHeld) }
    var simExpanded by remember { mutableStateOf(false) }
    var vaultExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(isCallScreeningRoleHeld) {
        if (isCallScreeningRoleHeld) stealthExpanded = false
    }

    val fortressEnabledCount = listOf(
        settings.blockScreenshotsAndRecents,
        settings.privacyCurtainOnSwitch,
        settings.clipboardAutoClearEnabled
    ).count { it }

    val levelColor = MaterialTheme.colorScheme.primary

    val fortressScore = remember(settings) {
        var score = 25 // AES-256-GCM hardware vault always active
        if (settings.privacyCurtainOnSwitch) score += 18
        if (settings.silentUnknownSms) score += 15
        if (settings.blockUnknownCalls) score += 15
        if (settings.autoDeleteSecretAfterRead) score += 11
        if (settings.clipboardAutoClearEnabled) score += 8
        if (settings.blockScreenshotsAndRecents) score += 8
        score.coerceIn(0, 100)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = fortressScore / 100f,
        animationSpec = tween(220, easing = MengiLuxuryDecelerate),
        label = "fortress_score_progress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        com.example.ui.components.OneUi85SubScreenHeader(
            title = s.securityTitle,
            subtitle = null,
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            backContentDescription = s.cdBack,
            backTestTag = "security_back_button",
            onBack = onBack,
            trailingContent = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(0.75.dp, luxuryVerticalRimBrush(highlighted = true))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        PulsingStatusDot(color = levelColor, size = 6.dp)
                        Text(
                            text = "$fortressScore%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Live Fortress Score & Master Security Level 1-5 Color-Coded Selector
                item {
                    StaggeredEntrance(index = 0) {
                    NextGenGlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(0.85.dp, luxuryVerticalRimBrush(highlighted = true), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = levelColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = s.fortressScoreTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.levelTitle(settings.securityLevel),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = levelColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                text = "$fortressScore%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = levelColor
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = levelColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Slider(
                            value = settings.securityLevel.toFloat(),
                            onValueChange = { onSecurityLevelChange(it.roundToInt()) },
                            valueRange = 1f..5f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = levelColor,
                                activeTrackColor = levelColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("security_center_level_slider")
                        )

                        if (settings.securityLevel < 5) {
                            Button(
                                onClick = { onSecurityLevelChange(5) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("activate_max_fortress_button")
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.fortressMaxBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                }
            }

            // 2. Ultra-Strong Fortress Hardware & Intruder Defenses (Minimizable)
            item {
                StaggeredEntrance(index = 1) {
                SecurityCard(
                    title = s.fortressCardTitle,
                    subtitle = s.fortressCardSub,
                    icon = Icons.Filled.Security,
                    accentColor = MaterialTheme.colorScheme.primary,
                    expanded = fortressExpanded,
                    onToggleExpand = { fortressExpanded = !fortressExpanded },
                    statusBadge = "$fortressEnabledCount/3",
                    statusBadgeColor = if (fortressEnabledCount >= 2) successGreen else MaterialTheme.colorScheme.primary
                ) {
                    SecurityToggleRow(
                        icon = Icons.Filled.Screenshot,
                        title = s.toggleBlockScreenshotsTitle,
                        subtitle = s.toggleBlockScreenshotsSub,
                        checked = settings.blockScreenshotsAndRecents,
                        onCheckedChange = onBlockScreenshotsChange,
                        testTag = "toggle_block_screenshots"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    SecurityToggleRow(
                        icon = Icons.Filled.VisibilityOff,
                        title = s.togglePrivacyCurtainTitle,
                        subtitle = s.togglePrivacyCurtainSub,
                        checked = settings.privacyCurtainOnSwitch,
                        onCheckedChange = onPrivacyCurtainChange,
                        testTag = "toggle_privacy_curtain"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    SecurityToggleRow(
                        icon = Icons.Filled.ContentPasteOff,
                        title = s.toggleClipboardClearTitle,
                        subtitle = s.toggleClipboardClearSub,
                        checked = settings.clipboardAutoClearEnabled,
                        onCheckedChange = onClipboardAutoClearChange,
                        testTag = "toggle_clipboard_auto_clear"
                    )
                }
                }
            }

            // 3. Stealth Unknown SMS & Call Blocker (Auto-minimizes when Call Shield active)
            item {
                StaggeredEntrance(index = 2) {
                SecurityCard(
                    title = s.stealthCardTitle,
                    subtitle = s.stealthCardSub,
                    icon = Icons.Filled.NotificationsOff,
                    accentColor = if (isCallScreeningRoleHeld) successGreen else MaterialTheme.colorScheme.primary,
                    expanded = stealthExpanded,
                    onToggleExpand = { stealthExpanded = !stealthExpanded },
                    statusBadge = if (isCallScreeningRoleHeld) s.settingsActiveShort else s.settingsRoleActivate,
                    statusBadgeColor = if (isCallScreeningRoleHeld) successGreen else MaterialTheme.colorScheme.tertiary
                ) {
                    SecurityToggleRow(
                        icon = Icons.Filled.Block,
                        title = s.adBlockerToggleTitle,
                        subtitle = s.adBlockerToggleSub,
                        checked = settings.autoBlockAdsEnabled,
                        onCheckedChange = onAutoBlockAdsChange,
                        testTag = "security_toggle_auto_block_ads"
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    FilledTonalButton(
                        onClick = onAutoSweepAdsNow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("security_sweep_ads_button")
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.adBlockerSweepBtn)
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    )

                    SecurityToggleRow(
                        icon = Icons.Filled.NotificationsOff,
                        title = s.toggleSilentSmsTitle,
                        subtitle = s.toggleSilentSmsSub,
                        checked = settings.silentUnknownSms,
                        onCheckedChange = onSilentUnknownSmsChange,
                        testTag = "toggle_silent_unknown_sms"
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    )

                    SecurityToggleRow(
                        icon = Icons.Filled.CallEnd,
                        title = s.toggleBlockCallsTitle,
                        subtitle = s.toggleBlockCallsSub,
                        checked = settings.blockUnknownCalls,
                        onCheckedChange = onBlockUnknownCallsChange,
                        testTag = "toggle_block_unknown_calls"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isCallScreeningRoleHeld) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = successGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = s.callRoleActiveTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.callRoleInactiveTitle,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    if (s.callRoleInactiveSub.isNotBlank()) {
                                        Text(
                                            text = s.callRoleInactiveSub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onRequestCallScreeningRole,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("enable_call_screening_role_button")
                                ) {
                                    Text(s.btnEnable)
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    )

                    SecurityToggleRow(
                        icon = Icons.Filled.LocalFireDepartment,
                        title = s.toggleAutoBurnTitle,
                        subtitle = s.toggleAutoBurnSub,
                        checked = settings.autoDeleteSecretAfterRead,
                        onCheckedChange = onAutoDeleteSecretChange,
                        testTag = "toggle_auto_delete_secret"
                    )
                }
                }
            }

            // 4. SIM Card Detection (Minimized by default)
            item {
                StaggeredEntrance(index = 3) {
                SecurityCard(
                    title = s.simCardTitle,
                    subtitle = simStateSummary,
                    icon = Icons.Filled.SimCard,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    expanded = simExpanded,
                    onToggleExpand = { simExpanded = !simExpanded },
                    statusBadge = if (detectedSims.isEmpty()) "0 SIM" else "${detectedSims.size} SIM",
                    statusBadgeColor = MaterialTheme.colorScheme.secondary,
                    trailingAction = {
                        if (simExpanded) {
                            IconButton(onClick = onRefreshSims) {
                                Icon(Icons.Filled.Refresh, contentDescription = s.simCardTitle, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                ) {
                    if (detectedSims.isEmpty()) {
                        Text(
                            text = s.simNoneFound,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            detectedSims.forEach { sim ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "SIM ${sim.slotIndex} • ${sim.carrierName}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            val simSubDetail = listOf(sim.countryIso, sim.numberHint)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • ")
                                            if (simSubDetail.isNotBlank()) {
                                                Text(
                                                    text = simSubDetail,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = s.simActiveBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }

            // 6. AES-256 Encryption, Hidden Folder, Trash, Stealth Icon (Minimized by default)
            item {
                StaggeredEntrance(index = 4) {
                SecurityCard(
                    title = s.vaultSummaryTitle,
                    subtitle = s.vaultSummarySub(vaultStats.totalEncryptedFiles),
                    icon = Icons.Filled.EnhancedEncryption,
                    accentColor = MaterialTheme.colorScheme.primary,
                    expanded = vaultExpanded,
                    onToggleExpand = { vaultExpanded = !vaultExpanded },
                    statusBadge = null,
                    statusBadgeColor = successGreen
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenHiddenLogs,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("security_open_hidden_logs_button")
                        ) {
                            Icon(Icons.Filled.FolderOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.btnHiddenFolderShort)
                        }
                        FilledTonalButton(
                            onClick = onOpenTrash,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("security_open_trash_button")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.btnTrashCount(trashCount))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FilledTonalButton(
                        onClick = onOpenIconStealthDialog,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("security_icon_stealth_button")
                    ) {
                        Icon(Icons.Filled.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            when (settings.launcherIconMode) {
                                LauncherIconMode.VISIBLE -> s.iconVisibleLabel
                                LauncherIconMode.DISGUISE_CALC -> s.iconDisguiseLabel
                                LauncherIconMode.HIDDEN -> s.iconHiddenLabel
                            }
                        )
                    }
                }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
        }
    }
}

@Composable
private fun SecurityCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null,
    statusBadge: String? = null,
    statusBadgeColor: Color = accentColor,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardShape = RoundedCornerShape(26.dp)
    NextGenGlassSurface(
        shape = cardShape,
        highlighted = expanded,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .then(
                        if (onToggleExpand != null) {
                            Modifier.premiumBounceClickable(pressedScale = 0.985f, onClick = onToggleExpand)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 15.dp, vertical = if (expanded) 14.dp else 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (expanded) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow
                        )
                        .border(0.75.dp, luxuryVerticalRimBrush(highlighted = expanded), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!expanded && !statusBadge.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, luxuryVerticalRimBrush())
                    ) {
                        Text(
                            text = statusBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusBadgeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
                trailingAction?.invoke()
                if (onToggleExpand != null) {
                    val secChevronRot by animateFloatAsState(
                        targetValue = if (expanded) 180f else 0f,
                        animationSpec = MengiMotion.spatialFast(),
                        label = "sec_card_chevron"
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = secChevronRot }
                    )
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = com.example.ui.components.mengiExpandEnter(),
                exit = com.example.ui.components.mengiExpandExit()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 15.dp, end = 15.dp, bottom = 15.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 12.dp),
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
                    )
                    content()
                }
            }
        }
    }
}

@Composable
private fun SecurityToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .premiumBounceClickable(pressedScale = 0.985f) { onCheckedChange(!checked) }
            .heightIn(min = 56.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (checked) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow
                )
                .border(0.75.dp, luxuryVerticalRimBrush(highlighted = checked), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = matteSwitchColors(),
            modifier = Modifier.testTag(testTag)
        )
    }
}
