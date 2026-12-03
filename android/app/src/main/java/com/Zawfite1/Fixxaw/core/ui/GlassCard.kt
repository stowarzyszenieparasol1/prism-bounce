package com.Zawfite1.Fixxaw.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Zawfite1.Fixxaw.core.theme.GlassBorderSoft
import com.Zawfite1.Fixxaw.core.theme.GlassFill
import com.Zawfite1.Fixxaw.core.theme.GlassHighlight

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    accent: Color? = null,
    fill: Color = GlassFill,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val action = onClick
    val scale by animateFloatAsState(
        targetValue = if (pressed && action != null) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f)
    )
    val borderColor = accent ?: GlassBorderSoft
    val clickModifier = if (action != null) {
        Modifier.clickable(interactionSource = interactionSource, indication = null) { action() }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(color = fill, shape = shape)
            .background(
                brush = Brush.verticalGradient(
                    0f to GlassHighlight,
                    0.35f to Color.Transparent
                ),
                shape = shape
            )
            .border(width = 1.dp, color = borderColor, shape = shape)
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}
