package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalSecurityLevel = staticCompositionLocalOf { 4 }

/**
 * True when rendering the matte Alabaster Light Android Vision theme (default),
 * false when rendering the matte Charcoal Dark Android Vision theme.
 */
val LocalAuroraBrighterGlow = staticCompositionLocalOf { true }

private val ThemeEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun buildTargetColorScheme(darkTheme: Boolean, level: Int): ColorScheme {
    val p = securityLevelPalette(level)
    return if (darkTheme) {
        // Android Vision Matte Charcoal Dark Scheme (zero glare)
        darkColorScheme(
            primary = p.darkPrimary,
            onPrimary = p.darkOnPrimary,
            primaryContainer = p.darkPrimaryContainer,
            onPrimaryContainer = p.darkOnPrimaryContainer,
            secondary = p.darkSecondary,
            onSecondary = p.darkOnSecondary,
            secondaryContainer = p.darkSecondaryContainer,
            onSecondaryContainer = p.darkOnSecondaryContainer,
            tertiary = ShieldAmber,
            onTertiary = ShieldAmberOn,
            tertiaryContainer = ShieldAmberContainer,
            onTertiaryContainer = ShieldAmberOnContainer,
            error = AlertCrimson,
            onError = AlertCrimsonOn,
            errorContainer = AlertCrimsonContainer,
            onErrorContainer = AlertCrimsonOnContainer,
            background = ObsidianBg,
            onBackground = SoftTextPrimary,
            surface = ObsidianSurface,
            onSurface = SoftTextPrimary,
            surfaceVariant = ObsidianSurfaceVariant,
            onSurfaceVariant = SoftTextSecondary,
            surfaceContainerLowest = p.darkSurfaceLowest,
            surfaceContainerLow = p.darkSurfaceLow,
            surfaceContainer = ObsidianSurfaceVariant,
            surfaceContainerHigh = p.darkSurfaceElevated,
            surfaceContainerHighest = p.darkSurfaceHighest,
            outline = ObsidianOutline,
            outlineVariant = p.darkOutlineVariant
        )
    } else {
        // Android Vision Matte Alabaster Light Scheme (zero gloss, calm tonal steps)
        lightColorScheme(
            primary = p.lightPrimary,
            onPrimary = p.lightOnPrimary,
            primaryContainer = p.lightPrimaryContainer,
            onPrimaryContainer = p.lightOnPrimaryContainer,
            secondary = p.lightSecondary,
            onSecondary = p.lightOnSecondary,
            secondaryContainer = p.lightSecondaryContainer,
            onSecondaryContainer = p.lightOnSecondaryContainer,
            tertiary = LightTertiary,
            onTertiary = LightOnTertiary,
            tertiaryContainer = LightTertiaryContainer,
            onTertiaryContainer = LightOnTertiaryContainer,
            error = LightError,
            onError = LightOnError,
            errorContainer = LightErrorContainer,
            onErrorContainer = LightOnErrorContainer,
            background = p.lightBackground,
            onBackground = LightTextPrimary,
            surface = SilkPorcelainCard,
            onSurface = LightTextPrimary,
            surfaceVariant = p.lightSurfaceLow,
            onSurfaceVariant = LightTextSecondary,
            surfaceContainerLowest = SilkPorcelainCard,
            surfaceContainerLow = p.lightSurfaceLow,
            surfaceContainer = p.lightSurfaceVariant,
            surfaceContainerHigh = p.lightSurfaceElevated,
            surfaceContainerHighest = p.lightSurfaceHighest,
            outline = LightOutline,
            outlineVariant = p.lightOutlineVariant
        )
    }
}

@Composable
private fun animateSecurityColorScheme(target: ColorScheme): ColorScheme {
    val animSpec = tween<Color>(durationMillis = 260, easing = ThemeEasing)
    val primary by animateColorAsState(target.primary, animSpec, label = "sec_primary")
    val onPrimary by animateColorAsState(target.onPrimary, animSpec, label = "sec_onPrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, animSpec, label = "sec_primaryContainer")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, animSpec, label = "sec_onPrimaryContainer")
    val secondary by animateColorAsState(target.secondary, animSpec, label = "sec_secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, animSpec, label = "sec_secondaryContainer")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, animSpec, label = "sec_onSecondaryContainer")
    val background by animateColorAsState(target.background, animSpec, label = "sec_background")
    val onBackground by animateColorAsState(target.onBackground, animSpec, label = "sec_onBackground")
    val surface by animateColorAsState(target.surface, animSpec, label = "sec_surface")
    val onSurface by animateColorAsState(target.onSurface, animSpec, label = "sec_onSurface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animSpec, label = "sec_surfaceVariant")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, animSpec, label = "sec_onSurfaceVariant")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, animSpec, label = "sec_scLowest")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, animSpec, label = "sec_scLow")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, animSpec, label = "sec_sc")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, animSpec, label = "sec_scHigh")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, animSpec, label = "sec_scHighest")
    val outlineVariant by animateColorAsState(target.outlineVariant, animSpec, label = "sec_outlineVariant")

    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outlineVariant = outlineVariant
    )
}

// Android Vision Material 3 Expressive Geometry
val OneUiShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SiriSmsTheme(
    darkTheme: Boolean = false,
    securityLevel: Int = 4,
    dimLightEnabled: Boolean = false,
    dimLightLevel: Float = 0.35f,
    content: @Composable () -> Unit
) {
    val clampedLevel = securityLevel.coerceIn(1, 5)
    val targetScheme = buildTargetColorScheme(darkTheme = darkTheme, level = clampedLevel)
    val animatedScheme = animateSecurityColorScheme(targetScheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalSecurityLevel provides clampedLevel,
        LocalAuroraBrighterGlow provides !darkTheme
    ) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = SiriSmsTypography,
            shapes = OneUiShapes
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
                if (dimLightEnabled) {
                    val alpha = dimLightLevel.coerceIn(0.10f, 0.72f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DimLightScrimBase.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}
