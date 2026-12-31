package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgDeep
import com.example.ui.theme.BgElevated
import com.example.ui.theme.InkOutline
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Refined Obsidian Velvet 2D Manga Backdrop with subtle ambient radial glow,
 * delicate halftone grain, and airy diagonal accents.
 */
@Composable
fun ComicSpeedlineBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalThlifTokens.current
    val accent = tokens.accent
    val enabled = tokens.speedlinesEnabled

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep)
            .drawBehind {
                if (!enabled) return@drawBehind
                val w = size.width
                val h = size.height

                // Atmospheric luxury glows
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.04f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.15f, h * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentAmber.copy(alpha = 0.07f), Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.88f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.92f, h * 0.88f)
                )

                // Whisper-light 2D halftone dots
                val step = 34.dp.toPx()
                val dotRadius = 0.9.dp.toPx()
                val dotColor = Color.White.copy(alpha = 0.025f)
                var y = 16f
                while (y < h) {
                    var x = 16f
                    while (x < w) {
                        drawCircle(dotColor, dotRadius, Offset(x, y))
                        x += step
                    }
                    y += step
                }
            },
        content = content
    )
}

/**
 * Sleek Luxury 2D Panel with refined hairline border, subtle top highlight, and clean tonal depth.
 */
@Composable
fun ComicPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    backgroundColor: Color = LocalThlifTokens.current.panelColor,
    borderColor: Color? = null,
    shadowColor: Color = Color.Black,
    showShadow: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalThlifTokens.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val effBorderColor = borderColor ?: Color.White.copy(alpha = if (tokens.comic2DEnabled) 0.08f else 0.05f)
    val effBorderWidth = if (borderColor != null) 1.dp else 0.8.dp
    val elevation = if (showShadow) 6.dp else 0.dp

    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = shadowColor.copy(alpha = 0.35f),
                    spotColor = shadowColor.copy(alpha = 0.45f)
                ) else Modifier
            )
            .clip(shape)
            .background(backgroundColor)
            .border(effBorderWidth, effBorderColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = tokens.accent.copy(alpha = 0.25f)),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Refined Luxury Button — smooth rounded pill/squircle, crisp tonal/gradient fill,
 * subtle ambient glow halo, hairline rim, zero clunky black offset boxes, 48.dp touch target.
 */
@Composable
fun ComicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalThlifTokens.current.accent,
    contentColor: Color = LocalThlifTokens.current.onAccent,
    borderColor: Color = Color.Transparent,
    cornerRadius: Dp = 14.dp,
    enabled: Boolean = true,
    enableGlow: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val isNeutral = backgroundColor == BgElevated || backgroundColor == BgCard ||
        backgroundColor == Color.Transparent || backgroundColor.alpha < 0.35f
    val showGlow = enableGlow && enabled && !isNeutral
    val effBorder = when {
        borderColor != Color.Transparent -> borderColor.copy(alpha = 0.65f)
        isNeutral -> Color.White.copy(alpha = 0.12f)
        else -> Color.White.copy(alpha = 0.24f)
    }

    val bgBrush = if (enabled) {
        if (isNeutral) {
            Brush.verticalGradient(listOf(backgroundColor, backgroundColor))
        } else {
            Brush.verticalGradient(
                listOf(
                    backgroundColor.copy(
                        red = (backgroundColor.red * 1.06f).coerceIn(0f, 1f),
                        green = (backgroundColor.green * 1.06f).coerceIn(0f, 1f),
                        blue = (backgroundColor.blue * 1.06f).coerceIn(0f, 1f)
                    ),
                    backgroundColor.copy(
                        red = (backgroundColor.red * 0.84f).coerceIn(0f, 1f),
                        green = (backgroundColor.green * 0.84f).coerceIn(0f, 1f),
                        blue = (backgroundColor.blue * 0.90f).coerceIn(0f, 1f)
                    )
                )
            )
        }
    } else {
        Brush.verticalGradient(listOf(backgroundColor.copy(alpha = 0.35f), backgroundColor.copy(alpha = 0.28f)))
    }

    Box(
        modifier = modifier
            .then(
                if (showGlow) {
                    Modifier
                        .drawBehind {
                            val padX = 6.dp.toPx()
                            val padY = 4.dp.toPx()
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        backgroundColor.copy(alpha = 0.34f),
                                        backgroundColor.copy(alpha = 0.10f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width / 2f, size.height * 0.58f),
                                    radius = (size.width.coerceAtLeast(size.height)) * 0.72f
                                ),
                                topLeft = Offset(-padX, -padY),
                                size = androidx.compose.ui.geometry.Size(
                                    size.width + padX * 2f,
                                    size.height + padY * 2f
                                ),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                    (cornerRadius + 6.dp).toPx(),
                                    (cornerRadius + 6.dp).toPx()
                                )
                            )
                        }
                        .shadow(
                            elevation = 10.dp,
                            shape = shape,
                            ambientColor = backgroundColor.copy(alpha = 0.50f),
                            spotColor = backgroundColor.copy(alpha = 0.55f)
                        )
                } else Modifier
            )
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(bgBrush)
            .border(0.9.dp, effBorder, shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = contentColor.copy(alpha = 0.22f)),
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Refined translucent pill badge with crisp typography.
 */
@Composable
fun ComicBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalThlifTokens.current.accent,
    contentColor: Color = LocalThlifTokens.current.onAccent,
    borderColor: Color = Color.Transparent
) {
    val shape = RoundedCornerShape(999.dp)
    val effBorder = if (borderColor != Color.Transparent) borderColor.copy(alpha = 0.55f)
    else Color.White.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(0.75.dp, effBorder, shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Sleek segmented control bar replacing crammed multi-pill sub-tabs.
 */
@Composable
fun ThlifSegmentedTabs(
    tabs: List<Triple<String, ImageVector?, String>>, // (label, icon, testTag)
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThlifTokens.current
    val outerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(BgElevated.copy(alpha = 0.85f))
            .border(0.8.dp, Color.White.copy(alpha = 0.08f), outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { idx, (label, icon, tag) ->
            val selected = idx == selectedIndex
            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(innerShape)
                    .background(if (selected) tokens.accent else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White.copy(alpha = 0.18f)),
                        onClick = { onSelect(idx) }
                    )
                    .testTag(tag)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) tokens.onAccent else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = label,
                    color = if (selected) tokens.onAccent else TextSecondary,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ComicSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = LocalThlifTokens.current.accent,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(if (!subtitle.isNullOrBlank()) 30.dp else 20.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(accentColor, accentColor.copy(alpha = 0.35f))
                        )
                    )
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/**
 * Refined THLIF Luxury Monogram.
 */
@Composable
fun ThlifLogoMark(
    modifier: Modifier = Modifier,
    dotColor: Color = AccentAmber
) {
    Canvas(modifier = modifier.size(width = 34.dp, height = 26.dp)) {
        val sx = size.width / 44f
        val sy = size.height / 36f

        val tPath = Path().apply {
            moveTo(2f * sx, 6f * sy)
            lineTo(20f * sx, 6f * sy)
            lineTo(16f * sx, 12f * sy)
            lineTo(13f * sx, 12f * sy)
            lineTo(13f * sx, 30f * sy)
            lineTo(7f * sx, 30f * sy)
            lineTo(7f * sx, 12f * sy)
            lineTo(2f * sx, 12f * sy)
            close()
        }
        val hPath = Path().apply {
            moveTo(22f * sx, 6f * sy)
            lineTo(28f * sx, 6f * sy)
            lineTo(28f * sx, 15f * sy)
            lineTo(36f * sx, 15f * sy)
            lineTo(36f * sx, 6f * sy)
            lineTo(42f * sx, 6f * sy)
            lineTo(42f * sx, 30f * sy)
            lineTo(36f * sx, 30f * sy)
            lineTo(36f * sx, 21f * sy)
            lineTo(28f * sx, 21f * sy)
            lineTo(28f * sx, 30f * sy)
            lineTo(22f * sx, 30f * sy)
            close()
        }

        drawPath(tPath, color = Color.White)
        drawPath(hPath, color = Color.White)
        drawCircle(color = dotColor, radius = 3.2f * sx, center = Offset(39f * sx, 30f * sy))
        drawPath(tPath, color = Color.White.copy(alpha = 0.15f), style = Stroke(width = 1f * sx, cap = StrokeCap.Round))
    }
}

/**
 * Sleek Editorial Card wrapper for community posts.
 */
@Composable
fun ComicSpeechBubble(
    modifier: Modifier = Modifier,
    accentStripColor: Color = LocalThlifTokens.current.accent,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    ComicPanel(
        modifier = modifier,
        cornerRadius = 18.dp,
        backgroundColor = LocalThlifTokens.current.panelColor,
        borderColor = accentStripColor.copy(alpha = 0.22f),
        onClick = onClick,
        contentPadding = PaddingValues(15.dp),
        content = content
    )
}
