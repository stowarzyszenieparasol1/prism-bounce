package com.Zawfite1.Fixxaw.presentation.game

import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.domain.model.GravityWell
import com.Zawfite1.Fixxaw.domain.model.Orb
import com.Zawfite1.Fixxaw.domain.model.Peg
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.model.Receiver
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import com.Zawfite1.Fixxaw.domain.model.StageResult

enum class GamePhase { LOADING, READY, FALLING, RESOLVING }

data class TrailPoint(val x: Float, val y: Float)

data class GameUiState(
    val stageIndex: Int = 1,
    val district: Int = 1,
    val phase: GamePhase = GamePhase.LOADING,
    val pegs: List<Peg> = emptyList(),
    val pegFlash: List<Float> = emptyList(),
    val receivers: List<Receiver> = emptyList(),
    val sequence: List<SpectrumColor> = emptyList(),
    val filled: Int = 0,
    val failedChip: Int = -1,
    val wells: List<GravityWell> = emptyList(),
    val wellsLeft: Int = 0,
    val wellBudget: Int = 0,
    val polarity: Polarity = Polarity.ATTRACT,
    val orb: Orb? = null,
    val trail: List<TrailPoint> = emptyList(),
    val aim: TrailPoint? = null,
    val preview: List<TrailPoint> = emptyList(),
    val integrity: Int = GameConfig.INTEGRITY,
    val maxIntegrity: Int = GameConfig.INTEGRITY,
    val score: Int = 0,
    val scoreText: String = "0",
    val chain: Int = 1,
    val highlightReceiver: Int = -1,
    val wrongReceiver: Int = -1,
    val markersOn: Boolean = false,
    val hintVisible: Boolean = true,
    val paused: Boolean = false
) {
    val canDrop: Boolean get() = phase == GamePhase.READY
    val nextRequired: SpectrumColor? get() = sequence.getOrNull(filled)
}

sealed interface GameEvent {
    data class Finished(val result: StageResult) : GameEvent
}
