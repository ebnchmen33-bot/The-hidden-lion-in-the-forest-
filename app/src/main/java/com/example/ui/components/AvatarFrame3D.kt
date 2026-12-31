package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AnimEffect
import com.example.data.model.AvatarFrameItem
import com.example.data.model.AvatarFramesCatalog
import com.example.data.model.ColorableStyle
import com.example.data.model.DEFAULT_BANNER_PRESETS
import com.example.data.model.FrameCategory
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.BgCard
import com.example.ui.theme.BgElevated
import com.example.ui.theme.LocalThlifTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.accentColorFromHex
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Silky-smooth, high-clarity 2K-style avatar frame renderer:
 * - Zero thick jagged ink outlines; layered specular rims, translucent blooms, tapered petals,
 *   radiant plasma wisps, glowing 4-point sparkles, and sculpted metallic gradients.
 */
@Composable
fun FramedAvatar(
    avatarUri: String,
    frameId: String,
    frameColorHex: String = "#8B5CF6",
    avatarSize: Dp = 76.dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val frame = remember(frameId) {
        AvatarFramesCatalog.findById(frameId) ?: AvatarFramesCatalog.animatedFrames.first()
    }
    val customTint = remember(frameColorHex) { accentColorFromHex(frameColorHex) }
    val context = LocalContext.current

    val overflowPadding = if (frame.category == FrameCategory.ANIMATED_3D) avatarSize * 0.34f else avatarSize * 0.14f
    val totalSize = avatarSize + overflowPadding * 2

    val infinite = rememberInfiniteTransition(label = "frame_2k_${frame.id}")
    val phase by if (animate && frame.category == FrameCategory.ANIMATED_3D) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        remember { mutableFloatStateOf(0.18f) }
    }

    val breathe by if (animate && frame.category == FrameCategory.ANIMATED_3D) {
        infinite.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    val p1 = remember(frame.primaryHex) { accentColorFromHex(frame.primaryHex) }
    val p2 = remember(frame.secondaryHex) { accentColorFromHex(frame.secondaryHex) }

    Box(
        modifier = modifier.size(totalSize),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient luminance bloom behind avatar
        if (frame.category == FrameCategory.ANIMATED_3D) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = avatarSize.toPx() / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to p1.copy(alpha = 0.42f),
                        0.62f to p2.copy(alpha = 0.16f),
                        1f to Color.Transparent,
                        center = center,
                        radius = r * 1.62f * breathe
                    ),
                    radius = r * 1.62f * breathe,
                    center = center
                )
            }
        }

        // Core Avatar Image with clean razor hairline edge
        Box(
            modifier = Modifier
                .size(avatarSize)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = if (frame.category == FrameCategory.ANIMATED_3D) p1.copy(alpha = 0.45f) else Color.Black,
                    spotColor = if (frame.category == FrameCategory.ANIMATED_3D) p2.copy(alpha = 0.45f) else Color.Black
                )
                .clip(CircleShape)
                .background(BgElevated)
        ) {
            when {
                avatarUri.isBlank() -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_reader_avatar),
                        contentDescription = "صورة الحساب",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                avatarUri.startsWith("/") -> {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(File(avatarUri)).crossfade(true).build(),
                        contentDescription = "صورة الحساب",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(avatarUri).crossfade(true).build(),
                        contentDescription = "صورة الحساب",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Smooth foreground luminous ring + overflowing 2K effects
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = avatarSize.toPx() / 2f
            when (frame.category) {
                FrameCategory.ANIMATED_3D -> drawSilkyAnimatedFrame(frame, center, r, phase, breathe, p1, p2)
                FrameCategory.COLORABLE -> drawRefinedColorableFrame(frame, center, r, customTint)
                FrameCategory.CLASSIC -> drawRefinedClassicFrame(frame, center, r, p1, p2)
            }
        }
    }
}

/**
 * Sleek minimal preview tile for the 102-frame gallery.
 */
@Composable
fun FramePreviewSwatch(
    frame: AvatarFrameItem,
    frameColorHex: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThlifTokens.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .then(
                if (selected) Modifier.shadow(
                    elevation = 12.dp,
                    shape = shape,
                    ambientColor = tokens.accent.copy(alpha = 0.55f),
                    spotColor = tokens.accent.copy(alpha = 0.55f)
                ) else Modifier
            )
            .clip(shape)
            .background(
                if (selected) Brush.verticalGradient(
                    listOf(tokens.accent.copy(alpha = 0.22f), BgElevated)
                ) else Brush.verticalGradient(
                    listOf(BgCard, BgElevated.copy(alpha = 0.8f))
                )
            )
            .border(
                width = if (selected) 1.4.dp else 0.75.dp,
                color = if (selected) tokens.accent else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FramedAvatar(
                avatarUri = "",
                frameId = frame.id,
                frameColorHex = frameColorHex,
                avatarSize = 44.dp,
                animate = selected || frame.category == FrameCategory.ANIMATED_3D
            )
            Text(
                text = frame.name,
                color = if (selected) TextPrimary else TextSecondary,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Modern editorial Profile Banner placed BEHIND the framed avatar.
 */
@Composable
fun ProfileBannerHeader(
    displayName: String,
    handle: String,
    profileTitle: String,
    bio: String,
    avatarUri: String,
    bannerUri: String,
    frameId: String,
    frameColorHex: String,
    modifier: Modifier = Modifier,
    bannerHeight: Dp = 148.dp,
    avatarSize: Dp = 88.dp
) {
    val context = LocalContext.current
    val tokens = LocalThlifTokens.current
    val preset = remember(bannerUri) {
        if (bannerUri.startsWith("preset_")) DEFAULT_BANNER_PRESETS.firstOrNull { it.id == bannerUri } else null
    }
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.55f), spotColor = Color.Black.copy(alpha = 0.55f))
            .clip(shape)
            .background(BgCard)
            .border(0.9.dp, Color.White.copy(alpha = 0.10f), shape)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bannerHeight + 42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .background(Color(0xFF0E1018))
                ) {
                    when {
                        preset != null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(accentColorFromHex(preset.startHex), accentColorFromHex(preset.endHex))
                                        )
                                    )
                            )
                            if (preset.id == "preset_city") {
                                Image(
                                    painter = painterResource(id = R.drawable.img_hero_manga_bg),
                                    contentDescription = "بنر الحساب",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        bannerUri.startsWith("/") -> {
                            AsyncImage(
                                model = ImageRequest.Builder(context).data(File(bannerUri)).crossfade(true).build(),
                                contentDescription = "بنر الحساب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        bannerUri.startsWith("http") -> {
                            AsyncImage(
                                model = ImageRequest.Builder(context).data(bannerUri).crossfade(true).build(),
                                contentDescription = "بنر الحساب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_manga_bg),
                                contentDescription = "بنر الحساب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    // Cinematic seamless blend into card body
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to Color.Transparent,
                                    1f to BgCard
                                )
                            )
                    )
                }

                FramedAvatar(
                    avatarUri = avatarUri,
                    frameId = frameId,
                    frameColorHex = frameColorHex,
                    avatarSize = avatarSize,
                    animate = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 10.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "@$handle",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    ComicBadge(
                        text = profileTitle,
                        backgroundColor = tokens.accent.copy(alpha = 0.20f),
                        contentColor = Color.White,
                        borderColor = tokens.accent.copy(alpha = 0.45f)
                    )
                }
                if (bio.isNotBlank()) {
                    Text(
                        text = bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSilkyAnimatedFrame(
    frame: AvatarFrameItem,
    c: Offset,
    r: Float,
    phase: Float,
    breathe: Float,
    p1: Color,
    p2: Color
) {
    val angle = phase * 360f
    val ringR = r + 2.2.dp.toPx()

    // 1) Wide soft outer ambient glow ring
    drawCircle(
        brush = Brush.sweepGradient(
            listOf(p1.copy(alpha = 0.28f), p2.copy(alpha = 0.14f), Color.White.copy(alpha = 0.20f), p1.copy(alpha = 0.28f)),
            center = c
        ),
        radius = ringR,
        center = c,
        style = Stroke(width = 7.dp.toPx())
    )

    // 2) Rotating crisp metallic gradient bezel
    rotate(degrees = angle, pivot = c) {
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(p1, p2, Color.White.copy(alpha = 0.92f), p2, p1),
                center = c
            ),
            radius = ringR,
            center = c,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
        // Twin silky comet glint arcs
        drawArc(
            color = Color.White.copy(alpha = 0.78f),
            startAngle = 0f,
            sweepAngle = 42f,
            useCenter = false,
            topLeft = Offset(c.x - ringR, c.y - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.45f),
            startAngle = 180f,
            sweepAngle = 32f,
            useCenter = false,
            topLeft = Offset(c.x - ringR, c.y - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // 3) Subtle razor inner specular ring
    drawCircle(
        color = Color.White.copy(alpha = 0.30f),
        radius = r + 0.5.dp.toPx(),
        center = c,
        style = Stroke(width = 0.7.dp.toPx())
    )

    when (frame.animEffect) {
        AnimEffect.SAKURA -> {
            // Delicate translucent notched cherry-blossom petals drifting in 3D orbit
            for (i in 0 until 9) {
                val theta = phase * 2 * PI + i * (2 * PI / 9.0)
                val drift = sin(phase * 4 * PI + i * 1.3).toFloat() * r * 0.12f
                val dist = r * (1.14f + (i % 3) * 0.10f) + drift
                val px = c.x + cos(theta).toFloat() * dist
                val py = c.y + sin(theta).toFloat() * dist
                val scale = (0.85f + 0.3f * sin(theta).toFloat())
                val w = 4.6.dp.toPx() * scale
                val h = 6.5.dp.toPx() * scale
                rotate(degrees = angle * (if (i % 2 == 0) 0.9f else -0.7f) + i * 40f, pivot = Offset(px, py)) {
                    val petal = Path().apply {
                        moveTo(px, py + h * 0.55f)
                        cubicTo(px - w, py + h * 0.15f, px - w * 0.9f, py - h * 0.65f, px - w * 0.25f, py - h * 0.55f)
                        lineTo(px, py - h * 0.35f)
                        lineTo(px + w * 0.25f, py - h * 0.55f)
                        cubicTo(px + w * 0.9f, py - h * 0.65f, px + w, py + h * 0.15f, px, py + h * 0.55f)
                        close()
                    }
                    drawPath(
                        path = petal,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFFE4EE), Color(0xFFF9A8D4).copy(alpha = 0.88f)),
                            startY = py - h * 0.6f,
                            endY = py + h * 0.6f
                        )
                    )
                }
            }
            // Delicate corner blossom jewel cluster
            val bx = c.x - r * 0.72f
            val by = c.y - r * 0.72f
            drawGlowSparkle(Offset(bx, by), 7.dp.toPx() * breathe, Color(0xFFFBCFE8))
            drawGlowSparkle(Offset(c.x + r * 0.78f, c.y + r * 0.62f), 5.dp.toPx(), Color(0xFFFFE4EE))
        }

        AnimEffect.INFERNO_FLAME, AnimEffect.BLUE_FLAME, AnimEffect.PURPLE_FLAME -> {
            val coreColor = when (frame.animEffect) {
                AnimEffect.BLUE_FLAME -> Color(0xFFE0F2FE)
                AnimEffect.PURPLE_FLAME -> Color(0xFFF3E8FF)
                else -> Color(0xFFFFF7CD)
            }
            // Silky layered radiant plasma wisps rising upward smoothly
            for (i in 0 until 10) {
                val t = (phase + i * 0.10f) % 1f
                val spreadAngle = (-150f + i * 13.5f) * (PI / 180.0)
                val rise = t * r * 0.48f
                val sway = sin(t * 6.28f + i).toFloat() * r * 0.08f
                val ex = c.x + cos(spreadAngle).toFloat() * (r * 1.06f) + sway
                val ey = c.y + sin(spreadAngle).toFloat() * (r * 1.06f) - rise
                val fade = (sin(t * PI).toFloat()).coerceIn(0f, 1f)
                val flameR = (4.2f + (i % 3) * 1.4f).dp.toPx() * (1f - t * 0.45f)

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(coreColor.copy(alpha = 0.78f * fade), p1.copy(alpha = 0.55f * fade), p2.copy(alpha = 0.25f * fade), Color.Transparent),
                        center = Offset(ex, ey),
                        radius = flameR * 2.1f
                    ),
                    radius = flameR * 2.1f,
                    center = Offset(ex, ey)
                )
            }
            // Soft upward drifting glowing embers
            for (e in 0 until 7) {
                val t = (phase * 1.15f + e * 0.142f) % 1f
                val ex = c.x + cos(e * 2.4 + phase * 3.1).toFloat() * r * 1.04f
                val ey = c.y + r * 0.45f - t * r * 1.85f
                val alpha = (sin(t * PI).toFloat() * 0.9f).coerceIn(0f, 0.9f)
                drawCircle(coreColor.copy(alpha = alpha), radius = 1.6.dp.toPx(), center = Offset(ex, ey))
            }
        }

        AnimEffect.LIGHTNING -> {
            // Smooth luminous electric plasma wisps orbiting the bezel
            for (i in 0 until 5) {
                val a = (i * 72f + phase * 360f) * (PI / 180.0)
                val sx = c.x + cos(a).toFloat() * (ringR + 1.dp.toPx())
                val sy = c.y + sin(a).toFloat() * (ringR + 1.dp.toPx())
                val mx1 = c.x + cos(a + 0.16).toFloat() * (r * 1.16f)
                val my1 = c.y + sin(a + 0.16).toFloat() * (r * 1.16f)
                val mx2 = c.x + cos(a - 0.11).toFloat() * (r * 1.25f)
                val my2 = c.y + sin(a - 0.11).toFloat() * (r * 1.25f)
                val ex = c.x + cos(a + 0.04).toFloat() * (r * 1.36f)
                val ey = c.y + sin(a + 0.04).toFloat() * (r * 1.36f)
                val bolt = Path().apply {
                    moveTo(sx, sy); lineTo(mx1, my1); lineTo(mx2, my2); lineTo(ex, ey)
                }
                drawPath(bolt, p2.copy(alpha = 0.35f), style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round))
                drawPath(bolt, p1.copy(alpha = 0.85f), style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round))
                drawPath(bolt, Color.White.copy(alpha = 0.92f), style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        AnimEffect.ANGEL_HALO -> {
            val bob = sin(phase * 2 * PI).toFloat() * 3.dp.toPx()
            val hw = r * 1.22f
            val hh = r * 0.30f
            val hy = c.y - r * 1.18f + bob
            drawOval(
                color = AccentAmber.copy(alpha = 0.28f),
                topLeft = Offset(c.x - hw / 2f, hy - hh / 2f),
                size = Size(hw, hh),
                style = Stroke(width = 6.dp.toPx())
            )
            drawOval(
                brush = Brush.horizontalGradient(listOf(AccentAmber, Color.White, AccentAmber)),
                topLeft = Offset(c.x - hw / 2f, hy - hh / 2f),
                size = Size(hw, hh),
                style = Stroke(width = 2.dp.toPx())
            )
            for (i in 0 until 4) {
                val a = phase * 2 * PI + i * (PI / 2.0)
                val pos = Offset(c.x + cos(a).toFloat() * r * 1.22f, c.y + sin(a).toFloat() * r * 1.22f)
                drawGlowSparkle(pos, (4.2f + (i % 2) * 1.6f).dp.toPx(), Color(0xFFFFF7CD))
            }
        }

        AnimEffect.DEMON_HORNS -> {
            // Sleek sculpted gradient horns without harsh cartoon ink outlines
            val leftHorn = Path().apply {
                moveTo(c.x - r * 0.42f, c.y - r * 0.86f)
                cubicTo(c.x - r * 0.98f, c.y - r * 0.95f, c.x - r * 0.98f, c.y - r * 1.32f, c.x - r * 0.78f, c.y - r * 1.46f)
                cubicTo(c.x - r * 0.62f, c.y - r * 1.18f, c.x - r * 0.46f, c.y - r * 1.02f, c.x - r * 0.22f, c.y - r * 0.96f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(c.x + r * 0.42f, c.y - r * 0.86f)
                cubicTo(c.x + r * 0.98f, c.y - r * 0.95f, c.x + r * 0.98f, c.y - r * 1.32f, c.x + r * 0.78f, c.y - r * 1.46f)
                cubicTo(c.x + r * 0.62f, c.y - r * 1.18f, c.x + r * 0.46f, c.y - r * 1.02f, c.x + r * 0.22f, c.y - r * 0.96f)
                close()
            }
            val hornBrush = Brush.verticalGradient(listOf(Color(0xFF1F1118), p1, p2), startY = c.y - r * 1.5f, endY = c.y - r * 0.8f)
            drawPath(leftHorn, hornBrush)
            drawPath(leftHorn, p1.copy(alpha = 0.55f), style = Stroke(width = 0.8.dp.toPx()))
            drawPath(rightHorn, hornBrush)
            drawPath(rightHorn, p1.copy(alpha = 0.55f), style = Stroke(width = 0.8.dp.toPx()))
            for (i in 0 until 5) {
                val t = (phase + i * 0.2f) % 1f
                drawCircle(
                    color = p1.copy(alpha = sin(t * PI).toFloat() * 0.75f),
                    radius = 1.6.dp.toPx(),
                    center = Offset(c.x + cos(i * 1.9 + phase * 2).toFloat() * r * 1.15f, c.y - t * r * 1.35f)
                )
            }
        }

        AnimEffect.GOLDEN_CROWN -> {
            val bob = sin(phase * 2 * PI).toFloat() * 2.5.dp.toPx()
            val cy = c.y - r * 1.02f + bob
            val cw = r * 0.88f
            val ch = r * 0.36f
            val crown = Path().apply {
                moveTo(c.x - cw / 2f, cy)
                lineTo(c.x - cw / 2f - 2.dp.toPx(), cy - ch)
                lineTo(c.x - cw / 5f, cy - ch * 0.42f)
                lineTo(c.x, cy - ch * 1.2f)
                lineTo(c.x + cw / 5f, cy - ch * 0.42f)
                lineTo(c.x + cw / 2f + 2.dp.toPx(), cy - ch)
                lineTo(c.x + cw / 2f, cy)
                close()
            }
            drawPath(crown, Brush.verticalGradient(listOf(Color(0xFFFFF8D6), AccentAmber, Color(0xFFB45309))))
            drawPath(crown, Color.White.copy(alpha = 0.65f), style = Stroke(width = 0.8.dp.toPx()))
            drawGlowSparkle(Offset(c.x, cy - ch * 1.2f), 4.5.dp.toPx() * breathe, Color.White)
            for (i in 0 until 4) {
                val a = phase * 2 * PI + i * (PI / 2.0)
                drawGlowSparkle(Offset(c.x + cos(a).toFloat() * r * 1.22f, c.y + sin(a).toFloat() * r * 1.22f), 4.dp.toPx(), Color(0xFFFFF1A8))
            }
        }

        AnimEffect.DRAGON_AURA -> {
            // Smooth layered luminous orbital energy arcs (no jagged spikes!)
            for (i in 0 until 3) {
                val radiusOffset = r * (1.12f + i * 0.11f) * (if (i % 2 == 0) breathe else 1f)
                rotate(degrees = angle * (if (i % 2 == 0) 1f else -1.3f) + i * 55f, pivot = c) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(p1.copy(alpha = 0f), p1.copy(alpha = 0.72f), Color.White.copy(alpha = 0.9f), p2.copy(alpha = 0f))),
                        startAngle = 0f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(c.x - radiusOffset, c.y - radiusOffset),
                        size = Size(radiusOffset * 2f, radiusOffset * 2f),
                        style = Stroke(width = (2.6f - i * 0.5f).dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        AnimEffect.SONIC_RIPPLE -> {
            for (i in 0 until 3) {
                val t = (phase + i * 0.333f) % 1f
                drawCircle(
                    color = p1.copy(alpha = (1f - t) * 0.65f),
                    radius = ringR + t * r * 0.38f,
                    center = c,
                    style = Stroke(width = (2.2f * (1f - t) + 0.6f).dp.toPx())
                )
            }
        }

        AnimEffect.HEART_PULSE -> {
            for (i in 0 until 5) {
                val t = (phase + i * 0.2f) % 1f
                val hx = c.x + cos(i * 1.4 + phase * 1.5).toFloat() * r * 1.15f
                val hy = c.y + r * 0.45f - t * r * 1.65f
                val fade = (sin(t * PI).toFloat() * 0.9f).coerceIn(0f, 0.9f)
                drawHeart(Offset(hx, hy), (4.2f + (i % 2) * 1.4f).dp.toPx(), if (i % 2 == 0) p1 else p2, alpha = fade)
            }
        }

        AnimEffect.SNOWFALL -> {
            for (i in 0 until 10) {
                val t = (phase + i * 0.1f) % 1f
                val sx = c.x + cos(i * 1.9 + phase * 2.5).toFloat() * r * 1.22f
                val sy = c.y - r * 1.25f + t * r * 2.5f
                val alpha = sin(t * PI).toFloat().coerceIn(0f, 0.9f)
                drawGlowSparkle(Offset(sx, sy), (2.8f + (i % 3) * 0.9f).dp.toPx(), Color.White.copy(alpha = alpha))
            }
        }

        else -> {
            // Silky luxury orbiting luminous stardust / specular pearls / aurora arcs
            rotate(degrees = -angle * 0.7f, pivot = c) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, p1.copy(alpha = 0.65f), Color.White.copy(alpha = 0.85f), Color.Transparent)),
                    startAngle = 20f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 1.18f, c.y - r * 1.18f),
                    size = Size(r * 2.36f, r * 2.36f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            val count = 6
            for (i in 0 until count) {
                val a = phase * 2 * PI + i * (2 * PI / count)
                val dist = r * (1.16f + sin(phase * 4 * PI + i).toFloat() * 0.06f)
                val pos = Offset(c.x + cos(a).toFloat() * dist, c.y + sin(a).toFloat() * dist)
                when (frame.animEffect) {
                    AnimEffect.POISON_BUBBLES -> {
                        drawCircle(p1.copy(alpha = 0.35f), radius = 4.2.dp.toPx(), center = pos)
                        drawCircle(p1.copy(alpha = 0.85f), radius = 3.2.dp.toPx(), center = pos, style = Stroke(0.9.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = 0.8f), radius = 1.dp.toPx(), center = Offset(pos.x - 1.dp.toPx(), pos.y - 1.dp.toPx()))
                    }
                    else -> {
                        drawGlowSparkle(
                            pos,
                            (3.8f + (i % 2) * 1.8f).dp.toPx(),
                            if (i % 2 == 0) p1 else Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRefinedColorableFrame(frame: AvatarFrameItem, c: Offset, r: Float, tint: Color) {
    val ringR = r + 2.2.dp.toPx()
    // Subtle outer glow
    drawCircle(tint.copy(alpha = 0.22f), ringR, c, style = Stroke(6.dp.toPx()))
    when (frame.colorableStyle) {
        ColorableStyle.DOUBLE_RING -> {
            drawCircle(tint, ringR, c, style = Stroke(2.2.dp.toPx()))
            drawCircle(tint.copy(alpha = 0.55f), ringR + 3.8.dp.toPx(), c, style = Stroke(1.dp.toPx()))
        }
        ColorableStyle.DASHED_RING, ColorableStyle.CHAIN_LINK -> {
            drawCircle(
                tint,
                ringR,
                c,
                style = Stroke(width = 2.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f), cap = StrokeCap.Round)
            )
        }
        ColorableStyle.DOTTED_RING -> {
            for (i in 0 until 16) {
                val a = i * (2 * PI / 16.0)
                drawCircle(tint, radius = 1.8.dp.toPx(), center = Offset(c.x + cos(a).toFloat() * (ringR + 1.5.dp.toPx()), c.y + sin(a).toFloat() * (ringR + 1.5.dp.toPx())))
            }
        }
        ColorableStyle.NEON_GLOW -> {
            drawCircle(tint.copy(alpha = 0.35f), ringR, c, style = Stroke(8.dp.toPx()))
            drawCircle(tint, ringR, c, style = Stroke(2.4.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.85f), ringR, c, style = Stroke(0.9.dp.toPx()))
        }
        ColorableStyle.HEXAGON -> drawRefinedPolygon(c, ringR + 2.dp.toPx(), 6, tint, 2.2.dp.toPx())
        ColorableStyle.OCTAGON, ColorableStyle.SHIELD_CREST -> drawRefinedPolygon(c, ringR + 2.dp.toPx(), 8, tint, 2.2.dp.toPx())
        ColorableStyle.DIAMOND_POINTS -> {
            drawCircle(tint, ringR, c, style = Stroke(2.dp.toPx()))
            for (i in 0 until 4) {
                val a = i * (PI / 2.0)
                val p = Offset(c.x + cos(a).toFloat() * (ringR + 1.dp.toPx()), c.y + sin(a).toFloat() * (ringR + 1.dp.toPx()))
                drawGlowSparkle(p, 4.5.dp.toPx(), tint)
            }
        }
        ColorableStyle.STAR_RING -> {
            drawCircle(tint.copy(alpha = 0.8f), ringR, c, style = Stroke(1.8.dp.toPx()))
            for (i in 0 until 8) {
                val a = i * (PI / 4.0)
                drawGlowSparkle(Offset(c.x + cos(a).toFloat() * (ringR + 2.dp.toPx()), c.y + sin(a).toFloat() * (ringR + 2.dp.toPx())), 3.2.dp.toPx(), tint)
            }
        }
        ColorableStyle.SIMPLE_CROWN -> {
            drawCircle(tint, ringR, c, style = Stroke(2.2.dp.toPx()))
            val cy = c.y - ringR - 1.dp.toPx()
            val cr = Path().apply {
                moveTo(c.x - 8.dp.toPx(), cy)
                lineTo(c.x - 9.dp.toPx(), cy - 7.dp.toPx())
                lineTo(c.x - 3.dp.toPx(), cy - 3.dp.toPx())
                lineTo(c.x, cy - 10.dp.toPx())
                lineTo(c.x + 3.dp.toPx(), cy - 3.dp.toPx())
                lineTo(c.x + 9.dp.toPx(), cy - 7.dp.toPx())
                lineTo(c.x + 8.dp.toPx(), cy)
                close()
            }
            drawPath(cr, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), tint)))
        }
        else -> {
            drawCircle(
                brush = Brush.sweepGradient(listOf(tint, tint.copy(alpha = 0.45f), Color.White.copy(alpha = 0.82f), tint), c),
                radius = ringR,
                center = c,
                style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawRefinedClassicFrame(
    frame: AvatarFrameItem,
    c: Offset,
    r: Float,
    p1: Color,
    p2: Color
) {
    val ringR = r + 2.dp.toPx()
    val w = (frame.classicThickness * 0.72f).coerceIn(1.6f, 3.2f).dp.toPx()
    if (frame.classicHasGlow) {
        drawCircle(p1.copy(alpha = 0.25f), ringR, c, style = Stroke(w + 5.dp.toPx()))
    }
    when {
        frame.classicIsHex -> drawRefinedPolygon(c, ringR + 2.dp.toPx(), 6, p1, w)
        frame.classicIsDiamond -> drawRefinedPolygon(c, ringR + 2.dp.toPx(), 4, p1, w)
        frame.classicIsDashed -> {
            drawCircle(
                brush = Brush.linearGradient(listOf(p1, p2)),
                radius = ringR,
                center = c,
                style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 7f), 0f), cap = StrokeCap.Round)
            )
        }
        else -> {
            drawCircle(
                brush = Brush.sweepGradient(listOf(p1, p2, Color.White.copy(alpha = 0.7f), p1), c),
                radius = ringR,
                center = c,
                style = Stroke(w)
            )
            if (frame.classicHasDouble) {
                drawCircle(p2.copy(alpha = 0.55f), ringR + 3.dp.toPx(), c, style = Stroke(0.9.dp.toPx()))
            }
        }
    }
}

private fun DrawScope.drawRefinedPolygon(c: Offset, radius: Float, sides: Int, color: Color, strokeW: Float) {
    val path = Path()
    for (i in 0 until sides) {
        val a = (i * 2 * PI / sides) - PI / 2
        val x = c.x + cos(a).toFloat() * radius
        val y = c.y + sin(a).toFloat() * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color.copy(alpha = 0.25f), style = Stroke(strokeW + 4.dp.toPx()))
    drawPath(path, color, style = Stroke(strokeW))
}

/**
 * Ultra-crisp 4-point luminous diamond sparkle with soft halo.
 */
private fun DrawScope.drawGlowSparkle(c: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = 0.55f), Color.Transparent), center = c, radius = radius * 1.45f),
        radius = radius * 1.45f,
        center = c
    )
    val inner = radius * 0.22f
    val path = Path().apply {
        moveTo(c.x, c.y - radius)
        quadraticTo(c.x + inner, c.y - inner, c.x + radius, c.y)
        quadraticTo(c.x + inner, c.y + inner, c.x, c.y + radius)
        quadraticTo(c.x - inner, c.y + inner, c.x - radius, c.y)
        quadraticTo(c.x - inner, c.y - inner, c.x, c.y - radius)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawHeart(c: Offset, size: Float, color: Color, alpha: Float) {
    val p = Path().apply {
        moveTo(c.x, c.y + size * 0.55f)
        cubicTo(c.x - size, c.y - size * 0.1f, c.x - size * 0.6f, c.y - size, c.x, c.y - size * 0.25f)
        cubicTo(c.x + size * 0.6f, c.y - size, c.x + size, c.y - size * 0.1f, c.x, c.y + size * 0.55f)
        close()
    }
    drawPath(p, color.copy(alpha = alpha))
}
