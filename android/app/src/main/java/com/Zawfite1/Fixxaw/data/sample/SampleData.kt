package com.Zawfite1.Fixxaw.data.sample

import com.Zawfite1.Fixxaw.domain.model.Mission
import com.Zawfite1.Fixxaw.domain.model.MissionReward
import com.Zawfite1.Fixxaw.domain.model.Shard
import com.Zawfite1.Fixxaw.domain.model.ShardBonus
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import com.Zawfite1.Fixxaw.domain.model.StageSpec

object SampleData {

    val stages: List<StageSpec> = listOf(
        StageSpec(1, 1, 5, 5, 3, 2, 3, 3),
        StageSpec(2, 1, 5, 6, 3, 2, 3, 3),
        StageSpec(3, 1, 5, 6, 3, 2, 3, 3),
        StageSpec(4, 2, 6, 6, 4, 3, 3, 3),
        StageSpec(5, 2, 6, 7, 4, 3, 3, 3),
        StageSpec(6, 2, 6, 7, 4, 3, 3, 3),
        StageSpec(7, 3, 7, 6, 5, 4, 2, 3),
        StageSpec(8, 3, 7, 7, 5, 4, 2, 3),
        StageSpec(9, 3, 7, 7, 5, 4, 2, 3),
        StageSpec(10, 4, 8, 6, 5, 5, 2, 3),
        StageSpec(11, 4, 8, 7, 5, 5, 2, 3),
        StageSpec(12, 4, 8, 7, 5, 5, 2, 3)
    )

    val shards: List<Shard> = listOf(
        Shard(1, SpectrumColor.CYAN, ShardBonus.EXTRA_CHARGE, 1),
        Shard(2, SpectrumColor.MAGENTA, ShardBonus.TOKEN_BOOST, 2),
        Shard(3, SpectrumColor.LIME, ShardBonus.WIDE_FIELD, 3),
        Shard(4, SpectrumColor.AMBER, ShardBonus.TOKEN_BOOST, 4),
        Shard(5, SpectrumColor.VIOLET, ShardBonus.WIDE_FIELD, 5),
        Shard(6, SpectrumColor.CYAN, ShardBonus.EXTRA_CHARGE, 6),
        Shard(7, SpectrumColor.MAGENTA, ShardBonus.WIDE_FIELD, 7),
        Shard(8, SpectrumColor.LIME, ShardBonus.EXTRA_CHARGE, 8),
        Shard(9, SpectrumColor.AMBER, ShardBonus.TOKEN_BOOST, 9),
        Shard(10, SpectrumColor.VIOLET, ShardBonus.WIDE_FIELD, 10),
        Shard(11, SpectrumColor.MAGENTA, ShardBonus.EXTRA_CHARGE, 11),
        Shard(12, SpectrumColor.CYAN, ShardBonus.TOKEN_BOOST, 12)
    )

    val missions: List<Mission> = listOf(
        Mission(1, 4, MissionReward.TOKENS, 120),
        Mission(2, 6, MissionReward.TOKENS, 180),
        Mission(3, 1, MissionReward.SHARD, 1),
        Mission(4, 20, MissionReward.TOKENS, 240),
        Mission(5, 1, MissionReward.SHARD, 1),
        Mission(6, 1000, MissionReward.TOKENS, 300)
    )

    fun stageAt(index: Int): StageSpec = stages[(index - 1).coerceIn(0, stages.size - 1)]

    fun shardAt(id: Int): Shard = shards[(id - 1).coerceIn(0, shards.size - 1)]
}
