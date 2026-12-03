package com.Zawfite1.Fixxaw.presentation.menu

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.Zawfite1.Fixxaw.core.theme.BackgroundBase
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.GlassBorder
import com.Zawfite1.Fixxaw.core.theme.MenuOverlay
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.GlowBox
import com.Zawfite1.Fixxaw.core.ui.PlayGlyph
import com.Zawfite1.Fixxaw.core.ui.StarGlyph
import com.Zawfite1.Fixxaw.core.ui.PrimaryButton
import com.Zawfite1.Fixxaw.core.ui.ProgressTrack
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton
import com.Zawfite1.Fixxaw.core.ui.StatCard

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = onPlay,
        onLevels = onLevels,
        onCollection = onCollection,
        onMissions = onMissions,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition()
    val ctaPulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400),
            repeatMode = RepeatMode.Reverse
        )
    )

    AppBackground(overlay = MenuOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            MenuHeader(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            HeroStrip(state = state)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    accent = AccentCyan.copy(alpha = 0.28f),
                    onClick = onLevels
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_receiver),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.levels),
                        style = MaterialTheme.typography.titleSmall,
                        color = AccentCyan
                    )
                    Text(
                        text = stringResource(
                            R.string.cleared_of,
                            state.clearedStages,
                            state.totalStages
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        accent = AccentMagenta.copy(alpha = 0.28f),
                        onClick = onCollection
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.cd_shard),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = stringResource(R.string.collection),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(
                                R.string.shards_of,
                                state.unlockedShards,
                                state.totalShards
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        accent = AccentAmber.copy(alpha = 0.28f),
                        onClick = onMissions
                    ) {
                        StarGlyph(tint = AccentAmber, glyphSize = 22.dp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = stringResource(R.string.missions),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.missions_ready, state.missionsReady),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (state.bestScore > 0 && state.tokens > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.label_best_score),
                        value = state.bestScoreText,
                        valueColor = AccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.label_prism_tokens),
                        value = state.tokensText,
                        valueColor = AccentAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = { onPlay(state.currentStage) },
                leadingGlyph = { PlayGlyph(tint = BackgroundBase, glyphSize = 22.dp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(ctaPulse)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.tutorial),
                    onClick = onTutorial,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MenuHeader(state: MenuUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.cd_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.title_app),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.menu_subtitle, state.district),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Row(
            modifier = Modifier
                .height(34.dp)
                .background(
                    color = Color(0x0DFFFFFF),
                    shape = RoundedCornerShape(17.dp)
                )
                .border(width = 1.dp, color = GlassBorder, shape = RoundedCornerShape(17.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color = AccentAmber, shape = CircleShape)
            )
            Text(
                text = state.tokensText,
                style = MaterialTheme.typography.titleMedium,
                color = AccentAmber
            )
        }
    }
}

@Composable
private fun HeroStrip(state: MenuUiState) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        accent = AccentCyan.copy(alpha = 0.22f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowBox(
                color = AccentCyan,
                alpha = 0.2f,
                modifier = Modifier.size(96.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_orb),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(
                        R.string.stage_progress,
                        state.currentStage,
                        state.totalStages
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProgressTrack(progress = state.stageProgress)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.best_chain, state.bestChain),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
