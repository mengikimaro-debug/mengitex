package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean, serene flagship-OS style update emblem (inspired by Pixel / iOS Software Update).
 * Smooth sculpted squircle icon with optional subtle circular progress ring during active updates.
 */
@Composable
fun UpgradeOrbitalCore(
    accentColor: Color,
    isUpdateAvailable: Boolean,
    isBusy: Boolean,
    isCompleted: Boolean,
    progressFraction: Float,
    modifier: Modifier = Modifier,
    diameter: Dp = 76.dp,
    showTicks: Boolean = false,
    showPercentText: Boolean = true
) {
    val clampedProgress = progressFraction.coerceIn(0f, 1f)
    val cornerRadius = (diameter * 0.30f).coerceIn(12.dp, 26.dp)
    val iconSize = (diameter * 0.44f).coerceIn(20.dp, 36.dp)
    val onAccent = if (isUpdateAvailable) {
        MaterialTheme.colorScheme.onTertiary
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    val squircleBrush = Brush.verticalGradient(
        colors = listOf(
            accentColor,
            accentColor.copy(alpha = 0.80f)
        )
    )

    Box(
        modifier = modifier
            .size(diameter)
            .clip(RoundedCornerShape(cornerRadius))
            .background(squircleBrush),
        contentAlignment = Alignment.Center
    ) {
        if (isBusy) {
            if (showPercentText && clampedProgress > 0.01f) {
                CircularProgressIndicator(
                    progress = { clampedProgress },
                    modifier = Modifier.size(diameter * 0.72f),
                    color = onAccent,
                    trackColor = onAccent.copy(alpha = 0.22f),
                    strokeWidth = 3.5.dp,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${(clampedProgress * 100).toInt()}%",
                    fontSize = (diameter.value * 0.19f).coerceIn(10f, 15f).sp,
                    fontWeight = FontWeight.Bold,
                    color = onAccent,
                    maxLines = 1
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(diameter * 0.42f),
                    color = onAccent,
                    strokeWidth = 3.dp,
                    strokeCap = StrokeCap.Round
                )
            }
        } else {
            Icon(
                imageVector = when {
                    isCompleted -> Icons.Filled.Check
                    isUpdateAvailable -> Icons.Filled.SystemUpdate
                    else -> Icons.Filled.Verified
                },
                contentDescription = null,
                tint = onAccent,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Minimal hairline divider kept for clean compatibility with update surfaces.
 */
@Composable
fun PerforatedConsoleDivider(
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawLine(
            color = color.copy(alpha = 0.5f),
            start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
            strokeWidth = 1f
        )
    }
}

@Composable
fun BlueprintCornerTicksOverlay(
    color: Color,
    modifier: Modifier = Modifier,
    tickLength: Dp = 0.dp,
    inset: Dp = 0.dp
) {
    // Intentionally empty — keeps flagship minimal aesthetic free of clutter.
}

@Composable
fun CommandButtonShimmerOverlay(
    highlightColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    // Intentionally empty — keeps buttons calm, crisp, and solid.
}
