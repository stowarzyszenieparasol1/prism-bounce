package com.Zawfite1.Fixxaw.presentation.missions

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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.Zawfite1.Fixxaw.core.theme.PanelOverlay
import com.Zawfite1.Fixxaw.core.theme.TextMuted
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.ProgressTrack
import com.Zawfite1.Fixxaw.core.ui.ScreenHeader
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton
import com.Zawfite1.Fixxaw.domain.model.MissionReward

@Composable
fun MissionsPanel(onBack: () -> Unit) {
    val viewModel: MissionsViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    MissionsContent(state = state, onBack = onBack, onClaim = viewModel::claim)
}

@Composable
private fun MissionsContent(
    state: MissionsUiState,
    onBack: () -> Unit,
    onClaim: (Int) -> Unit
) {
    AppBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.missions_title),
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (state.allClaimed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.missions_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.missions.forEach { mission ->
                        MissionCard(
                            mission = mission,
                            onClaim = onClaim,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionUi,
    onClaim: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stateText = when {
        mission.claimed -> stringResource(R.string.claimed)
        mission.complete -> stringResource(R.string.claim)
        else -> stringResource(R.string.progress_fraction, mission.current, mission.goal)
    }
    val accent = when {
        mission.claimed -> null
        mission.complete -> AccentAmber.copy(alpha = 0.7f)
        else -> null
    }
    GlassCard(
        modifier = modifier.semantics { stateDescription = stateText },
        accent = accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(missionTitleResource(mission.id)),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (mission.claimed) TextMuted else TextPrimary
                )
                Text(
                    text = stringResource(missionBodyResource(mission.id)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (mission.reward == MissionReward.TOKENS) {
                    stringResource(R.string.reward_tokens, mission.rewardAmount)
                } else {
                    stringResource(R.string.reward_shard)
                },
                style = MaterialTheme.typography.labelSmall,
                color = AccentAmber
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                ProgressTrack(progress = mission.fraction)
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (mission.claimed) {
                Text(
                    text = stringResource(R.string.claimed),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            } else if (mission.complete) {
                SecondaryButton(
                    text = stringResource(R.string.claim),
                    onClick = { onClaim(mission.id) },
                    accent = AccentAmber,
                    height = 48.dp,
                    modifier = Modifier.width(104.dp)
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.progress_fraction,
                        mission.current,
                        mission.goal
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan
                )
            }
        }
    }
}

private fun missionTitleResource(id: Int): Int = when (id) {
    1 -> R.string.mission_1_title
    2 -> R.string.mission_2_title
    3 -> R.string.mission_3_title
    4 -> R.string.mission_4_title
    5 -> R.string.mission_5_title
    else -> R.string.mission_6_title
}

private fun missionBodyResource(id: Int): Int = when (id) {
    1 -> R.string.mission_1_body
    2 -> R.string.mission_2_body
    3 -> R.string.mission_3_body
    4 -> R.string.mission_4_body
    5 -> R.string.mission_5_body
    else -> R.string.mission_6_body
}
