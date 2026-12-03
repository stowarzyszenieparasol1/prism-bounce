package com.Zawfite1.Fixxaw.presentation.gameover

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.theme.AccentAmber
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.DangerRed
import com.Zawfite1.Fixxaw.core.theme.LossOverlay
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.theme.WinOverlay
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.GlowBox
import com.Zawfite1.Fixxaw.core.ui.PrimaryButton
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton
import com.Zawfite1.Fixxaw.core.ui.SpectrumStrip
import com.Zawfite1.Fixxaw.core.ui.StatCard
import com.Zawfite1.Fixxaw.domain.model.StageResult

@Composable
fun GameOverScreen(
    result: StageResult,
    onPlayAgain: () -> Unit,
    onNextStage: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        viewModel.bind(result)
    }

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onNextStage = onNextStage,
        onMenu = onMenu,
        onCollection = onCollection
    )
}

@Composable
private fun GameOverContent(
    result: StageResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onNextStage: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    val transition = rememberInfiniteTransition()
    val ringSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 7000))
    )
    val badgePulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Reverse
        )
    )
    val districtName = districtResource(result.district)

    AppBackground(overlay = if (result.cleared) WinOverlay else LossOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                GlowBox(
                    color = if (result.cleared) AccentCyan else DangerRed,
                    alpha = 0.22f,
                    modifier = Modifier.size(132.dp)
                ) {
                    Image(
                        painter = painterResource(
                            if (result.cleared) R.drawable.sprite_5 else R.drawable.sprite_1
                        ),
                        contentDescription = stringResource(
                            if (result.cleared) R.string.cd_shard else R.string.cd_orb
                        ),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(76.dp)
                            .scale(badgePulse)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .size(118.dp)
                        .rotate(ringSpin)
                ) {
                    drawArc(
                        color = if (result.cleared) {
                            AccentCyan.copy(alpha = 0.7f)
                        } else {
                            DangerRed.copy(alpha = 0.5f)
                        },
                        startAngle = 0f,
                        sweepAngle = 280f,
                        useCenter = false,
                        style = Stroke(width = 3f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(
                        if (result.cleared) R.string.result_sealed else R.string.result_fractured
                    ),
                    style = MaterialTheme.typography.displaySmall,
                    color = if (result.cleared) {
                        AccentMagenta.copy(alpha = 0.3f)
                    } else {
                        DangerRed.copy(alpha = 0.3f)
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.scale(1.03f)
                )
                Text(
                    text = stringResource(
                        if (result.cleared) R.string.result_sealed else R.string.result_fractured
                    ),
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (result.cleared) {
                    stringResource(
                        R.string.result_sealed_sub,
                        result.stageIndex,
                        stringResource(districtName)
                    )
                } else {
                    stringResource(R.string.result_fractured_sub)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            if (result.cleared) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.stars_earned, result.stars),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentAmber
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultStats(result = result, state = state)

            if (result.cleared && result.shardUnlocked > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = AccentAmber.copy(alpha = 0.35f),
                    onClick = onCollection
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.cd_shard),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.shard_reward_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(R.string.shard_reward_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SpectrumStrip(
                required = result.sequence,
                filledCount = result.matched.count { it },
                markersOn = false,
                chipSize = 30.dp,
                failedIndex = if (result.cleared) -1 else result.matched.count { it }
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (result.cleared && result.nextStageAvailable) {
                    SecondaryButton(
                        text = stringResource(R.string.next_stage),
                        onClick = onNextStage,
                        accent = AccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ResultStats(result: StageResult, state: GameOverUiState) {
    val visible = ArrayList<Triple<String, String, Color>>()
    if (result.score > 0) {
        visible.add(
            Triple(stringResource(R.string.label_score), state.scoreText, AccentCyan)
        )
    }
    if (result.bestChain > 1) {
        visible.add(
            Triple(
                stringResource(R.string.label_best_chain),
                stringResource(R.string.chain_value, result.bestChain),
                AccentMagenta
            )
        )
    }
    if (result.tokensAwarded > 0) {
        visible.add(
            Triple(stringResource(R.string.label_tokens), state.tokensText, AccentAmber)
        )
    }
    if (visible.size < 2) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        visible.forEach { entry ->
            StatCard(
                label = entry.first,
                value = entry.second,
                valueColor = entry.third,
                announce = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun districtResource(district: Int): Int = when (district) {
    1 -> R.string.district_1
    2 -> R.string.district_2
    3 -> R.string.district_3
    else -> R.string.district_4
}
