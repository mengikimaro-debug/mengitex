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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.MainTab
import com.example.ui.theme.SilkAmbientShadow
import com.example.ui.theme.SilkEmeraldDeep
import com.example.ui.theme.SilkEmeraldGlow
import com.example.ui.theme.SilkPorcelainCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Solaris Silk Fluid Motion Curves — buttery, effortless Apple/Behance spring physics.
 */
val MengiEmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
val MengiEmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
val MengiStandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

fun mengiExpandEnter(): EnterTransition =
    expandVertically(
        animationSpec = spring(
            dampingRatio = 0.86f,
            stiffness = Spring.StiffnessMediumLow
        )
    ) + fadeIn(animationSpec = tween(220, easing = MengiEmphasizedDecelerate))

fun mengiExpandExit(): ExitTransition =
    shrinkVertically(
        animationSpec = tween(190, easing = MengiEmphasizedAccelerate)
    ) + fadeOut(animationSpec = tween(140, easing = MengiEmphasizedAccelerate))

fun mengiPopScaleEnter(): EnterTransition =
    scaleIn(
        initialScale = 0.88f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium
        )
    ) + fadeIn(animationSpec = tween(180, easing = MengiEmphasizedDecelerate))

fun mengiPopScaleExit(): ExitTransition =
    scaleOut(
        targetScale = 0.88f,
        animationSpec = tween(140, easing = MengiEmphasizedAccelerate)
    ) + fadeOut(animationSpec = tween(120, easing = MengiEmphasizedAccelerate))

/**
 * Silky soft press-scale clickable modifier with native ripple.
 */
fun Modifier.premiumBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.968f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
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
 * Effortless silky upward glide + soft scale-in staggered entrance (zero harsh tilting).
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.965f) }
    val slideOffsetPx = with(LocalDensity.current) { 14.dp.toPx() }
    val translationAnim = remember { Animatable(slideOffsetPx) }

    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 6)) * 26L
        if (delayMs > 0L) delay(delayMs)
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(260, easing = MengiEmphasizedDecelerate)
            )
        }
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.84f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            translationAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
            translationY = translationAnim.value
        }
    ) {
        content()
    }
}

/**
 * Soft glowing circular live status dot with silky expanding halo.
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "silk_dot_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = MengiEmphasizedDecelerate),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_pulse_progress"
    )
    val haloScale = 1f + pulseProgress * 1.18f
    val haloAlpha = (1f - pulseProgress) * 0.42f

    Box(modifier = modifier.size(size * 2.1f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                    alpha = haloAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Smooth rolling vertical odometer counter.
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
                animationSpec = tween(240, easing = MengiEmphasizedDecelerate),
                initialOffsetY = { if (increasing) it / 2 else -it / 2 }
            ) + fadeIn(tween(180))) togetherWith
                (slideOutVertically(
                    animationSpec = tween(180, easing = MengiEmphasizedAccelerate),
                    targetOffsetY = { if (increasing) -it / 2 else it / 2 }
                ) + fadeOut(tween(130)))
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
                animationSpec = tween(110),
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
 * Clean solid matte surface capsule with solid primaryContainer sliding indicator pill
 * (zero gradients, zero glare, zero glow).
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .height(60.dp)
                .clip(dockShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, dockShape)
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
                        dampingRatio = 0.80f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "matte_nav_glide"
                )

                // Matte M3 Expressive active pill indicator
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
        animationSpec = tween(200, easing = MengiStandardEasing),
        label = "matte_nav_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 0.96f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "matte_nav_item_scale"
    )
    val iconLift by animateDpAsState(
        targetValue = if (selected) (-1).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "silk_nav_item_lift"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .premiumBounceClickable(pressedScale = 0.96f, onClick = onClick)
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
