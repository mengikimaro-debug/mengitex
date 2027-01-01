package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainTab
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * MengiTex v23 Material 3 Expressive Fluid Motion Engine:
 * Interruptible spring physics for 60–120 FPS spatial slides, tactile presses, and organic reveals.
 */
val MengiEmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
val MengiEmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
val MengiStandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
val MengiLuxuryDecelerate = CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)
val MengiLuxuryAccelerate = CubicBezierEasing(0.4f, 0.0f, 0.84f, 0.0f)

object MengiMotion {
    const val SPATIAL_FAST_DAMPING = 0.80f
    const val SPATIAL_FAST_STIFFNESS = 780f
    const val SPATIAL_DEFAULT_DAMPING = 0.84f
    const val SPATIAL_DEFAULT_STIFFNESS = 560f
    const val SPATIAL_BOUNCY_DAMPING = 0.70f
    const val SPATIAL_BOUNCY_STIFFNESS = 680f
    const val SPATIAL_SILK_DAMPING = 0.86f
    const val SPATIAL_SILK_STIFFNESS = 520f

    fun <T> spatialFast() = spring<T>(
        dampingRatio = SPATIAL_FAST_DAMPING,
        stiffness = SPATIAL_FAST_STIFFNESS
    )

    fun <T> spatialDefault() = spring<T>(
        dampingRatio = SPATIAL_DEFAULT_DAMPING,
        stiffness = SPATIAL_DEFAULT_STIFFNESS
    )

    fun <T> spatialBouncy() = spring<T>(
        dampingRatio = SPATIAL_BOUNCY_DAMPING,
        stiffness = SPATIAL_BOUNCY_STIFFNESS
    )

    fun <T> spatialSilk() = spring<T>(
        dampingRatio = SPATIAL_SILK_DAMPING,
        stiffness = SPATIAL_SILK_STIFFNESS
    )

    fun intOffsetSpatialFast() = spring<IntOffset>(
        dampingRatio = SPATIAL_FAST_DAMPING,
        stiffness = SPATIAL_FAST_STIFFNESS
    )

    fun intOffsetSpatialDefault() = spring<IntOffset>(
        dampingRatio = SPATIAL_DEFAULT_DAMPING,
        stiffness = SPATIAL_DEFAULT_STIFFNESS
    )

    fun intOffsetSpatialSilk() = spring<IntOffset>(
        dampingRatio = SPATIAL_SILK_DAMPING,
        stiffness = SPATIAL_SILK_STIFFNESS
    )
}

fun mengiExpandEnter(): EnterTransition =
    expandVertically(
        animationSpec = MengiMotion.spatialFast()
    ) + fadeIn(animationSpec = tween(135, easing = MengiLuxuryDecelerate))

fun mengiExpandExit(): ExitTransition =
    shrinkVertically(
        animationSpec = tween(115, easing = MengiLuxuryAccelerate)
    ) + fadeOut(animationSpec = tween(95, easing = MengiLuxuryAccelerate))

fun mengiPopScaleEnter(): EnterTransition =
    scaleIn(
        initialScale = 0.92f,
        animationSpec = MengiMotion.spatialBouncy()
    ) + fadeIn(animationSpec = tween(130, easing = MengiLuxuryDecelerate))

fun mengiPopScaleExit(): ExitTransition =
    scaleOut(
        targetScale = 0.94f,
        animationSpec = tween(105, easing = MengiLuxuryAccelerate)
    ) + fadeOut(animationSpec = tween(90, easing = MengiLuxuryAccelerate))

fun mengiModalSlideEnter(): EnterTransition =
    slideInVertically(
        animationSpec = MengiMotion.intOffsetSpatialFast(),
        initialOffsetY = { it / 8 }
    ) + fadeIn(animationSpec = tween(145, easing = MengiLuxuryDecelerate))

fun mengiModalSlideExit(): ExitTransition =
    slideOutVertically(
        animationSpec = tween(115, easing = MengiLuxuryAccelerate),
        targetOffsetY = { it / 9 }
    ) + fadeOut(animationSpec = tween(95, easing = MengiLuxuryAccelerate))

/**
 * Subtle edge-only metallic rim glint that glides smoothly along a button's border stroke.
 * Never paints over foreground text or icons, keeping every font razor-sharp in both themes.
 */
fun Modifier.luxurySheenSweep(
    enabled: Boolean = true,
    sheenColor: Color = Color.White,
    peakAlpha: Float = 0.55f,
    cycleMillis: Int = 3400,
    cornerRadius: Dp = 21.dp,
    strokeWidth: Dp = 1.4.dp
): Modifier = composed {
    if (!enabled) return@composed this
    val infiniteTransition = rememberInfiniteTransition(label = "luxury_sheen_sweep")
    val progress by infiniteTransition.animateFloat(
        initialValue = -0.55f,
        targetValue = 2.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMillis, easing = CubicBezierEasing(0.22f, 0.0f, 0.20f, 1.0f)),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )
    this.drawWithContent {
        drawContent()
        if (progress in -0.5f..1.5f) {
            val w = size.width
            val h = size.height
            val startX = w * progress
            val bandWidth = (w * 0.36f).coerceAtLeast(20f)
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val rPx = (cornerRadius.toPx() - inset).coerceAtLeast(0f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        sheenColor.copy(alpha = peakAlpha * 0.4f),
                        sheenColor.copy(alpha = peakAlpha),
                        sheenColor.copy(alpha = peakAlpha * 0.4f),
                        Color.Transparent
                    ),
                    start = Offset(startX - bandWidth, 0f),
                    end = Offset(startX + bandWidth * 0.65f, h)
                ),
                topLeft = Offset(inset, inset),
                size = Size((w - strokePx).coerceAtLeast(0f), (h - strokePx).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(rPx, rPx),
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Editorial GPU-composited entrance (velvet vertical glide + subtle scale + alpha fade).
 * Caps stagger delay so long lists and drawers remain crisp and immediate.
 */
fun Modifier.luxuryEntrance(
    index: Int,
    stepDelayMs: Long = 14L,
    initialTranslationY: Float = 16f,
    initialScale: Float = 0.97f
): Modifier = composed {
    val cappedIndex = index.coerceIn(0, 5)
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(initialTranslationY) }
    val scale = remember { Animatable(initialScale) }

    LaunchedEffect(Unit) {
        if (cappedIndex > 0) {
            delay(cappedIndex * stepDelayMs)
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(145, easing = MengiLuxuryDecelerate))
        }
        launch {
            offsetY.animateTo(0f, animationSpec = MengiMotion.spatialFast())
        }
        launch {
            scale.animateTo(1f, animationSpec = MengiMotion.spatialFast())
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        translationY = offsetY.value
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * Silky fast press-scale clickable modifier with native ripple & interruptible spring rebound.
 */
fun Modifier.premiumBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.966f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "silk_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Fast press-scale combinedClickable modifier supporting both tap and long-press with spring rebound.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.premiumCombinedBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.976f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "silk_combined_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onLongClick = onLongClick,
            onClick = onClick
        )
}

/**
 * GPU-accelerated fast upward spring glide + fade entrance (tight stagger so lists snap in cleanly).
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cappedIndex = index.coerceIn(0, 5)
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(16f) }
    val scale = remember { Animatable(0.976f) }

    LaunchedEffect(Unit) {
        if (cappedIndex > 0) {
            delay(cappedIndex * 12L)
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(140, easing = MengiLuxuryDecelerate))
        }
        launch {
            offsetY.animateTo(0f, animationSpec = MengiMotion.spatialFast())
        }
        launch {
            scale.animateTo(1f, animationSpec = MengiMotion.spatialFast())
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offsetY.value
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        content()
    }
}

/**
 * Solid circular live status dot with crisp GPU-accelerated breathing rhythm (100% opaque, zero muddy halo).
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status_dot_breath")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "status_dot_scale"
    )
    Box(modifier = modifier.size(size * 1.5f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Smooth spring-driven rolling vertical odometer counter.
 */
@Composable
fun AnimatedStatNumber(
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            val increasing = targetState >= initialState
            (slideInVertically(
                animationSpec = MengiMotion.intOffsetSpatialFast(),
                initialOffsetY = { if (increasing) it / 2 else -it / 2 }
            ) + fadeIn(tween(115, easing = MengiEmphasizedDecelerate))) togetherWith
                (slideOutVertically(
                    animationSpec = tween(95, easing = MengiEmphasizedAccelerate),
                    targetOffsetY = { if (increasing) -it / 2 else it / 2 }
                ) + fadeOut(tween(80)))
        },
        modifier = modifier,
        label = "animated_stat_number"
    ) { target ->
        Text(
            text = target.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Smooth organic voice dictation waveform visualizer.
 */
@Composable
fun VoiceWaveformVisualizer(
    rmsLevel: Float,
    color: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 7
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val clampedRms = rmsLevel.coerceIn(0f, 10f) / 10f

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val wave = kotlin.math.sin(phase + i * 0.9f).toFloat() * 0.5f + 0.5f
            val centerWeight = 1f - (kotlin.math.abs(i - (barCount - 1) / 2f) / ((barCount + 1) / 2f)) * 0.45f
            val targetHeight = (6f + (16f * (0.28f + clampedRms * 0.72f) * wave * centerWeight)).dp
            val animatedHeight by animateDpAsState(
                targetValue = targetHeight,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessHigh),
                label = "wave_bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(animatedHeight)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Clean edge-to-edge matte Material 3 / One UI navigation bar anchored directly inside
 * Scaffold.bottomBar. Extends seamlessly behind system gesture/nav buttons with generous
 * vertical breathing room and borderless tonal indicator pills tailored for Jet Dark Blue
 * and Jet Smoke off-white palettes.
 */
@Composable
fun PremiumBottomNavBar(
    selectedTab: MainTab,
    messagesLabel: String,
    contactsLabel: String,
    onSelectTab: (MainTab) -> Unit
) {
    val isDark = LocalIsDarkTheme.current

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = if (isDark) 0.55f else 0.72f
                )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .height(72.dp)
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                SilkNavDockItem(
                    selected = selectedTab == MainTab.MESSAGES,
                    selectedIcon = Icons.Filled.Sms,
                    unselectedIcon = Icons.Outlined.Sms,
                    label = messagesLabel,
                    testTag = "nav_tab_messages",
                    isDark = isDark,
                    onClick = { onSelectTab(MainTab.MESSAGES) },
                    modifier = Modifier.weight(1f)
                )
                SilkNavDockItem(
                    selected = selectedTab == MainTab.CONTACTS,
                    selectedIcon = Icons.Filled.Contacts,
                    unselectedIcon = Icons.Outlined.Contacts,
                    label = contactsLabel,
                    testTag = "nav_tab_contacts",
                    isDark = isDark,
                    onClick = { onSelectTab(MainTab.CONTACTS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SilkNavDockItem(
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    testTag: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePillTarget = if (isDark) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
    }
    val activeIconTarget = if (isDark) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }
    val activeLabelTarget = if (isDark) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.primary
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "nav_item_press_scale"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) activeIconTarget else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "nav_icon_color"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) activeLabelTarget else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "nav_label_color"
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected) activePillTarget else Color.Transparent,
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "nav_pill_color"
    )
    val pillScaleX by animateFloatAsState(
        targetValue = if (selected) 1f else 0.55f,
        animationSpec = MengiMotion.spatialFast(),
        label = "nav_pill_scale"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 0.96f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "nav_icon_scale"
    )
    val iconLiftY by animateFloatAsState(
        targetValue = if (selected) -1.6f else 0f,
        animationSpec = MengiMotion.spatialFast(),
        label = "nav_icon_lift"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(32.dp)
                    .graphicsLayer {
                        scaleX = pillScaleX
                        alpha = if (selected) 1f else 0f
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(pillColor)
            )
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                        translationY = iconLiftY
                    }
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = OutfitFontFamily,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.1.sp
            ),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
