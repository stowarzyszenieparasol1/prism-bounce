package com.Zawfite1.Fixxaw.presentation.levelmap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.theme.AccentAmber
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentLime
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.AccentViolet
import com.Zawfite1.Fixxaw.core.theme.PanelOverlay
import com.Zawfite1.Fixxaw.core.theme.TextMuted
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.LockGlyph
import com.Zawfite1.Fixxaw.core.ui.ScreenHeader
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton

@Composable
fun LevelMapPanel(
    onBack: () -> Unit,
    onStage: (Int) -> Unit
) {
    val viewModel: LevelMapViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    LevelMapContent(state = state, onBack = onBack, onStage = onStage)
}

@Composable
private fun LevelMapContent(
    state: LevelMapUiState,
    onBack: () -> Unit,
    onStage: (Int) -> Unit
) {
    var lockedNotice by rememberSaveable { mutableIntStateOf(0) }

    AppBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.level_map_title),
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(8.dp))

            for (district in 1..4) {
                DistrictBand(
                    district = district,
                    state = state,
                    modifier = Modifier.weight(1f),
                    onStage = { stage ->
                        if (stage <= state.unlockedStages) {
                            lockedNotice = 0
                            onStage(stage)
                        } else {
                            lockedNotice = state.unlockedStages
                        }
                    }
                )
            }

            if (lockedNotice > 0) {
                Text(
                    text = stringResource(R.string.locked_gate, lockedNotice),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentAmber,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DistrictBand(
    district: Int,
    state: LevelMapUiState,
    onStage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = districtTint(district)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color = tint)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(districtResource(district)),
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
            ) {
                drawLine(
                    color = tint.copy(alpha = 0.3f),
                    start = Offset(size.width * 0.16f, size.height / 2f),
                    end = Offset(size.width * 0.84f, size.height / 2f),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (offset in 0 until 3) {
                    val stage = (district - 1) * 3 + offset + 1
                    StageNode(
                        stage = stage,
                        tint = tint,
                        unlocked = stage <= state.unlockedStages,
                        current = stage == state.currentStage,
                        stars = state.stars[stage] ?: 0,
                        onClick = { onStage(stage) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StageNode(
    stage: Int,
    tint: Color,
    unlocked: Boolean,
    current: Boolean,
    stars: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val stateText = if (unlocked) {
        if (current) stringResource(R.string.sd_current) else stringResource(R.string.sd_cleared)
    } else {
        stringResource(R.string.sd_locked)
    }
    Column(
        modifier = Modifier
            .size(72.dp)
            .clip(shape)
            .background(
                color = if (unlocked) tint.copy(alpha = 0.14f) else Color(0x0AFFFFFF),
                shape = shape
            )
            .border(
                width = if (current) 2.dp else 1.dp,
                color = if (unlocked) tint.copy(alpha = 0.7f) else Color(0x14FFFFFF),
                shape = shape
            )
            .clickable { onClick() }
            .semantics { stateDescription = stateText },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!unlocked) {
            LockGlyph(tint = TextMuted, glyphSize = 20.dp)
        } else if (current) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_orb),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        } else {
            Text(
                text = stage.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }
        if (unlocked && stars > 0) {
            Text(
                text = stringResource(R.string.progress_fraction, stars, 3),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

private fun districtTint(district: Int): Color = when (district) {
    1 -> AccentCyan
    2 -> AccentLime
    3 -> AccentMagenta
    else -> AccentViolet
}

private fun districtResource(district: Int): Int = when (district) {
    1 -> R.string.district_1
    2 -> R.string.district_2
    3 -> R.string.district_3
    else -> R.string.district_4
}
