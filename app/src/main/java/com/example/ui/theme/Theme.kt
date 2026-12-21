package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimaryDark,
    onPrimary = CyanOnPrimaryDark,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanOnContainerDark,
    secondary = LiveEmeraldDark,
    onSecondary = Color(0xFF002116),
    secondaryContainer = LiveEmeraldContainerDark,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = WarnAmberDark,
    onTertiary = Color(0xFF2E1A00),
    tertiaryContainer = WarnAmberContainerDark,
    onTertiaryContainer = Color(0xFFFDE68A),
    error = StopCoralDark,
    onError = Color(0xFF33060A),
    errorContainer = StopCoralContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianOnSurfaceMuted,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = CyanPrimaryLight,
    onPrimary = CyanOnPrimaryLight,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = CyanOnContainerLight,
    secondary = LiveEmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = LiveEmeraldContainerLight,
    onSecondaryContainer = Color(0xFF022C22),
    tertiary = WarnAmberLight,
    onTertiary = Color.White,
    tertiaryContainer = WarnAmberContainerLight,
    onTertiaryContainer = Color(0xFF451A03),
    error = StopCoralLight,
    onError = Color.White,
    errorContainer = StopCoralContainerLight,
    onErrorContainer = Color(0xFF450A0A),
    background = PorcelainBackground,
    onBackground = PorcelainOnSurface,
    surface = PorcelainSurface,
    onSurface = PorcelainOnSurface,
    surfaceVariant = PorcelainSurfaceHigh,
    onSurfaceVariant = PorcelainOnSurfaceMuted,
    surfaceContainerLowest = PorcelainSurface,
    surfaceContainerLow = PorcelainSurfaceLow,
    surfaceContainer = PorcelainSurface,
    surfaceContainerHigh = PorcelainSurfaceHigh,
    outline = PorcelainOutline,
    outlineVariant = PorcelainOutlineVariant,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Immutable
data class StatusPalette(
    val live: Color,
    val liveContainer: Color,
    val warn: Color,
    val warnContainer: Color,
    val stop: Color,
    val stopContainer: Color,
    val glassGlow: Color,
    val isDark: Boolean,
)

private val DarkStatusPalette = StatusPalette(
    live = LiveEmeraldDark,
    liveContainer = LiveEmeraldContainerDark,
    warn = WarnAmberDark,
    warnContainer = WarnAmberContainerDark,
    stop = StopCoralDark,
    stopContainer = StopCoralContainerDark,
    glassGlow = Color(0x334DD0E1),
    isDark = true,
)

private val LightStatusPalette = StatusPalette(
    live = LiveEmeraldLight,
    liveContainer = LiveEmeraldContainerLight,
    warn = WarnAmberLight,
    warnContainer = WarnAmberContainerLight,
    stop = StopCoralLight,
    stopContainer = StopCoralContainerLight,
    glassGlow = Color(0x22007A8C),
    isDark = false,
)

val LocalStatusPalette = staticCompositionLocalOf { DarkStatusPalette }

@Composable
fun GhostWindowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusPalette = if (darkTheme) DarkStatusPalette else LightStatusPalette

    CompositionLocalProvider(LocalStatusPalette provides statusPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
