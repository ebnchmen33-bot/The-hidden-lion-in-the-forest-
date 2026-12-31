package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Core Obsidian Velvet & Crisp Ink 2D Editorial Palette
val InkBlack = Color(0xFF06070B)
val BgDeep = Color(0xFF090A10)
val BgSurface = Color(0xFF11131D)
val BgCard = Color(0xFF161926)
val BgElevated = Color(0xFF1F2335)
val InkOutline = Color(0xFF2B314A)
val InkOutlineStrong = Color(0xFF39405E)

val TextPrimary = Color(0xFFF8F9FC)
val TextSecondary = Color(0xFF9EA6C2)
val TextMuted = Color(0xFF6B7494)

// Refined Luxury Semantic Accents
val AccentPurple = Color(0xFF8B5CF6)
val AccentSky = Color(0xFF38BDF8)
val AccentEmerald = Color(0xFF10B981)
val AccentPink = Color(0xFFF472B6)
val AccentAmber = Color(0xFFF5C451) // Champagne Gold
val AccentCrimson = Color(0xFFF43F5E)
val AccentWhite = Color(0xFFF8FAFC)

val StatusSuccess = Color(0xFF22C55E)
val StatusWarning = Color(0xFFFBBF24)
val StatusError = Color(0xFFFB7185)
val StatusInfo = Color(0xFF38BDF8)

data class AccentPreset(
    val key: String,
    val label: String,
    val color: Color,
    val hex: String
)

val AccentPresets = listOf(
    AccentPreset("purple", "ملكي", AccentPurple, "#8B5CF6"),
    AccentPreset("amber", "ذهبي", AccentAmber, "#F5C451"),
    AccentPreset("sky", "سماوي", AccentSky, "#38BDF8"),
    AccentPreset("emerald", "زمردي", AccentEmerald, "#10B981"),
    AccentPreset("pink", "وردي", AccentPink, "#F472B6"),
    AccentPreset("crimson", "ياقوتي", AccentCrimson, "#F43F5E"),
    AccentPreset("white", "عاجي", AccentWhite, "#F8FAFC")
)

fun accentColorFromHex(hex: String): Color =
    AccentPresets.firstOrNull { it.hex.equals(hex, ignoreCase = true) }?.color
        ?: runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(AccentPurple)

fun onAccentFor(color: Color): Color =
    if (color.luminance() > 0.55f) Color(0xFF090A10) else Color(0xFFFFFFFF)
