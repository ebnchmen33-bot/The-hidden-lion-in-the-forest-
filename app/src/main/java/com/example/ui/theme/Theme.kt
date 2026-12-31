package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class ThlifDesignTokens(
    val accent: Color = AccentPurple,
    val onAccent: Color = Color.White,
    val borderWidth: Dp = 2.dp,
    val shadowOffset: Dp = 3.dp,
    val comic2DEnabled: Boolean = true,
    val showCardBorders: Boolean = true,
    val speedlinesEnabled: Boolean = true,
    val panelColor: Color = BgCard,
    val inkShadow: Color = InkBlack,
    val inkStroke: Color = InkOutline
)

val LocalThlifTokens = staticCompositionLocalOf { ThlifDesignTokens() }

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ThlifTheme(
    accentHex: String = "#9333EA",
    comic2DEnabled: Boolean = true,
    showCardBorders: Boolean = true,
    speedlinesEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val accent = accentColorFromHex(accentHex)
    val onAccent = onAccentFor(accent)

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.22f),
        onPrimaryContainer = TextPrimary,
        secondary = AccentEmerald,
        onSecondary = InkBlack,
        secondaryContainer = AccentEmerald.copy(alpha = 0.18f),
        onSecondaryContainer = TextPrimary,
        tertiary = AccentAmber,
        onTertiary = InkBlack,
        background = BgDeep,
        onBackground = TextPrimary,
        surface = BgSurface,
        onSurface = TextPrimary,
        surfaceVariant = BgElevated,
        onSurfaceVariant = TextSecondary,
        outline = InkOutline,
        outlineVariant = InkOutline.copy(alpha = 0.55f),
        error = StatusError,
        onError = Color.White
    )

    val tokens = ThlifDesignTokens(
        accent = accent,
        onAccent = onAccent,
        borderWidth = if (comic2DEnabled) 1.dp else 0.75.dp,
        shadowOffset = if (comic2DEnabled) 2.dp else 0.dp,
        comic2DEnabled = comic2DEnabled,
        showCardBorders = showCardBorders,
        speedlinesEnabled = speedlinesEnabled,
        panelColor = BgCard,
        inkShadow = Color.Black.copy(alpha = 0.55f),
        inkStroke = if (comic2DEnabled) InkOutlineStrong.copy(alpha = 0.65f) else InkOutline.copy(alpha = 0.45f)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalThlifTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
