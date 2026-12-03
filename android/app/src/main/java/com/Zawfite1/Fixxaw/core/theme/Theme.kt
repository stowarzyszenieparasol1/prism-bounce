package com.Zawfite1.Fixxaw.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PrismColorScheme = darkColorScheme(
    primary = AccentMagenta,
    onPrimary = BackgroundBase,
    primaryContainer = SurfaceRaised,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = BackgroundBase,
    secondaryContainer = SurfaceDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentAmber,
    onTertiary = BackgroundBase,
    background = BackgroundBase,
    onBackground = TextPrimary,
    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = DangerRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PrismColorScheme,
        typography = AppTypography,
        content = content
    )
}
