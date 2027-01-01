package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalSecurityLevel = staticCompositionLocalOf { 4 }

/**
 * True when rendering the Matte Light theme, false when rendering the Matte Dark theme.
 */
val LocalAuroraBrighterGlow = staticCompositionLocalOf { false }

/**
 * Explicit static indicator of whether the fixed Jet Smoke Black Dark scheme is active.
 */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

// Fixed 100% Solid Flat Zero-Glare Matte Light Scheme (zero dynamic colors, zero glare, zero transparency)
private val FixedMatteLightColorScheme: ColorScheme = lightColorScheme(
    primary = MatteLightPrimary,
    onPrimary = MatteLightOnPrimary,
    primaryContainer = MatteLightPrimaryContainer,
    onPrimaryContainer = MatteLightOnPrimaryContainer,
    secondary = MatteLightSecondary,
    onSecondary = MatteLightOnSecondary,
    secondaryContainer = MatteLightSecondaryContainer,
    onSecondaryContainer = MatteLightOnSecondaryContainer,
    tertiary = MatteLightTertiary,
    onTertiary = MatteLightOnTertiary,
    tertiaryContainer = MatteLightTertiaryContainer,
    onTertiaryContainer = MatteLightOnTertiaryContainer,
    error = MatteLightError,
    onError = MatteLightOnError,
    errorContainer = MatteLightErrorContainer,
    onErrorContainer = MatteLightOnErrorContainer,
    background = MatteLightBg,
    onBackground = MatteLightTextPrimary,
    surface = MatteLightSurface,
    onSurface = MatteLightTextPrimary,
    surfaceVariant = MatteLightSurfaceLow,
    onSurfaceVariant = MatteLightTextSecondary,
    surfaceContainerLowest = MatteLightSurface,
    surfaceContainerLow = MatteLightSurfaceLow,
    surfaceContainer = MatteLightSurfaceContainer,
    surfaceContainerHigh = MatteLightSurfaceHigh,
    surfaceContainerHighest = MatteLightSurfaceHighest,
    outline = MatteLightOutline,
    outlineVariant = MatteLightOutlineVariant,
    scrim = MatteLightBg
)

// Fixed 100% Solid Flat Zero-Glare Matte Dark Scheme (zero dynamic colors, zero glare, zero transparency)
private val FixedMatteDarkColorScheme: ColorScheme = darkColorScheme(
    primary = MatteDarkPrimary,
    onPrimary = MatteDarkOnPrimary,
    primaryContainer = MatteDarkPrimaryContainer,
    onPrimaryContainer = MatteDarkOnPrimaryContainer,
    secondary = MatteDarkSecondary,
    onSecondary = MatteDarkOnSecondary,
    secondaryContainer = MatteDarkSecondaryContainer,
    onSecondaryContainer = MatteDarkOnSecondaryContainer,
    tertiary = MatteDarkTertiary,
    onTertiary = MatteDarkOnTertiary,
    tertiaryContainer = MatteDarkTertiaryContainer,
    onTertiaryContainer = MatteDarkOnTertiaryContainer,
    error = MatteDarkError,
    onError = MatteDarkOnError,
    errorContainer = MatteDarkErrorContainer,
    onErrorContainer = MatteDarkOnErrorContainer,
    background = MatteDarkBg,
    onBackground = MatteDarkTextPrimary,
    surface = MatteDarkSurface,
    onSurface = MatteDarkTextPrimary,
    surfaceVariant = MatteDarkSurfaceContainer,
    onSurfaceVariant = MatteDarkTextSecondary,
    surfaceContainerLowest = MatteDarkSurface,
    surfaceContainerLow = MatteDarkSurfaceLow,
    surfaceContainer = MatteDarkSurfaceContainer,
    surfaceContainerHigh = MatteDarkSurfaceHigh,
    surfaceContainerHighest = MatteDarkSurfaceHighest,
    outline = MatteDarkOutline,
    outlineVariant = MatteDarkOutlineVariant,
    scrim = MatteDarkBg
)

val OneUiShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SiriSmsTheme(
    darkTheme: Boolean = true,
    securityLevel: Int = 4,
    dimLightEnabled: Boolean = false,
    dimLightLevel: Float = 0.35f,
    content: @Composable () -> Unit
) {
    val clampedLevel = securityLevel.coerceIn(1, 5)
    // Solid opaque mode only: when low-glare dim mode is toggled on, switch cleanly to the fixed
    // Matte Dark scheme rather than stacking a semi-transparent black overlay Box over the app.
    val effectiveDark = darkTheme || dimLightEnabled
    val colorScheme = if (effectiveDark) FixedMatteDarkColorScheme else FixedMatteLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = colorScheme.background.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !effectiveDark
                controller.isAppearanceLightNavigationBars = !effectiveDark
            }
        }
    }

    CompositionLocalProvider(
        LocalSecurityLevel provides clampedLevel,
        LocalAuroraBrighterGlow provides !effectiveDark,
        LocalIsDarkTheme provides effectiveDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SiriSmsTypography,
            shapes = OneUiShapes
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorScheme.background)
            ) {
                content()
            }
        }
    }
}

@Composable
fun matteSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
    checkedTrackColor = MaterialTheme.colorScheme.primary,
    checkedBorderColor = MaterialTheme.colorScheme.primary,
    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    uncheckedBorderColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    disabledCheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledCheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    disabledCheckedBorderColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    disabledUncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
    disabledUncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainer,
    disabledUncheckedBorderColor = MaterialTheme.colorScheme.surfaceContainer
)
