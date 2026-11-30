package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Smooth physics-driven matte launch splash reveal.
 * Clean spring emblem entrance, staggered wordmark glide, and silky cross-fade exit (zero glow, zero flicker).
 */
@Composable
fun MengiTexLaunchAnimationOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    sessionKey: Int = 1,
    isDarkOverride: Boolean? = null,
    taglineOverride: String? = null
) {
    val fallbackStrings = LocalAppStrings.current
    val tagline = taglineOverride ?: fallbackStrings.launchSplashTagline
    val bgColor = MaterialTheme.colorScheme.background
    val containerColor = MaterialTheme.colorScheme.primaryContainer
    val primary = MaterialTheme.colorScheme.primary
    val onBgColor = MaterialTheme.colorScheme.onBackground
    val subColor = MaterialTheme.colorScheme.onSurfaceVariant
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    val logoScale = remember(sessionKey) { Animatable(0.80f) }
    val logoAlpha = remember(sessionKey) { Animatable(0f) }
    val textProgress = remember(sessionKey) { Animatable(0f) }
    val barProgress = remember(sessionKey) { Animatable(0f) }
    val overlayAlpha = remember(sessionKey) { Animatable(1f) }
    val slideOffsetPx = with(LocalDensity.current) { 14.dp.toPx() }

    LaunchedEffect(sessionKey) {
        launch {
            logoAlpha.animateTo(1f, tween(200, easing = MengiEmphasizedDecelerate))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(70)
            textProgress.animateTo(1f, tween(260, easing = MengiEmphasizedDecelerate))
        }
        launch {
            delay(50)
            barProgress.animateTo(1f, tween(360, easing = MengiEmphasizedDecelerate))
        }

        delay(420)
        overlayAlpha.animateTo(0f, tween(220, easing = MengiEmphasizedAccelerate))
        onFinished()
    }

    val haloScaleValue = 0.88f + 0.12f * logoScale.value
    val titleOffsetY = (1f - textProgress.value) * slideOffsetPx

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = overlayAlpha.value
                val exitScale = 1f + (1f - overlayAlpha.value) * 0.035f
                scaleX = exitScale
                scaleY = exitScale
            }
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("launch_logo_animation_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier.size(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(134.dp)
                        .graphicsLayer {
                            scaleX = haloScaleValue
                            scaleY = haloScaleValue
                            alpha = logoAlpha.value
                        }
                        .clip(CircleShape)
                        .background(containerColor)
                        .border(1.dp, outlineColor.copy(alpha = 0.6f), CircleShape)
                )

                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .clip(RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    MengiTexLogoMark(
                        size = 96.dp,
                        cornerRadius = 26.dp,
                        showGlow = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "MengiTex",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                ),
                color = onBgColor,
                modifier = Modifier.graphicsLayer {
                    alpha = textProgress.value
                    translationY = titleOffsetY
                }
            )

            if (tagline.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = textProgress.value * 0.9f
                        translationY = titleOffsetY * 1.15f
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(trackColor)
                    .graphicsLayer { alpha = textProgress.value }
            ) {
                Box(
                    modifier = Modifier
                        .width((116f * barProgress.value).dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(primary)
                )
            }
        }
    }
}
