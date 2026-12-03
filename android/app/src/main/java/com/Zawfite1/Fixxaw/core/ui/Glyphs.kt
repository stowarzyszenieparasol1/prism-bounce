package com.Zawfite1.Fixxaw.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PlayGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val path = Path()
        path.moveTo(size.width * 0.24f, size.height * 0.14f)
        path.lineTo(size.width * 0.84f, size.height * 0.5f)
        path.lineTo(size.width * 0.24f, size.height * 0.86f)
        path.close()
        drawPath(path = path, color = tint)
    }
}

@Composable
fun StarGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 22.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension * 0.48f
        val inner = outer * 0.44f
        val path = Path()
        for (index in 0 until 10) {
            val radius = if (index % 2 == 0) outer else inner
            val angle = (-90f + index * 36f) * 0.017453292f
            val x = center.x + radius * kotlin.math.cos(angle)
            val y = center.y + radius * kotlin.math.sin(angle)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = tint)
    }
}

@Composable
fun LockGlyph(tint: Color, modifier: Modifier = Modifier, glyphSize: Dp = 20.dp) {
    Canvas(modifier = modifier.size(glyphSize)) {
        val stroke = size.minDimension * 0.12f
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.26f, size.height * 0.1f),
            size = Size(size.width * 0.48f, size.height * 0.48f),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.16f, size.height * 0.42f),
            size = Size(size.width * 0.68f, size.height * 0.46f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(stroke, stroke)
        )
    }
}
