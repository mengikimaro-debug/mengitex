package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCherryRed
import com.example.ui.theme.NeonCherryRedTrack

/**
 * Ultra-thin, zero-glare matte Neon Cherry Red circular sending loader.
 * Smooth continuous 60/120fps hairline rotation with no glow or thick halo.
 */
@Composable
fun NeonCherrySendingLoader(
    modifier: Modifier = Modifier,
    size: Dp = 12.5.dp,
    strokeWidth: Dp = 1.05.dp,
    contentDesc: String? = null
) {
    val transition = rememberInfiniteTransition(label = "neon_cherry_loader")
    val rotationDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 780, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "neon_cherry_rotation"
    )

    val semanticModifier = if (contentDesc != null) {
        modifier.semantics { contentDescription = contentDesc }
    } else {
        modifier
    }

    Canvas(modifier = semanticModifier.size(size)) {
        val strokePx = strokeWidth.toPx().coerceAtLeast(1f)
        val inset = strokePx * 0.5f
        val arcDiameter = (this.size.minDimension - strokePx).coerceAtLeast(1f)
        val topLeft = Offset(inset, inset)
        val arcSize = Size(arcDiameter, arcDiameter)
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Subtle hairline track (no glow)
        drawCircle(
            color = NeonCherryRedTrack.copy(alpha = 0.16f),
            radius = arcDiameter / 2f,
            center = center,
            style = Stroke(width = strokePx * 0.85f)
        )

        val matteSweep = Brush.sweepGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.28f to NeonCherryRed.copy(alpha = 0.25f),
                0.70f to NeonCherryRed,
                1.00f to NeonCherryRed
            ),
            center = center
        )

        rotate(degrees = rotationDeg, pivot = center) {
            drawArc(
                brush = matteSweep,
                startAngle = 15f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}
