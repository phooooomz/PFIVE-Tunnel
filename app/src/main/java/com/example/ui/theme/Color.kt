package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Palette (from prototype CSS)
val LightBg = Color(0xFFF6F6F4)
val LightSurface = Color(0xFFFFFFFF)
val LightText = Color(0xFF161616)
val LightMuted = Color(0xFF5F5F5F)
val LightLine = Color(0xFFE6E6E3)
val LightAccent = Color(0xFF161616)
val LightOnAccent = Color(0xFFF6F6F4)
val LightOk = Color(0xFF1F7A50)
val LightFocus = Color(0xFF161616)

// Dark Palette (from prototype CSS)
val DarkBg = Color(0xFF0E0E0F)
val DarkSurface = Color(0xFF17171A)
val DarkText = Color(0xFFF2F2F2)
val DarkMuted = Color(0xFFA3A3A8)
val DarkLine = Color(0xFF2A2A2F)
val DarkAccent = Color(0xFFF2F2F2)
val DarkOnAccent = Color(0xFF0E0E0F)
val DarkOk = Color(0xFF4CC68E)
val DarkFocus = Color(0xFFF2F2F2)

@Immutable
data class TunnelColors(
    val bg: Color,
    val surface: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color,
    val ok: Color,
    val focus: Color,
    val isDark: Boolean,
)

val LightTunnelColors = TunnelColors(
    bg = LightBg,
    surface = LightSurface,
    text = LightText,
    muted = LightMuted,
    line = LightLine,
    accent = LightAccent,
    onAccent = LightOnAccent,
    ok = LightOk,
    focus = LightFocus,
    isDark = false,
)

val DarkTunnelColors = TunnelColors(
    bg = DarkBg,
    surface = DarkSurface,
    text = DarkText,
    muted = DarkMuted,
    line = DarkLine,
    accent = DarkAccent,
    onAccent = DarkOnAccent,
    ok = DarkOk,
    focus = DarkFocus,
    isDark = true,
)
