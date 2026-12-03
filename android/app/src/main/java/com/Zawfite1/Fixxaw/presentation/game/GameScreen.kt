package com.Zawfite1.Fixxaw.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.GameOverlay
import com.Zawfite1.Fixxaw.core.theme.SurfaceFlat
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.IconAction
import com.Zawfite1.Fixxaw.core.ui.PrimaryButton
import com.Zawfite1.Fixxaw.core.ui.SpectrumStrip
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import com.Zawfite1.Fixxaw.domain.model.StageResult
import com.Zawfite1.Fixxaw.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    stageIndex: Int,
    onGameOver: (StageResult) -> Unit,
    onMenu: () -> Unit,
    onTutorial: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(stageIndex) {
        viewModel.prepareStage(stageIndex)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.pause() }
    }

    GameContent(
        state = state,
        onAim = viewModel::aimAt,
        onCommit = viewModel::commitAim,
        onDrop = viewModel::drop,
        onTogglePolarity = viewModel::togglePolarity,
        onPause = viewModel::openPause,
        onResume = viewModel::closePause,
        onMenu = onMenu,
        onTutorial = onTutorial
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onAim: (Float, Float) -> Unit,
    onCommit: (Float, Float) -> Unit,
    onDrop: () -> Unit,
    onTogglePolarity: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit,
    onTutorial: () -> Unit
) {
    AppBackground(overlay = GameOverlay) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                GameHeader(state = state, onMenu = onMenu, onPause = onPause)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 172.dp)
                ) {
                    BoardCanvas(
                        state = state,
                        onAim = onAim,
                        onCommit = onCommit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            ControlBar(
                state = state,
                onDrop = onDrop,
                onTogglePolarity = onTogglePolarity,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 88.dp, start = 16.dp, end = 16.dp)
            )

            HudStrip(
                state = state,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp, start = 16.dp, end = 16.dp)
            )
        }

        if (state.paused) {
            PauseDialog(
                onResume = onResume,
                onTutorial = onTutorial,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    val nextName = spectrumName(state.nextRequired)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(color = Color(0x990A0A0F))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconAction(
            painterId = R.drawable.icon_home,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onMenu
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            SpectrumStrip(
                required = state.sequence,
                filledCount = state.filled,
                markersOn = state.markersOn,
                failedIndex = state.failedChip,
                stateLabel = stringResource(
                    R.string.sd_next_receiver,
                    stringResource(nextName),
                    state.filled,
                    state.sequence.size
                )
            )
        }
        IconAction(
            painterId = R.drawable.icon_pause,
            contentDescription = stringResource(R.string.cd_pause),
            onClick = onPause
        )
    }
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onDrop: () -> Unit,
    onTogglePolarity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val polarityLabel = if (state.polarity == Polarity.ATTRACT) {
        stringResource(R.string.attract)
    } else {
        stringResource(R.string.repel)
    }
    val polarityTint = if (state.polarity == Polarity.ATTRACT) AccentCyan else AccentMagenta
    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .shadow(elevation = 16.dp, shape = shape)
            .clip(shape)
            .background(color = Color(0xCC0A0A0F), shape = shape)
            .border(width = 1.dp, color = Color(0x1FFFFFFF), shape = shape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(color = polarityTint.copy(alpha = 0.14f), shape = RoundedCornerShape(18.dp))
                .border(
                    width = 1.dp,
                    color = polarityTint.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable { onTogglePolarity() }
                .semantics {
                    stateDescription = polarityLabel
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val thickness = size.minDimension * 0.16f
                drawLine(
                    color = polarityTint,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = thickness
                )
                if (state.polarity == Polarity.ATTRACT) {
                    drawLine(
                        color = polarityTint,
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = thickness
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = polarityLabel,
                style = MaterialTheme.typography.labelSmall,
                color = polarityTint
            )
        }

        PrimaryButton(
            text = stringResource(R.string.drop),
            onClick = onDrop,
            enabled = state.canDrop && !state.paused,
            height = 56.dp,
            corner = 18.dp,
            stateLabel = if (state.canDrop) {
                stringResource(R.string.sd_drop_ready)
            } else {
                stringResource(R.string.sd_drop_busy)
            },
            modifier = Modifier.weight(1f)
        )

        Column(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(color = Color(0x14FFFFFF), shape = RoundedCornerShape(18.dp))
                .border(width = 1.dp, color = Color(0x1FFFFFFF), shape = RoundedCornerShape(18.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.wellsLeft.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (state.wellsLeft > 0) TextPrimary else SurfaceFlat
            )
            Text(
                text = stringResource(R.string.label_wells),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun HudStrip(state: GameUiState, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(color = Color(0x9912121F), shape = shape)
            .border(width = 1.dp, color = Color(0x0FFFFFFF), shape = shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.label_score),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = state.scoreText,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.label_chain),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = stringResource(R.string.chain_value, state.chain),
                style = MaterialTheme.typography.titleMedium,
                color = AccentCyan,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = stringResource(R.string.label_integrity),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (index in 0 until state.maxIntegrity) {
                    val alive = index < state.integrity
                    Canvas(modifier = Modifier.size(10.dp)) {
                        val path = Path()
                        path.moveTo(size.width / 2f, 0f)
                        path.lineTo(size.width, size.height / 2f)
                        path.lineTo(size.width / 2f, size.height)
                        path.lineTo(0f, size.height / 2f)
                        path.close()
                        if (alive) {
                            drawPath(path = path, color = AccentCyan)
                        } else {
                            drawPath(
                                path = path,
                                color = SurfaceFlat,
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun spectrumName(value: SpectrumColor?): Int = when (value) {
    SpectrumColor.CYAN -> R.string.spectrum_cyan
    SpectrumColor.MAGENTA -> R.string.spectrum_magenta
    SpectrumColor.LIME -> R.string.spectrum_lime
    SpectrumColor.AMBER -> R.string.spectrum_amber
    SpectrumColor.VIOLET -> R.string.spectrum_violet
    null -> R.string.spectrum_cyan
}
