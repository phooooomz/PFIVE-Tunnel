package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightOnAccent,
    secondary = LightOk,
    onSecondary = LightSurface,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightBg,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    outlineVariant = LightLine,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkOnAccent,
    secondary = DarkOk,
    onSecondary = DarkOnAccent,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkBg,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = DarkLine,
)

val TunnelShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalTunnelColors = staticCompositionLocalOf { LightTunnelColors }
val LocalReduceMotion = staticCompositionLocalOf { false }

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun PfiveTunnelTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val tunnelColors = if (useDark) DarkTunnelColors else LightTunnelColors
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalTunnelColors provides tunnelColors,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TunnelTypography,
            shapes = TunnelShapes,
            content = content,
        )
    }
}
