package com.Zawfite1.Fixxaw.presentation.game

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.DangerRed
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.spectrumColor
import com.Zawfite1.Fixxaw.domain.model.Polarity

@Composable
fun BoardCanvas(
    state: GameUiState,
    onAim: (Float, Float) -> Unit,
    onCommit: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val orbPainter = painterResource(R.drawable.sprite_1)
    val wellPainter = painterResource(R.drawable.sprite_2)
    val pegPainter = painterResource(R.drawable.sprite_3)
    val receiverPainter = painterResource(R.drawable.sprite_4)

    val transition = rememberInfiniteTransition()
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        )
    )
    val wellSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 3500))
    )
    val rimPulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        )
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val maxBoardWidth = maxWidth - 32.dp
        val heightLimited = maxHeight / GameConfig.BOARD_ASPECT
        val boardWidth = minOf(maxBoardWidth, heightLimited, 380.dp)
        val boardHeight = boardWidth * GameConfig.BOARD_ASPECT
        val density = LocalDensity.current
        val framePx = with(density) { 12.dp.toPx() }
        val widthPx = with(density) { boardWidth.toPx() }
        val heightPx = with(density) { boardHeight.toPx() }
        val scaleX = (widthPx - 2f * framePx) / GameConfig.SIM_WIDTH
        val scaleY = (heightPx - 2f * framePx) / GameConfig.SIM_HEIGHT
        val shape = RoundedCornerShape(24.dp)
        val interactive = state.phase == GamePhase.READY && !state.paused

        Box(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
                .clip(shape)
                .background(color = Color(0xA612121F), shape = shape)
                .background(
                    brush = Brush.verticalGradient(
                        0f to Color(0x1AFFFFFF),
                        0.22f to Color.Transparent
                    ),
                    shape = shape
                )
                .border(width = 2.dp, color = Color(0x1AFFFFFF), shape = shape)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(interactive, scaleX, scaleY, framePx) {
                        if (!interactive) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            var last = down.position
                            onAim(
                                (last.x - framePx) / scaleX,
                                (last.y - framePx) / scaleY
                            )
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null) break
                                last = change.position
                                if (!change.pressed) break
                                onAim(
                                    (last.x - framePx) / scaleX,
                                    (last.y - framePx) / scaleY
                                )
                            }
                            onCommit(
                                (last.x - framePx) / scaleX,
                                (last.y - framePx) / scaleY
                            )
                        }
                    }
            ) {
                drawBoard(
                    state = state,
                    framePx = framePx,
                    scaleX = scaleX,
                    scaleY = scaleY,
                    bob = bob,
                    wellSpin = wellSpin,
                    rimPulse = rimPulse,
                    orbPainter = orbPainter,
                    wellPainter = wellPainter,
                    pegPainter = pegPainter,
                    receiverPainter = receiverPainter
                )
            }

            if (state.phase != GamePhase.LOADING && (state.hintVisible || state.wellsLeft <= 0)) {
                val message = when {
                    state.wellsLeft <= 0 -> stringResource(R.string.hint_no_wells)
                    state.wells.isEmpty() -> stringResource(R.string.hint_place_well)
                    else -> stringResource(R.string.hint_drop)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 68.dp, start = 18.dp, end = 18.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(color = Color(0xCC0A0A0F), shape = RoundedCornerShape(14.dp))
                        .border(
                            width = 1.dp,
                            color = Color(0x26FFFFFF),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBoard(
    state: GameUiState,
    framePx: Float,
    scaleX: Float,
    scaleY: Float,
    bob: Float,
    wellSpin: Float,
    rimPulse: Float,
    orbPainter: Painter,
    wellPainter: Painter,
    pegPainter: Painter,
    receiverPainter: Painter
) {
    fun mapX(value: Float): Float = framePx + value * scaleX
    fun mapY(value: Float): Float = framePx + value * scaleY

    val funnelTop = mapY(0f)
    val funnelBottom = mapY(GameConfig.FUNNEL_Y + 2f)
    val funnelPath = Path()
    funnelPath.moveTo(mapX(34f), funnelTop)
    funnelPath.lineTo(mapX(66f), funnelTop)
    funnelPath.lineTo(mapX(56f), funnelBottom)
    funnelPath.lineTo(mapX(44f), funnelBottom)
    funnelPath.close()
    drawPath(path = funnelPath, color = Color(0x1FFFFFFF))
    drawPath(
        path = funnelPath,
        color = AccentCyan.copy(alpha = 0.55f),
        style = Stroke(width = 2f)
    )

    val receiverTop = mapY(GameConfig.SIM_HEIGHT - GameConfig.RECEIVER_ZONE)
    val receiverHeight = GameConfig.RECEIVER_ZONE * scaleY
    state.receivers.forEach { receiver ->
        val left = mapX(receiver.left)
        val slotWidth = receiver.width * scaleX
        val tint = spectrumColor(receiver.color)
        val isNext = state.nextRequired == receiver.color
        val isWrong = state.wrongReceiver == receiver.index
        val isHit = state.highlightReceiver == receiver.index

        drawRoundRect(
            color = tint.copy(alpha = if (isHit) 0.42f else 0.14f),
            topLeft = Offset(left + 2f, receiverTop),
            size = Size(slotWidth - 4f, receiverHeight),
            cornerRadius = CornerRadius(10f, 10f)
        )
        val side = minOf(slotWidth * 0.82f, receiverHeight * 0.92f)
        translate(
            left = left + (slotWidth - side) / 2f,
            top = receiverTop + (receiverHeight - side) / 2f
        ) {
            with(receiverPainter) {
                draw(
                    size = Size(side, side),
                    alpha = 0.95f,
                    colorFilter = ColorFilter.tint(tint, BlendMode.Modulate)
                )
            }
        }
        val rimColor = when {
            isWrong -> DangerRed
            isNext -> tint.copy(alpha = rimPulse)
            else -> tint.copy(alpha = 0.35f)
        }
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(left + 2f, receiverTop),
            size = Size(slotWidth - 4f, receiverHeight),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = if (isNext || isWrong) 3f else 1.5f)
        )
        if (isNext) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, tint.copy(alpha = 0.12f))
                ),
                topLeft = Offset(left + 2f, receiverTop - receiverHeight * 2.4f),
                size = Size(slotWidth - 4f, receiverHeight * 2.4f)
            )
        }
    }

    val pegSide = GameConfig.PEG_RADIUS * 2f * scaleX * 1.7f
    state.pegs.forEachIndexed { index, peg ->
        val cx = mapX(peg.x)
        val cy = mapY(peg.y)
        val flash = state.pegFlash.getOrElse(index) { 0f }
        val grow = 1f + 0.35f * flash
        val side = pegSide * grow
        translate(left = cx - side / 2f, top = cy - side / 2f) {
            with(pegPainter) {
                draw(size = Size(side, side), alpha = 0.95f)
            }
        }
        drawCircle(
            color = Color.White.copy(alpha = 0.15f + 0.6f * flash),
            radius = GameConfig.PEG_RADIUS * scaleX,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
    }

    state.wells.forEach { well ->
        val cx = mapX(well.x)
        val cy = mapY(well.y)
        val tint = if (well.polarity == Polarity.ATTRACT) AccentCyan else AccentMagenta
        drawCircle(
            brush = Brush.radialGradient(
                listOf(tint.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(cx, cy),
                radius = well.radius * scaleX
            ),
            radius = well.radius * scaleX,
            center = Offset(cx, cy)
        )
        val side = GameConfig.WELL_CORE * 2.3f * scaleX
        translate(left = cx - side / 2f, top = cy - side / 2f) {
            with(wellPainter) {
                draw(
                    size = Size(side, side),
                    alpha = 0.96f,
                    colorFilter = ColorFilter.tint(tint, BlendMode.Modulate)
                )
            }
        }
        drawArc(
            color = tint.copy(alpha = 0.8f),
            startAngle = wellSpin,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(cx - side * 0.72f, cy - side * 0.72f),
            size = Size(side * 1.44f, side * 1.44f),
            style = Stroke(
                width = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
            )
        )
        drawCircle(
            color = Color(0xCC0A0A0F),
            radius = side * 0.24f,
            center = Offset(cx + side * 0.62f, cy - side * 0.62f)
        )
        val tick = side * 0.12f
        drawLine(
            color = Color.White,
            start = Offset(cx + side * 0.62f - tick, cy - side * 0.62f - tick),
            end = Offset(cx + side * 0.62f + tick, cy - side * 0.62f + tick),
            strokeWidth = 2.5f
        )
        drawLine(
            color = Color.White,
            start = Offset(cx + side * 0.62f + tick, cy - side * 0.62f - tick),
            end = Offset(cx + side * 0.62f - tick, cy - side * 0.62f + tick),
            strokeWidth = 2.5f
        )
    }

    val aimPoint = state.aim
    if (aimPoint != null) {
        val tint = if (state.polarity == Polarity.ATTRACT) AccentCyan else AccentMagenta
        drawCircle(
            color = tint.copy(alpha = 0.35f),
            radius = GameConfig.WELL_CORE * scaleX,
            center = Offset(mapX(aimPoint.x), mapY(aimPoint.y)),
            style = Stroke(
                width = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
            )
        )
    }
    if (state.preview.size > 1) {
        state.preview.forEachIndexed { index, point ->
            drawCircle(
                color = AccentCyan.copy(alpha = 0.45f - 0.02f * index),
                radius = 3f,
                center = Offset(mapX(point.x), mapY(point.y))
            )
        }
    }

    val orb = state.orb
    val orbSide = GameConfig.ORB_RADIUS * 2f * scaleX * 1.35f
    if (orb != null) {
        state.trail.forEachIndexed { index, point ->
            val weight = (index + 1f) / state.trail.size
            drawCircle(
                color = AccentCyan.copy(alpha = 0.26f * weight),
                radius = GameConfig.ORB_RADIUS * scaleX * weight,
                center = Offset(mapX(point.x), mapY(point.y))
            )
        }
        translate(left = mapX(orb.x) - orbSide / 2f, top = mapY(orb.y) - orbSide / 2f) {
            with(orbPainter) {
                draw(size = Size(orbSide, orbSide))
            }
        }
    } else if (state.phase == GamePhase.READY) {
        val restX = mapX(GameConfig.SIM_WIDTH / 2f)
        val restY = mapY(GameConfig.FUNNEL_Y - 2f) + bob
        translate(left = restX - orbSide / 2f, top = restY - orbSide / 2f) {
            with(orbPainter) {
                draw(size = Size(orbSide, orbSide))
            }
        }
    }
}
