package com.Zawfite1.Fixxaw.presentation.menu

import com.Zawfite1.Fixxaw.core.config.GameConfig

data class MenuUiState(
    val currentStage: Int = 1,
    val district: Int = 1,
    val clearedStages: Int = 0,
    val totalStages: Int = GameConfig.TOTAL_STAGES,
    val unlockedShards: Int = 0,
    val totalShards: Int = GameConfig.TOTAL_SHARDS,
    val missionsReady: Int = 0,
    val bestScore: Int = 0,
    val bestScoreText: String = "",
    val tokens: Int = 0,
    val tokensText: String = "",
    val bestChain: Int = 0,
    val stageProgress: Float = 0f
)
