package com.Zawfite1.Fixxaw.domain.model

data class PlayerProgress(
    val unlockedStages: Int = 1,
    val currentStage: Int = 1,
    val stars: Map<Int, Int> = emptyMap(),
    val bestScore: Int = 0,
    val bestChain: Int = 0,
    val tokens: Int = 0,
    val correctCatches: Int = 0
) {
    val clearedStages: Int get() = stars.count { it.value > 0 }
    val totalStars: Int get() = stars.values.sum()
}
