package com.Zawfite1.Fixxaw.presentation.tutorial

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Zawfite1.Fixxaw.R
import com.Zawfite1.Fixxaw.core.theme.AccentCyan
import com.Zawfite1.Fixxaw.core.theme.PanelOverlay
import com.Zawfite1.Fixxaw.core.theme.SurfaceFlat
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.PrimaryButton
import com.Zawfite1.Fixxaw.core.ui.ScreenHeader
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton

private const val STEP_COUNT = 4

@Composable
fun TutorialPanel(
    onBack: () -> Unit,
    onMenu: () -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(0) }

    AppBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.tutorial),
                onBack = onBack,
                subtitle = stringResource(R.string.tutorial_step_counter, step + 1, STEP_COUNT)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (index in 0 until STEP_COUNT) {
                    TutorialCard(
                        index = index,
                        active = index == step,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until STEP_COUNT) {
                    Box(
                        modifier = Modifier
                            .size(if (index == step) 10.dp else 7.dp)
                            .background(
                                color = if (index == step) AccentCyan else SurfaceFlat,
                                shape = CircleShape
                            )
                    )
                    if (index < STEP_COUNT - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = if (step < STEP_COUNT - 1) {
                    stringResource(R.string.next)
                } else {
                    stringResource(R.string.back)
                },
                onClick = {
                    if (step < STEP_COUNT - 1) {
                        step += 1
                    } else {
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TutorialCard(index: Int, active: Boolean, modifier: Modifier = Modifier) {
    val titleRes = when (index) {
        0 -> R.string.tutorial_step_1_title
        1 -> R.string.tutorial_step_2_title
        2 -> R.string.tutorial_step_3_title
        else -> R.string.tutorial_step_4_title
    }
    val bodyRes = when (index) {
        0 -> R.string.tutorial_step_1_body
        1 -> R.string.tutorial_step_2_body
        2 -> R.string.tutorial_step_3_body
        else -> R.string.tutorial_step_4_body
    }
    val spriteRes = when (index) {
        0 -> R.drawable.sprite_4
        1 -> R.drawable.sprite_2
        2 -> R.drawable.sprite_1
        else -> R.drawable.sprite_3
    }
    GlassCard(
        modifier = modifier,
        accent = if (active) AccentCyan.copy(alpha = 0.45f) else null
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(spriteRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) AccentCyan else TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(bodyRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}
