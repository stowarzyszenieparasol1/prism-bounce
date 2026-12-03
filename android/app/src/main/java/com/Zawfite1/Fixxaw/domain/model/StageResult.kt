package com.Zawfite1.Fixxaw.domain.model

data class StageResult(
    val stageIndex: Int,
    val district: Int,
    val cleared: Boolean,
    val score: Int,
    val bestChain: Int,
    val tokensAwarded: Int,
    val stars: Int,
    val fractures: Int,
    val shardUnlocked: Int,
    val sequence: List<SpectrumColor>,
    val matched: List<Boolean>,
    val nextStageAvailable: Boolean
)
