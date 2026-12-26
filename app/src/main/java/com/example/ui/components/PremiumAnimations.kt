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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.MainTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * MengiTex v23 Material 3 Expressive Fluid Motion Engine:
 * Interruptible spring physics for 60–120 FPS spatial slides, tactile presses, and organic reveals.
 */
val MengiEmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
val MengiEmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
val MengiStandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

object MengiMotion {
    const val SPATIAL_FAST_DAMPING = 0.80f
    const val SPATIAL_FAST_STIFFNESS = 560f
    const val SPATIAL_DEFAULT_DAMPING = 0.84f
    const val SPATIAL_DEFAULT_STIFFNESS = 380f
    const val SPATIAL_BOUNCY_DAMPING = 0.66f
    const val SPATIAL_BOUNCY_STIFFNESS = 440f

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

    fun intOffsetSpatialFast() = spring<IntOffset>(
        dampingRatio = SPATIAL_FAST_DAMPING,
        stiffness = SPATIAL_FAST_STIFFNESS
    )

    fun intOffsetSpatialDefault() = spring<IntOffset>(
        dampingRatio = SPATIAL_DEFAULT_DAMPING,
        stiffness = SPATIAL_DEFAULT_STIFFNESS
    )
}

fun mengiExpandEnter(): EnterTransition =
    expandVertically(
        animationSpec = MengiMotion.spatialDefault()
    ) + fadeIn(animationSpec = tween(200, easing = MengiEmphasizedDecelerate))

fun mengiExpandExit(): ExitTransition =
    shrinkVertically(
        animationSpec = tween(175, easing = MengiEmphasizedAccelerate)
    ) + fadeOut(animationSpec = tween(135, easing = MengiEmphasizedAccelerate))

fun mengiPopScaleEnter(): EnterTransition =
    scaleIn(
        initialScale = 0.88f,
        animationSpec = MengiMotion.spatialBouncy()
    ) + fadeIn(animationSpec = tween(170, easing = MengiEmphasizedDecelerate))

fun mengiPopScaleExit(): ExitTransition =
    scaleOut(
        targetScale = 0.90f,
        animationSpec = tween(135, easing = MengiEmphasizedAccelerate)
    ) + fadeOut(animationSpec = tween(115, easing = MengiEmphasizedAccelerate))

fun mengiModalSlideEnter(): EnterTransition =
    slideInVertically(
        animationSpec = MengiMotion.intOffsetSpatialFast(),
        initialOffsetY = { it / 6 }
    ) + fadeIn(animationSpec = tween(190, easing = MengiEmphasizedDecelerate))

fun mengiModalSlideExit(): ExitTransition =
    slideOutVertically(
        animationSpec = tween(160, easing = MengiEmphasizedAccelerate),
        targetOffsetY = { it / 7 }
    ) + fadeOut(animationSpec = tween(130, easing = MengiEmphasizedAccelerate))

/**
 * Silky soft press-scale clickable modifier with native ripple & interruptible spring rebound.
 */
fun Modifier.premiumBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.962f,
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
 * GPU-accelerated silky upward spring glide + fade entrance (capped stagger so deep lists stay instant).
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cappedIndex = index.coerceIn(0, 7)
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(22f) }

    LaunchedEffect(Unit) {
        if (cappedIndex > 0) {
            delay(cappedIndex * 24L)
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(180, easing = MengiEmphasizedDecelerate))
        }
        launch {
            offsetY.animateTo(0f, animationSpec = MengiMotion.spatialFast())
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offsetY.value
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
            ) + fadeIn(tween(170, easing = MengiEmphasizedDecelerate))) togetherWith
                (slideOutVertically(
                    animationSpec = tween(150, easing = MengiEmphasizedAccelerate),
                    targetOffsetY = { if (increasing) -it / 2 else it / 2 }
                ) + fadeOut(tween(120)))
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
 * Android Vision Material 3 Expressive Floating Matte Navigation Dock:
 * Solid matte surface capsule with interruptible spring-sliding primaryContainer indicator pill,
 * smooth tint morphing, and tactile spring icon pop.
 */
@Composable
fun PremiumBottomNavBar(
    selectedTab: MainTab,
    messagesLabel: String,
    contactsLabel: String,
    onSelectTab: (MainTab) -> Unit
) {
    val selectedIndex = if (selectedTab == MainTab.MESSAGES) 0 else 1
    val dockShape = RoundedCornerShape(28.dp)
    val pillShape = RoundedCornerShape(22.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = dockShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .height(60.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val segmentWidth = maxWidth / 2f
                val indicatorOffset by animateDpAsState(
                    targetValue = segmentWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.74f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "matte_nav_glide"
                )

                // Matte M3 Expressive active pill indicator with elastic spring slide
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(segmentWidth)
                        .fillMaxHeight()
                        .clip(pillShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SilkNavDockItem(
                        selected = selectedTab == MainTab.MESSAGES,
                        selectedIcon = Icons.Filled.Sms,
                        unselectedIcon = Icons.Outlined.Sms,
                        label = messagesLabel,
                        testTag = "nav_tab_messages",
                        onClick = { onSelectTab(MainTab.MESSAGES) },
                        modifier = Modifier.weight(1f)
                    )
                    SilkNavDockItem(
                        selected = selectedTab == MainTab.CONTACTS,
                        selectedIcon = Icons.Filled.Contacts,
                        unselectedIcon = Icons.Outlined.Contacts,
                        label = contactsLabel,
                        testTag = "nav_tab_contacts",
                        onClick = { onSelectTab(MainTab.CONTACTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200, easing = MengiEmphasizedDecelerate),
        label = "matte_nav_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.10f else 0.94f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "matte_nav_item_scale"
    )
    val iconLift by animateDpAsState(
        targetValue = if (selected) (-1.5).dp else 0.dp,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "silk_nav_item_lift"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .premiumBounceClickable(pressedScale = 0.95f, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier
                    .size(20.dp)
                    .offset(y = iconLift)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
