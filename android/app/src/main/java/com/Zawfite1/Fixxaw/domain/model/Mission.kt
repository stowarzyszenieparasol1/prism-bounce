package com.Zawfite1.Fixxaw.domain.model

enum class MissionReward { TOKENS, SHARD }

data class Mission(
    val id: Int,
    val goal: Int,
    val reward: MissionReward,
    val rewardAmount: Int
)

data class MissionState(
    val progress: Map<Int, Int> = emptyMap(),
    val claimed: Set<Int> = emptySet()
)

sealed interface MissionEvent {
    data object CorrectCatch : MissionEvent
    data class ChainReached(val chain: Int) : MissionEvent
    data class OrderedRun(val filled: Int, val withoutFracture: Boolean) : MissionEvent
    data class StageCleared(
        val stageIndex: Int,
        val onlyRepelWells: Boolean,
        val everyChargeLeft: Boolean
    ) : MissionEvent
    data class TokensBanked(val total: Int) : MissionEvent
}
