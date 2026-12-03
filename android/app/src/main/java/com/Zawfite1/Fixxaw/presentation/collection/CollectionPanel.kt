package com.Zawfite1.Fixxaw.presentation.collection

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.Zawfite1.Fixxaw.core.theme.PanelOverlay
import com.Zawfite1.Fixxaw.core.theme.TextMuted
import com.Zawfite1.Fixxaw.core.theme.TextPrimary
import com.Zawfite1.Fixxaw.core.theme.TextSecondary
import com.Zawfite1.Fixxaw.core.theme.spectrumColor
import com.Zawfite1.Fixxaw.core.ui.AppBackground
import com.Zawfite1.Fixxaw.core.ui.GlassCard
import com.Zawfite1.Fixxaw.core.ui.ScreenHeader
import com.Zawfite1.Fixxaw.core.ui.SecondaryButton
import com.Zawfite1.Fixxaw.domain.model.ShardBonus

@Composable
fun CollectionPanel(onBack: () -> Unit) {
    val viewModel: CollectionViewModel = viewModel(factory = appViewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    CollectionContent(
        state = state,
        onBack = onBack,
        onSelect = viewModel::select,
        onEquip = viewModel::equip
    )
}

@Composable
private fun CollectionContent(
    state: CollectionUiState,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
    onEquip: (Int) -> Unit
) {
    val selected = state.shards.firstOrNull { it.id == state.selected }

    AppBackground(overlay = PanelOverlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.collection_title),
                onBack = onBack,
                subtitle = stringResource(R.string.shards_of, state.unlockedCount, state.total)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (state.unlockedCount == 0) {
                Text(
                    text = stringResource(R.string.collection_empty),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (column in 0 until 3) {
                            val index = row * 3 + column
                            val shard = state.shards.getOrNull(index)
                            if (shard == null) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                ShardTile(
                                    shard = shard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = { onSelect(shard.id) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selected != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = spectrumColor(selected.color).copy(alpha = 0.4f)
                ) {
                    Text(
                        text = stringResource(shardNameResource(selected.id)),
                        style = MaterialTheme.typography.labelMedium,
                        color = spectrumColor(selected.color)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(shardLoreResource(selected.id)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(bonusResource(selected.bonus)),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentAmber
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(
                        text = if (selected.equipped) {
                            stringResource(R.string.equipped)
                        } else {
                            stringResource(R.string.equip)
                        },
                        onClick = { onEquip(selected.id) },
                        accent = if (selected.equipped) AccentCyan else TextPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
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
private fun ShardTile(
    shard: ShardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = spectrumColor(shard.color)
    val shape = RoundedCornerShape(16.dp)
    val stateText = when {
        shard.equipped -> stringResource(R.string.equipped)
        shard.unlocked -> stringResource(R.string.sd_cleared)
        else -> stringResource(R.string.sd_locked)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                color = if (shard.unlocked) tint.copy(alpha = 0.1f) else Color(0x0AFFFFFF),
                shape = shape
            )
            .border(
                width = if (shard.equipped) 2.dp else 1.dp,
                color = if (shard.equipped) AccentCyan else Color(0x14FFFFFF),
                shape = shape
            )
            .clickable { onClick() }
            .semantics { stateDescription = stateText }
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = stringResource(R.string.cd_shard),
            contentScale = ContentScale.Fit,
            colorFilter = if (shard.unlocked) {
                ColorFilter.tint(tint, BlendMode.Modulate)
            } else {
                null
            },
            modifier = Modifier
                .size(38.dp)
                .alpha(if (shard.unlocked) 1f else 0.14f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (shard.unlocked) {
                stringResource(shardNameResource(shard.id))
            } else {
                stringResource(R.string.unlock_condition, shard.unlockStage)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (shard.unlocked) TextPrimary else TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

private fun shardNameResource(id: Int): Int = when (id) {
    1 -> R.string.shard_1
    2 -> R.string.shard_2
    3 -> R.string.shard_3
    4 -> R.string.shard_4
    5 -> R.string.shard_5
    6 -> R.string.shard_6
    7 -> R.string.shard_7
    8 -> R.string.shard_8
    9 -> R.string.shard_9
    10 -> R.string.shard_10
    11 -> R.string.shard_11
    else -> R.string.shard_12
}

private fun shardLoreResource(id: Int): Int = when (id) {
    1 -> R.string.shard_lore_1
    2 -> R.string.shard_lore_2
    3 -> R.string.shard_lore_3
    4 -> R.string.shard_lore_4
    5 -> R.string.shard_lore_5
    6 -> R.string.shard_lore_6
    7 -> R.string.shard_lore_7
    8 -> R.string.shard_lore_8
    9 -> R.string.shard_lore_9
    10 -> R.string.shard_lore_10
    11 -> R.string.shard_lore_11
    else -> R.string.shard_lore_12
}

private fun bonusResource(bonus: ShardBonus): Int = when (bonus) {
    ShardBonus.EXTRA_CHARGE -> R.string.bonus_extra_charge
    ShardBonus.TOKEN_BOOST -> R.string.bonus_token_boost
    ShardBonus.WIDE_FIELD -> R.string.bonus_wide_field
}
