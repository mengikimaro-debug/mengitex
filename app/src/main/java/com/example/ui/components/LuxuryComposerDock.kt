package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.service.DetectedLinkSpan
import com.example.service.DetectedSimCard
import com.example.service.SmsLinkDetector
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily

val LUXURY_COMPOSER_HEIGHT = 58.dp
val LUXURY_COMPOSER_RADIUS = 29.dp
val LUXURY_ACTION_RADIUS = 21.dp

/**
 * Formats a concise, readable carrier name for the floating SIM selector rail.
 */
fun formatSimCarrierTag(sim: DetectedSimCard): String {
    val raw = sim.carrierName.ifBlank { sim.displayName }.trim()
    val cleaned = raw
        .replace(Regex("(?i)\\bsim\\s*\\d+\\b"), "")
        .replace(Regex("(?i)\\bt[\\s\\-]*mobile\\b"), "")
        .replace(Regex("[•\\-|]+"), " ")
        .replace(Regex("\\s{2,}"), " ")
        .trim()
    return if (cleaned.length > 11) cleaned.take(10).trimEnd() + "…" else cleaned
}

/**
 * Subtle vertical fade backdrop beneath the floating composer so scrolling messages
 * dissolve smoothly without a harsh flat horizontal seam.
 */
@Composable
fun Modifier.luxuryComposerBackdrop(baseColor: Color): Modifier = this.background(
    brush = Brush.verticalGradient(
        0.0f to baseColor.copy(alpha = 0f),
        0.28f to baseColor.copy(alpha = 0.86f),
        0.55f to baseColor,
        1.0f to baseColor
    )
)

/**
 * Sculpted floating dual-SIM selector rail placed cleanly above the input capsule.
 * Displays crisp SIM slot numbers alongside real carrier names with animated active pill state.
 */
@Composable
fun LuxuryFloatingSimRail(
    sims: List<DetectedSimCard>,
    activeSim: DetectedSimCard?,
    onSelectSim: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showSingleSimBadge: Boolean = false,
    expandEqually: Boolean = false
) {
    if (sims.isEmpty()) return
    if (sims.size == 1 && !showSingleSimBadge) return

    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val trackBg = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.72f)
    } else {
        lerp(colorScheme.surface, Color.White, 0.72f)
    }
    val trackBorder = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.78f else 0.85f)
    val railShape = RoundedCornerShape(50)
    val trackHeight = 36.dp

    Row(
        modifier = modifier
            .then(if (expandEqually) Modifier.fillMaxWidth() else Modifier)
            .drawBehind {
                val trackH = trackHeight.toPx()
                val topY = (size.height - trackH) / 2f
                val radius = CornerRadius(trackH / 2f, trackH / 2f)
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, topY),
                    size = androidx.compose.ui.geometry.Size(size.width, trackH),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = trackBorder,
                    topLeft = Offset(0f, topY),
                    size = androidx.compose.ui.geometry.Size(size.width, trackH),
                    cornerRadius = radius,
                    style = Stroke(width = 0.85.dp.toPx())
                )
            }
            .padding(horizontal = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (sims.size == 1) {
            val sim = sims.first()
            val carrier = formatSimCarrierTag(sim)
            Row(
                modifier = Modifier
                    .height(trackHeight)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SimCard,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (carrier.isNotEmpty()) "SIM ${sim.slotIndex} · $carrier" else "SIM ${sim.slotIndex}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.1.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            sims.take(2).forEachIndexed { idx, sim ->
                val selected = activeSim?.subscriptionId == sim.subscriptionId ||
                    (activeSim == null && idx == 0)
                val carrier = formatSimCarrierTag(sim)
                val pillBg by animateColorAsState(
                    targetValue = if (selected) colorScheme.primary else Color.Transparent,
                    animationSpec = tween(135, easing = MengiLuxuryDecelerate),
                    label = "sim_pill_bg_${sim.slotIndex}"
                )
                val pillScale by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.94f,
                    animationSpec = MengiMotion.spatialBouncy(),
                    label = "sim_pill_scale_${sim.slotIndex}"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurface.copy(alpha = 0.88f),
                    animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                    label = "sim_label_fg_${sim.slotIndex}"
                )
                val dotColor by animateColorAsState(
                    targetValue = when {
                        selected -> colorScheme.onPrimary
                        idx == 0 -> colorScheme.primary.copy(alpha = 0.72f)
                        else -> colorScheme.secondary.copy(alpha = 0.78f)
                    },
                    animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                    label = "sim_dot_${sim.slotIndex}"
                )
                val dotScale by animateFloatAsState(
                    targetValue = if (selected) 1.15f else 0.88f,
                    animationSpec = MengiMotion.spatialBouncy(),
                    label = "sim_dot_scale_${sim.slotIndex}"
                )
                val labelText = if (carrier.isNotEmpty()) {
                    "SIM ${sim.slotIndex} · $carrier"
                } else {
                    "SIM ${sim.slotIndex}"
                }

                Box(
                    modifier = Modifier
                        .then(if (expandEqually) Modifier.weight(1f) else Modifier)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            role = Role.RadioButton,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelectSim(sim.subscriptionId) }
                        )
                        .testTag("composer_sim_option_${sim.slotIndex}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .then(if (expandEqually) Modifier.fillMaxWidth() else Modifier)
                            .height(30.dp)
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .clip(railShape)
                            .background(pillBg)
                            .padding(horizontal = if (expandEqually) 8.dp else 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 6.dp else 5.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                    }
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.1.sp
                                ),
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating sculpted porcelain / obsidian input capsule with subtle focus-reactive bevel border.
 * Shares exact 58.dp minimum height with [LuxuryComposerActionButton] for a balanced matched pair.
 */
@Composable
fun LuxuryComposerCapsule(
    isFocused: Boolean,
    isSecretBurnArmed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(LUXURY_COMPOSER_RADIUS)

    val containerBg by animateColorAsState(
        targetValue = when {
            isSecretBurnArmed -> lerp(colorScheme.tertiaryContainer, colorScheme.surface, if (isDark) 0.35f else 0.45f)
            isDark -> lerp(colorScheme.surface, colorScheme.surfaceContainerLow, if (isFocused) 0.92f else 0.52f)
            else -> lerp(colorScheme.surface, Color.White, 0.92f)
        },
        animationSpec = tween(130),
        label = "luxury_capsule_bg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isSecretBurnArmed -> colorScheme.tertiary.copy(alpha = 0.72f)
            isFocused && isDark -> colorScheme.primary.copy(alpha = 0.58f)
            isFocused -> colorScheme.primary.copy(alpha = 0.42f)
            isDark -> colorScheme.outlineVariant.copy(alpha = 0.92f)
            else -> colorScheme.outlineVariant.copy(alpha = 0.85f)
        },
        animationSpec = tween(130),
        label = "luxury_capsule_border"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isSecretBurnArmed) 1.25.dp else 0.85.dp,
        animationSpec = MengiMotion.spatialFast(),
        label = "luxury_capsule_border_width"
    )

    Surface(
        shape = shape,
        color = containerBg,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isDark) 0.dp else if (isFocused) 7.dp else 4.dp,
        tonalElevation = 0.dp,
        modifier = modifier.heightIn(min = LUXURY_COMPOSER_HEIGHT)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}

/**
 * Concentric circular leading icon well inside [LuxuryComposerCapsule] (for Attach '+' or Schedule).
 * Preserves a full 48.dp touch target around a sleek 40.dp sculpted tonal circle.
 */
@Composable
fun LuxuryComposerLeadingOrb(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    enabled: Boolean = true,
    iconRotationDeg: Float = 0f,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.88f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "leading_orb_press_scale"
    )
    val activeIconScale by animateFloatAsState(
        targetValue = if (active) 1.1f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "leading_orb_active_scale"
    )

    val wellColor by animateColorAsState(
        targetValue = when {
            !enabled -> colorScheme.surfaceContainer.copy(alpha = 0.55f)
            active -> colorScheme.primaryContainer
            isDark -> colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
            else -> lerp(colorScheme.background, colorScheme.surfaceContainer, 0.36f)
        },
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "leading_orb_bg"
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            !enabled -> colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
            active -> colorScheme.onPrimaryContainer
            else -> colorScheme.onSurface
        },
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "leading_orb_tint"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(wellColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        rotationZ = iconRotationDeg
                        scaleX = activeIconScale
                        scaleY = activeIconScale
                    }
            )
        }
    }
}

enum class LuxuryActionMode {
    SEND_READY,
    SEND_DISABLED,
    VOICE_MIC,
    VOICE_RECORDING
}

/**
 * Signature 58.dp sculpted action jewel matching the exact height of [LuxuryComposerCapsule].
 * Features a diagonal metallic/porcelain gradient, crisp inner specular bevel, morphing icon,
 * pulsing live ring during voice dictation, and spring press rebound.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LuxuryComposerActionButton(
    mode: LuxuryActionMode,
    isSecretBurnArmed: Boolean,
    contentDescription: String,
    testTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "luxury_action_press"
    )

    val cornerRadius by animateDpAsState(
        targetValue = when (mode) {
            LuxuryActionMode.SEND_READY -> LUXURY_ACTION_RADIUS
            LuxuryActionMode.VOICE_RECORDING -> 19.dp
            else -> LUXURY_COMPOSER_RADIUS
        },
        animationSpec = MengiMotion.spatialFast(),
        label = "luxury_action_radius"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val isRecording = mode == LuxuryActionMode.VOICE_RECORDING
    val infiniteTransition = rememberInfiniteTransition(label = "record_halo")
    val haloPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "record_halo_phase"
    )

    val gradStart by animateColorAsState(
        targetValue = when (mode) {
            LuxuryActionMode.VOICE_RECORDING -> lerp(colorScheme.error, Color.White, if (isDark) 0.06f else 0.04f)
            LuxuryActionMode.SEND_READY -> when {
                isSecretBurnArmed -> lerp(colorScheme.tertiary, Color.White, if (isDark) 0.08f else 0.04f)
                isDark -> colorScheme.primary
                else -> colorScheme.primary
            }
            LuxuryActionMode.VOICE_MIC -> when {
                isDark -> lerp(colorScheme.surfaceContainerHigh, colorScheme.primary, 0.14f)
                else -> lerp(colorScheme.surfaceContainer, colorScheme.surface, 0.35f)
            }
            LuxuryActionMode.SEND_DISABLED -> when {
                isDark -> colorScheme.surfaceContainer
                else -> lerp(colorScheme.surfaceContainer, colorScheme.background, 0.35f)
            }
        },
        animationSpec = tween(135),
        label = "action_grad_start"
    )

    val gradEnd by animateColorAsState(
        targetValue = when (mode) {
            LuxuryActionMode.VOICE_RECORDING -> lerp(colorScheme.error, Color.Black, 0.24f)
            LuxuryActionMode.SEND_READY -> when {
                isSecretBurnArmed -> lerp(colorScheme.tertiary, Color.Black, 0.20f)
                isDark -> lerp(colorScheme.primary, colorScheme.primaryContainer, 0.30f)
                else -> lerp(colorScheme.primary, Color.Black, 0.22f)
            }
            LuxuryActionMode.VOICE_MIC -> when {
                isDark -> colorScheme.surfaceContainerLow
                else -> colorScheme.surfaceContainerHigh
            }
            LuxuryActionMode.SEND_DISABLED -> colorScheme.surfaceContainerLow
        },
        animationSpec = tween(135),
        label = "action_grad_end"
    )

    val borderBrushColor by animateColorAsState(
        targetValue = when (mode) {
            LuxuryActionMode.VOICE_RECORDING -> Color.White.copy(alpha = 0.42f)
            LuxuryActionMode.SEND_READY -> if (isDark) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.24f)
            LuxuryActionMode.VOICE_MIC -> if (isDark) colorScheme.primary.copy(alpha = 0.34f) else colorScheme.outlineVariant.copy(alpha = 0.9f)
            LuxuryActionMode.SEND_DISABLED -> colorScheme.outlineVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(125),
        label = "action_rim_color"
    )

    val iconTint by animateColorAsState(
        targetValue = when (mode) {
            LuxuryActionMode.VOICE_RECORDING -> colorScheme.onError
            LuxuryActionMode.SEND_READY -> if (isSecretBurnArmed) colorScheme.onTertiary else colorScheme.onPrimary
            LuxuryActionMode.VOICE_MIC -> if (isDark) colorScheme.primary else colorScheme.onSurface
            LuxuryActionMode.SEND_DISABLED -> colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
        },
        animationSpec = tween(125),
        label = "action_icon_tint"
    )

    Box(
        modifier = modifier
            .size(LUXURY_COMPOSER_HEIGHT)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .drawBehind {
                if (isRecording) {
                    val strokeWidth = (2.5.dp.toPx() + 3.dp.toPx() * haloPhase)
                    drawRoundRect(
                        color = gradStart.copy(alpha = 0.38f * (1f - haloPhase * 0.6f)),
                        topLeft = Offset(-strokeWidth * 0.6f, -strokeWidth * 0.6f),
                        size = androidx.compose.ui.geometry.Size(
                            size.width + strokeWidth * 1.2f,
                            size.height + strokeWidth * 1.2f
                        ),
                        cornerRadius = CornerRadius(
                            cornerRadius.toPx() + strokeWidth * 0.6f,
                            cornerRadius.toPx() + strokeWidth * 0.6f
                        ),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(gradStart, gradEnd),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .luxurySheenSweep(
                enabled = mode == LuxuryActionMode.SEND_READY,
                peakAlpha = if (isDark) 0.62f else 0.45f,
                cycleMillis = 3500,
                cornerRadius = cornerRadius,
                strokeWidth = 1.4.dp
            )
            .border(
                width = if (mode == LuxuryActionMode.SEND_READY) 1.dp else 0.85.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderBrushColor,
                        borderBrushColor.copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            )
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        enabled = true,
                        interactionSource = interactionSource,
                        indication = ripple(color = iconTint),
                        onClick = { if (enabled) onClick() },
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier.clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = ripple(color = iconTint),
                        onClick = onClick
                    )
                }
            )
            .semantics { this.contentDescription = contentDescription }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                val toSend = targetState == LuxuryActionMode.SEND_READY
                if (toSend) {
                    (scaleIn(initialScale = 0.70f, animationSpec = MengiMotion.spatialBouncy()) +
                        slideInHorizontally(animationSpec = MengiMotion.intOffsetSpatialFast(), initialOffsetX = { -it / 4 }) +
                        slideInVertically(animationSpec = MengiMotion.intOffsetSpatialFast(), initialOffsetY = { it / 4 }) +
                        fadeIn(tween(115))) togetherWith
                        (scaleOut(targetScale = 0.72f) + fadeOut(tween(85)))
                } else {
                    (scaleIn(initialScale = 0.75f, animationSpec = MengiMotion.spatialFast()) +
                        fadeIn(tween(110))) togetherWith
                        (scaleOut(targetScale = 0.75f) +
                            slideOutHorizontally(animationSpec = tween(90), targetOffsetX = { it / 4 }) +
                            slideOutVertically(animationSpec = tween(90), targetOffsetY = { -it / 4 }) +
                            fadeOut(tween(85)))
                }
            },
            label = "luxury_action_icon_morph"
        ) { currentMode ->
            val iconVec = when (currentMode) {
                LuxuryActionMode.VOICE_RECORDING -> Icons.Filled.Stop
                LuxuryActionMode.SEND_READY, LuxuryActionMode.SEND_DISABLED -> Icons.AutoMirrored.Filled.Send
                LuxuryActionMode.VOICE_MIC -> Icons.Filled.Mic
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = iconVec,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(if (currentMode == LuxuryActionMode.SEND_READY) 23.dp else 24.dp)
                        .graphicsLayer {
                            if (currentMode == LuxuryActionMode.SEND_READY) {
                                translationX = 1.5f
                            }
                        }
                )
            }
        }
    }
}

/**
 * Floating SIM 1 / SIM 2 line switcher popover anchored directly above the Send button
 * when the user long-presses to choose which line sends the SMS.
 */
@Composable
fun LuxurySimSwitchPopup(
    expanded: Boolean,
    sims: List<DetectedSimCard>,
    activeSim: DetectedSimCard?,
    isSw: Boolean,
    onSelectSim: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (!expanded) return

    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val offsetY = remember(density) { -with(density) { 68.dp.roundToPx() } }

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val popScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.86f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "sim_popup_scale"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(125, easing = MengiLuxuryDecelerate),
        label = "sim_popup_alpha"
    )

    val containerBg = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.85f)
    } else {
        lerp(colorScheme.surface, Color.White, 0.94f)
    }

    Popup(
        alignment = Alignment.BottomEnd,
        offset = IntOffset(x = 0, y = offsetY),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = containerBg,
            border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = false)),
            shadowElevation = if (isDark) 10.dp else 12.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .width(228.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(1f, 1f)
                    scaleX = popScale
                    scaleY = popScale
                    alpha = popAlpha
                    translationY = (1f - popAlpha) * 14f
                }
                .testTag("send_long_press_sim_popup")
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SimCard,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isSw) "Chagua Laini ya Kutuma" else "Select Sending Line",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (sims.isEmpty()) {
                    Text(
                        text = if (isSw) "Hakuna laini iliyotambuliwa" else "No SIM card detected",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                } else {
                    sims.forEachIndexed { idx, sim ->
                        val isSelected = activeSim?.subscriptionId == sim.subscriptionId ||
                            (activeSim == null && idx == 0)
                        val carrier = formatSimCarrierTag(sim)
                        val rowBg = if (isSelected) {
                            colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .luxuryEntrance(index = idx, stepDelayMs = 14L, initialTranslationY = 10f, initialScale = 0.96f)
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(rowBg)
                                .premiumBounceClickable(pressedScale = 0.97f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSim(sim.subscriptionId)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("send_sim_popup_option_${sim.slotIndex}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) colorScheme.primary
                                        else colorScheme.surfaceContainerHigh
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${sim.slotIndex}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = "SIM ${sim.slotIndex}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                    maxLines = 1
                                )
                                if (carrier.isNotEmpty()) {
                                    Text(
                                        text = carrier,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.2.sp
                                        ),
                                        color = if (isSelected) {
                                            colorScheme.onPrimaryContainer.copy(alpha = 0.92f)
                                        } else {
                                            colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = if (isSw) "Imechaguliwa" else "Selected",
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (sims.size == 1) {
                        Text(
                            text = if (isSw) "Laini 1 pekee inapatikana" else "Only 1 SIM detected",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Live VisualTransformation that highlights and underlines any recognized URL/web link
 * while the user is typing or pasting inside the SMS composer.
 */
class LinkHighlightVisualTransformation(
    private val linkColor: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val spans = SmsLinkDetector.extractLinkSpans(raw)
        if (spans.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val styled = buildAnnotatedString {
            append(raw)
            for (span in spans) {
                if (span.startIndex in 0 until raw.length && span.endIndex <= raw.length && span.startIndex < span.endIndex) {
                    addStyle(
                        style = SpanStyle(
                            color = linkColor,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        start = span.startIndex,
                        end = span.endIndex
                    )
                }
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

/**
 * Compact sculpted indicator chip shown above the composer capsule whenever the outgoing draft
 * contains one or more recognized URLs, confirming to the sender that it is recognized as a link.
 */
@Composable
fun ComposerDetectedLinkBanner(
    links: List<DetectedLinkSpan>,
    isSw: Boolean,
    onOpenLink: (DetectedLinkSpan) -> Unit,
    onCopyLink: (DetectedLinkSpan) -> Unit,
    modifier: Modifier = Modifier
) {
    val first = links.firstOrNull() ?: return
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val pillBg = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.85f)
    } else {
        lerp(colorScheme.surface, Color.White, 0.92f)
    }
    val borderColor = colorScheme.primary.copy(alpha = if (isDark) 0.42f else 0.34f)
    val badgeLabel = if (links.size > 1) {
        if (isSw) "Link ${links.size} zimetambuliwa" else "${links.size} links detected"
    } else {
        if (isSw) "Link imetambuliwa" else "Link detected"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = pillBg,
        border = BorderStroke(0.9.dp, borderColor),
        shadowElevation = if (isDark) 0.dp else 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("composer_detected_link_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = colorScheme.primary,
                    maxLines = 1
                )
                Text(
                    text = first.hostLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onCopyLink(first) }
                    .testTag("composer_link_copy_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = if (isSw) "Nakili Link" else "Copy link",
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onOpenLink(first) }
                    .testTag("composer_link_open_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = if (isSw) "Fungua Link" else "Open link",
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

