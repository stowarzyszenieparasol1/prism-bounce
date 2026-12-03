package com.Zawfite1.Fixxaw.core.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Zawfite1.Fixxaw.core.theme.GlassBorder
import com.Zawfite1.Fixxaw.core.theme.GlassFillStrong
import com.Zawfite1.Fixxaw.core.theme.spectrumColor
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor

@Composable
fun SpectrumStrip(
    required: List<SpectrumColor>,
    filledCount: Int,
    markersOn: Boolean,
    modifier: Modifier = Modifier,
    chipSize: Dp = 26.dp,
    failedIndex: Int = -1,
    stateLabel: String? = null
) {
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        )
    )
    val label = stateLabel
    val semanticsModifier = if (label != null) {
        Modifier.semantics {
            stateDescription = label
            liveRegion = LiveRegionMode.Polite
        }
    } else {
        Modifier
    }

    Row(
        modifier = modifier.then(semanticsModifier),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        required.forEachIndexed { index, color ->
            val tint = spectrumColor(color)
            val isFilled = index < filledCount
            val isNext = index == filledCount
            val isFailed = index == failedIndex
            Canvas(
                modifier = Modifier
                    .size(chipSize)
                    .scale(if (isNext) pulse else 1f)
            ) {
                drawChip(tint, isFilled, isNext, isFailed, markersOn, color)
            }
        }
    }
}

private fun DrawScope.drawChip(
    tint: Color,
    filled: Boolean,
    next: Boolean,
    failed: Boolean,
    markersOn: Boolean,
    spectrum: SpectrumColor
) {
    val radius = CornerRadius(size.minDimension * 0.3f, size.minDimension * 0.3f)
    when {
        filled -> drawRoundRect(color = tint, cornerRadius = radius)
        next -> {
            drawRoundRect(color = tint.copy(alpha = 0.16f), cornerRadius = radius)
            drawRoundRect(color = tint, cornerRadius = radius, style = Stroke(width = size.minDimension * 0.09f))
        }
        else -> {
            drawRoundRect(color = GlassFillStrong, cornerRadius = radius)
            drawRoundRect(color = GlassBorder, cornerRadius = radius, style = Stroke(width = 1f))
        }
    }
    if (failed) {
        val inset = size.minDimension * 0.28f
        drawLine(
            color = Color.White,
            start = Offset(inset, inset),
            end = Offset(size.width - inset, size.height - inset),
            strokeWidth = size.minDimension * 0.1f
        )
        drawLine(
            color = Color.White,
            start = Offset(size.width - inset, inset),
            end = Offset(inset, size.height - inset),
            strokeWidth = size.minDimension * 0.1f
        )
        return
    }
    if (filled) {
        val path = Path()
        path.moveTo(size.width * 0.26f, size.height * 0.52f)
        path.lineTo(size.width * 0.44f, size.height * 0.70f)
        path.lineTo(size.width * 0.76f, size.height * 0.32f)
        drawPath(path = path, color = Color(0xFF0A0A0F), style = Stroke(width = size.minDimension * 0.12f))
    } else if (markersOn) {
        drawMarker(tint, spectrum)
    }
}

private fun DrawScope.drawMarker(tint: Color, spectrum: SpectrumColor) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val unit = size.minDimension * 0.18f
    when (spectrum) {
        SpectrumColor.CYAN -> drawCircle(color = tint, radius = unit, center = center)
        SpectrumColor.MAGENTA -> drawRect(
            color = tint,
            topLeft = Offset(center.x - unit, center.y - unit),
            size = Size(unit * 2f, unit * 2f)
        )
        SpectrumColor.LIME -> {
            val path = Path()
            path.moveTo(center.x, center.y - unit)
            path.lineTo(center.x + unit, center.y + unit)
            path.lineTo(center.x - unit, center.y + unit)
            path.close()
            drawPath(path = path, color = tint)
        }
        SpectrumColor.AMBER -> {
            val path = Path()
            path.moveTo(center.x, center.y - unit)
            path.lineTo(center.x + unit, center.y)
            path.lineTo(center.x, center.y + unit)
            path.lineTo(center.x - unit, center.y)
            path.close()
            drawPath(path = path, color = tint)
        }
        SpectrumColor.VIOLET -> {
            drawLine(
                color = tint,
                start = Offset(center.x - unit, center.y),
                end = Offset(center.x + unit, center.y),
                strokeWidth = unit * 0.7f
            )
            drawLine(
                color = tint,
                start = Offset(center.x, center.y - unit),
                end = Offset(center.x, center.y + unit),
                strokeWidth = unit * 0.7f
            )
        }
    }
}
