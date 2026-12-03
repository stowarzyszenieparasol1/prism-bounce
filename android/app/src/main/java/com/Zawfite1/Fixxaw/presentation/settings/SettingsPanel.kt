package com.Zawfite1.Fixxaw.presentation.settings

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.AccentMagenta
import com.Zawfite1.Fixxaw.core.theme.DangerRed
import com.Zawfite1.Fixxaw.core.theme.PanelOverlay
import com.Zawfite1.Fixxaw.core.theme.SurfaceRaised
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.ScreenHeader
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton
import com.Zawfite1.Fixxaw.domain.model.OrbSpeed
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    SettingsContent(
        state = state,
        onBack = onBack,
        onPolarity = viewModel::setPolarity,
        onPreview = viewModel::setPreview,
        onSpeed = viewModel::setSpeed,
        onMarkers = viewModel::setMarkers,
        onAskReset = viewModel::askReset,
        onCancelReset = viewModel::cancelReset,
        onConfirmReset = viewModel::confirmReset
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onPolarity: (Polarity) -> Unit,
    onPreview: (Boolean) -> Unit,
    onSpeed: (OrbSpeed) -> Unit,
    onMarkers: (Boolean) -> Unit,
    onAskReset: () -> Unit,
    onCancelReset: () -> Unit,
    onConfirmReset: () -> Unit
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
                title = stringResource(R.string.settings_title),
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingRow(
                    title = stringResource(R.string.setting_polarity),
                    caption = stringResource(R.string.setting_polarity_caption),
                    stateText = if (state.settings.defaultPolarity == Polarity.ATTRACT) {
                        stringResource(R.string.attract)
                    } else {
                        stringResource(R.string.repel)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = stringResource(R.string.attract),
                            onClick = { onPolarity(Polarity.ATTRACT) },
                            accent = if (state.settings.defaultPolarity == Polarity.ATTRACT) {
                                AccentCyan
                            } else {
                                TextSecondary
                            },
                            modifier = Modifier.width(104.dp)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.repel),
                            onClick = { onPolarity(Polarity.REPEL) },
                            accent = if (state.settings.defaultPolarity == Polarity.REPEL) {
                                AccentMagenta
                            } else {
                                TextSecondary
                            },
                            modifier = Modifier.width(96.dp)
                        )
                    }
                }

                SettingRow(
                    title = stringResource(R.string.setting_preview),
                    caption = stringResource(R.string.setting_preview_caption),
                    stateText = if (state.settings.refractionPreview) {
                        stringResource(R.string.state_on)
                    } else {
                        stringResource(R.string.state_off)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Switch(
                        checked = state.settings.refractionPreview,
                        onCheckedChange = onPreview,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentCyan,
                            checkedTrackColor = AccentCyan.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceRaised
                        )
                    )
                }

                SettingRow(
                    title = stringResource(R.string.setting_speed),
                    caption = stringResource(R.string.setting_speed_caption),
                    stateText = if (state.settings.orbSpeed == OrbSpeed.CALM) {
                        stringResource(R.string.speed_calm)
                    } else {
                        stringResource(R.string.speed_standard)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = stringResource(R.string.speed_calm),
                            onClick = { onSpeed(OrbSpeed.CALM) },
                            accent = if (state.settings.orbSpeed == OrbSpeed.CALM) {
                                AccentCyan
                            } else {
                                TextSecondary
                            },
                            modifier = Modifier.width(84.dp)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.speed_standard),
                            onClick = { onSpeed(OrbSpeed.STANDARD) },
                            accent = if (state.settings.orbSpeed == OrbSpeed.STANDARD) {
                                AccentCyan
                            } else {
                                TextSecondary
                            },
                            modifier = Modifier.width(116.dp)
                        )
                    }
                }

                SettingRow(
                    title = stringResource(R.string.setting_markers),
                    caption = stringResource(R.string.setting_markers_caption),
                    stateText = if (state.settings.colorMarkers) {
                        stringResource(R.string.state_on)
                    } else {
                        stringResource(R.string.state_off)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Switch(
                        checked = state.settings.colorMarkers,
                        onCheckedChange = onMarkers,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentMagenta,
                            checkedTrackColor = AccentMagenta.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceRaised
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.reset_progress),
                onClick = onAskReset,
                accent = DangerRed,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.confirmReset) {
            ConfirmResetDialog(
                onConfirm = onConfirmReset,
                onCancel = onCancelReset
            )
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    caption: String,
    stateText: String,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics { stateDescription = stateText }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(contentAlignment = Alignment.Center) {
                control()
            }
        }
    }
}
