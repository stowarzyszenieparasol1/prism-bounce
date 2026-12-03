package com.Zawfite1.Fixxaw.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun GlowBox(
    color: Color,
    modifier: Modifier = Modifier,
    alpha: Float = 0.18f,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            brush = Brush.radialGradient(
                listOf(color.copy(alpha = alpha), Color.Transparent)
            )
        ),
        contentAlignment = contentAlignment,
        content = content
    )
}
