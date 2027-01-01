package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAuroraBrighterGlow
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Sculpted vertical specular bevel rim brush for luxury Obsidian/Porcelain cards and containers.
 */
@Composable
fun luxuryVerticalRimBrush(
    highlighted: Boolean = false,
    accent: Color = MaterialTheme.colorScheme.primary
): Brush {
    val isDark = LocalIsDarkTheme.current
    val topColor = when {
        highlighted && isDark -> accent.copy(alpha = 0.72f)
        highlighted -> accent.copy(alpha = 0.56f)
        isDark -> Color.White.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.92f)
    }
    val bottomColor = when {
        highlighted && isDark -> accent.copy(alpha = 0.28f)
        highlighted -> accent.copy(alpha = 0.22f)
        isDark -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f)
    }
    return Brush.verticalGradient(colors = listOf(topColor, bottomColor))
}

@Composable
fun auraGlassBevelBrush(highlighted: Boolean = false, accent: Color = MaterialTheme.colorScheme.primary): Brush =
    luxuryVerticalRimBrush(highlighted = highlighted, accent = accent)

/**
 * Pure flat Android Vision Material 3 Expressive modifier — depth comes from matte tonal container
 * contrast rather than drop shadows or colored glows.
 */
fun Modifier.atelierHardShadow(
    cornerRadius: Dp = 24.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    shadowColor: Color = Color.Unspecified
): Modifier = this

/**
 * Pure Matte Android Vision Canvas — zero glowing auras, zero glare, calm flat surface.
 */
@Composable
fun OceanicAuroraBackground(
    modifier: Modifier = Modifier,
    brighterGlow: Boolean = LocalAuroraBrighterGlow.current
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    )
}

@Composable
fun NextGenAmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        content = content
    )
}

fun oneUiGroupedItemShape(index: Int, totalCount: Int, cornerRadius: Dp = 24.dp): Shape = when {
    totalCount <= 1 -> RoundedCornerShape(cornerRadius)
    index == 0 -> RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius, bottomStart = 18.dp, bottomEnd = 18.dp)
    index == totalCount - 1 -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = cornerRadius, bottomEnd = cornerRadius)
    else -> RoundedCornerShape(18.dp)
}

/**
 * Clean Android Vision Section Header.
 */
@Composable
fun OneUiViewingHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun OneUiSectionCaption(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)
    )
}

@Composable
fun OneUiListDivider(
    startIndent: Dp = 74.dp,
    endIndent: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        modifier = modifier.padding(start = startIndent, end = endIndent),
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/**
 * Sculpted Obsidian / Porcelain Container Surface matching the signature floating composer language.
 */
@Composable
fun NextGenGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    highlighted: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    tonalAlpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val fillColor = when {
        highlighted -> lerp(colorScheme.primaryContainer, colorScheme.surface, if (isDark) 0.22f else 0.14f)
        isDark -> lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.76f)
        else -> lerp(colorScheme.surface, Color.White, 0.94f)
    }
    val rimBrush = luxuryVerticalRimBrush(highlighted = highlighted, accent = accentColor)

    Surface(
        shape = shape,
        color = fillColor,
        border = BorderStroke(if (highlighted) 1.15.dp else 0.9.dp, rimBrush),
        shadowElevation = if (isDark) 0.dp else if (highlighted) 5.dp else 3.dp,
        tonalElevation = 0.dp,
        modifier = modifier
    ) {
        Box(content = content)
    }
}

/**
 * Sculpted pop dialog / card surface with fast spring pop-in animation and Obsidian/Porcelain bevel.
 */
@Composable
fun LuxuryPopCardSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    highlighted: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val scale = remember { androidx.compose.animation.core.Animatable(0.93f) }
    val alpha = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = MengiMotion.spatialBouncy())
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(125, easing = MengiLuxuryDecelerate))
    }
    val fillColor = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.80f)
    } else {
        lerp(colorScheme.surface, Color.White, 0.95f)
    }
    Surface(
        shape = shape,
        color = fillColor,
        border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = highlighted, accent = accentColor)),
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 8.dp else 10.dp,
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            this.alpha = alpha.value
        }
    ) {
        Box(content = content)
    }
}

/**
 * Matte Android Vision Expressive Filter Chip (solid tonal fill, crisp hairline, zero glare).
 */
@Composable
fun NextGenFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    badgeCount: Int? = null
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> colorScheme.primary
            isDark -> lerp(colorScheme.surface, colorScheme.surfaceContainerLow, 0.72f)
            else -> lerp(colorScheme.surface, Color.White, 0.92f)
        },
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "filter_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            if (isDark) Color.White.copy(alpha = 0.58f) else colorScheme.primary
        } else {
            colorScheme.outlineVariant.copy(alpha = if (isDark) 0.85f else 0.82f)
        },
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "filter_pill_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.onPrimary
        } else {
            colorScheme.onSurface
        },
        animationSpec = tween(135, easing = MengiLuxuryDecelerate),
        label = "filter_pill_text"
    )
    val pillShape = RoundedCornerShape(50)

    Surface(
        shape = pillShape,
        color = bgColor,
        border = BorderStroke(if (selected) 1.dp else 0.85.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 0.dp else if (selected) 4.dp else 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .clip(pillShape)
            .premiumBounceClickable(pressedScale = 0.95f, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                AnimatedVisibility(
                    visible = selected,
                    enter = expandHorizontally(
                        animationSpec = MengiMotion.spatialFast()
                    ) + fadeIn(tween(110)),
                    exit = shrinkHorizontally(tween(95)) + fadeOut(tween(80))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OutfitFontFamily
                ),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount != null && badgeCount > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

/**
 * Matte Android Vision Tonal Circular Icon Button (zero glow, zero shiny border).
 */
@Composable
fun ReferenceOutlinedCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    active: Boolean = false,
    iconRotation: Float = 0f
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val bgColor = when {
        active -> colorScheme.primary
        isDark -> lerp(colorScheme.surface, colorScheme.surfaceContainerHigh, 0.72f)
        else -> lerp(colorScheme.surface, Color.White, 0.92f)
    }
    val borderColor = when {
        active -> if (isDark) Color.White.copy(alpha = 0.55f) else colorScheme.primary
        else -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.85f else 0.82f)
    }
    val fgColor = if (active) {
        colorScheme.onPrimary
    } else {
        colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size.coerceAtLeast(48.dp))
            .clip(CircleShape)
            .premiumBounceClickable(pressedScale = 0.92f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(0.85.dp, borderColor),
            shadowElevation = if (isDark) 0.dp else 2.dp,
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = fgColor,
                    modifier = Modifier
                        .size(iconSize)
                        .graphicsLayer { rotationZ = iconRotation }
                )
            }
        }
    }
}

/**
 * Signature sculpted diagonal-gradient action FAB matching the floating composer Send jewel.
 */
@Composable
fun NextGenGradientFab(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val hasLabel = text.isNotBlank()
    val shape = RoundedCornerShape(LUXURY_ACTION_RADIUS)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "luxury_fab_scale"
    )
    val gradStart = colorScheme.primary
    val gradEnd = if (isDark) {
        lerp(colorScheme.primary, colorScheme.primaryContainer, 0.26f)
    } else {
        lerp(colorScheme.primary, Color.Black, 0.20f)
    }
    val rimColor = if (isDark) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.22f)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        contentColor = colorScheme.onPrimary,
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 0.dp else 5.dp,
        modifier = modifier
            .then(if (hasLabel) Modifier.heightIn(min = LUXURY_COMPOSER_HEIGHT) else Modifier.size(LUXURY_COMPOSER_HEIGHT))
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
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
                enabled = true,
                peakAlpha = if (isDark) 0.58f else 0.42f,
                cycleMillis = 3600,
                cornerRadius = LUXURY_ACTION_RADIUS,
                strokeWidth = 1.4.dp
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(rimColor, rimColor.copy(alpha = 0.25f))
                ),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (hasLabel) 20.dp else 0.dp,
                vertical = if (hasLabel) 14.dp else 0.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text.ifBlank { null },
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(23.dp)
            )
            if (hasLabel) {
                Spacer(modifier = Modifier.width(9.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = OutfitFontFamily,
                        letterSpacing = 0.1.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NextGenIconOrb(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    accent: Boolean = false
) {
    ReferenceOutlinedCircleButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = size,
        iconSize = iconSize,
        active = accent
    )
}

/**
 * Pure Matte Android Vision Sub-Screen Top Header Bar (zero gloss, zero drop-shadow).
 */
@Composable
fun OneUi85SubScreenHeader(
    title: String,
    subtitle: String? = null,
    backIcon: ImageVector,
    backContentDescription: String,
    onBack: () -> Unit,
    backTestTag: String = "",
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ReferenceOutlinedCircleButton(
                        icon = backIcon,
                        contentDescription = backContentDescription,
                        onClick = onBack,
                        size = 40.dp,
                        iconSize = 20.dp,
                        modifier = if (backTestTag.isNotEmpty()) Modifier.testTag(backTestTag) else Modifier
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 26.sp,
                                letterSpacing = (-0.4).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (trailingContent != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        trailingContent()
                    }
                }
            }
            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)
            )
        }
    }
}

/**
 * Refined Jet Smoke Black Search Bar with focus-aware elevated surface, subtle divider,
 * compact result badge slot, and accessible clear button.
 */
@Composable
fun MengiSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    inputTestTag: String = "",
    badgeText: String? = null,
    onClear: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    val isActive = isFocused || query.isNotEmpty()
    val searchShape = RoundedCornerShape(LUXURY_COMPOSER_RADIUS)

    val containerColor by animateColorAsState(
        targetValue = when {
            isDark -> lerp(colorScheme.surface, colorScheme.surfaceContainerLow, if (isActive) 0.92f else 0.56f)
            else -> lerp(colorScheme.surface, Color.White, 0.92f)
        },
        animationSpec = tween(140, easing = MengiLuxuryDecelerate),
        label = "mengi_search_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused && isDark -> colorScheme.primary.copy(alpha = 0.58f)
            isFocused -> colorScheme.primary.copy(alpha = 0.44f)
            isActive -> colorScheme.primary.copy(alpha = 0.34f)
            else -> colorScheme.outlineVariant.copy(alpha = if (isDark) 0.90f else 0.85f)
        },
        animationSpec = tween(140, easing = MengiLuxuryDecelerate),
        label = "mengi_search_border"
    )
    val iconWellColor by animateColorAsState(
        targetValue = if (isActive) {
            colorScheme.primaryContainer
        } else if (isDark) {
            colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
        } else {
            lerp(colorScheme.background, colorScheme.surfaceContainer, 0.36f)
        },
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "mengi_search_well"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) {
            colorScheme.onPrimaryContainer
        } else {
            colorScheme.onSurface
        },
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "mengi_search_icon"
    )
    val iconWellScale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = MengiMotion.spatialBouncy(),
        label = "mengi_search_well_scale"
    )

    Surface(
        shape = searchShape,
        color = containerColor,
        border = BorderStroke(if (isFocused) 1.25.dp else 0.85.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = if (isDark) 0.dp else if (isFocused) 6.dp else 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = iconWellScale
                        scaleY = iconWellScale
                    }
                    .clip(CircleShape)
                    .background(iconWellColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp
                        ),
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.74f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .onFocusChanged { isFocused = it.isFocused }
                        .then(if (inputTestTag.isNotEmpty()) Modifier.testTag(inputTestTag) else Modifier)
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorScheme.primaryContainer
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OutfitFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = scaleIn(initialScale = 0.72f, animationSpec = MengiMotion.spatialBouncy()) + fadeIn(tween(115, easing = MengiLuxuryDecelerate)),
                exit = scaleOut(targetScale = 0.75f, animationSpec = tween(95, easing = MengiLuxuryAccelerate)) + fadeOut(tween(80))
            ) {
                IconButton(
                    onClick = {
                        if (onClear != null) onClear() else onQueryChange("")
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = clearContentDescription,
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
            if (query.isEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
            }
        }
    }
}

