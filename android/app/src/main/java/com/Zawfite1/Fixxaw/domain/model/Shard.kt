package com.Zawfite1.Fixxaw.domain.model

enum class ShardBonus { EXTRA_CHARGE, TOKEN_BOOST, WIDE_FIELD }

data class Shard(
    val id: Int,
    val color: SpectrumColor,
    val bonus: ShardBonus,
    val unlockStage: Int
)

data class CollectionState(
    val unlocked: Set<Int> = emptySet(),
    val equipped: Int = 0
)
