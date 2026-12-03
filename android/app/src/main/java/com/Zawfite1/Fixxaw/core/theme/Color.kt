package com.Zawfite1.Fixxaw.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor

const val PRESET_NAME = "RETRO_NEON"

val BackgroundBase = Color(0xFF0A0A0F)
val BackgroundDeep = Color(0xFF12001A)
val SurfaceBase = Color(0xFF12121F)
val SurfaceRaised = Color(0xFF1A1A2E)
val SurfaceDeep = Color(0xFF16213E)
val SurfaceFlat = Color(0xFF2A2A38)

val AccentMagenta = Color(0xFFFF006E)
val AccentCyan = Color(0xFF00F5FF)
val AccentLime = Color(0xFF9DFF3C)
val AccentAmber = Color(0xFFFFB020)
val AccentViolet = Color(0xFFA64CFF)
val DangerRed = Color(0xFFFF3B5C)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF8A8AA8)
val TextMuted = Color(0xFF5F5F7A)

val GlassFill = Color(0x0AFFFFFF)
val GlassFillStrong = Color(0x14FFFFFF)
val GlassBorder = Color(0x1FFFFFFF)
val GlassBorderSoft = Color(0x14FFFFFF)
val GlassHighlight = Color(0x12FFFFFF)

val PrismGradient = Brush.horizontalGradient(
    listOf(AccentMagenta, AccentViolet, AccentCyan)
)

val MenuOverlay = Brush.verticalGradient(
    0f to Color(0xE00A0A0F),
    0.42f to Color(0xA812121F),
    1f to Color(0xF20A0A0F)
)

val GameOverlay = Brush.verticalGradient(
    0f to Color(0xF20A0A0F),
    0.5f to Color(0xCC16213E),
    1f to Color(0xF70A0014)
)

val PanelOverlay = Brush.verticalGradient(
    0f to Color(0xEB0A0A0F),
    0.5f to Color(0xC01A0038),
    1f to Color(0xF50A0A0F)
)

val WinOverlay = Brush.verticalGradient(
    0f to Color(0xD90A0A0F),
    0.5f to Color(0xCC1A0038),
    1f to Color(0xF20A0A0F)
)

val LossOverlay = Brush.verticalGradient(
    0f to Color(0xD90A0A0F),
    0.5f to Color(0xCC3A0A1E),
    1f to Color(0xF20A0A0F)
)

val SplashGradient = Brush.verticalGradient(
    0f to BackgroundBase,
    0.45f to SurfaceDeep,
    1f to BackgroundDeep
)

fun spectrumColor(value: SpectrumColor): Color = when (value) {
    SpectrumColor.CYAN -> AccentCyan
    SpectrumColor.MAGENTA -> AccentMagenta
    SpectrumColor.LIME -> AccentLime
    SpectrumColor.AMBER -> AccentAmber
    SpectrumColor.VIOLET -> AccentViolet
}
