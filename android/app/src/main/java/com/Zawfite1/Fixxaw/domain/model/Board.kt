package com.Zawfite1.Fixxaw.domain.model

enum class Polarity { ATTRACT, REPEL }

enum class OrbSpeed { CALM, STANDARD }

data class Peg(val x: Float, val y: Float)

data class GravityWell(val x: Float, val y: Float, val polarity: Polarity, val radius: Float)

data class Receiver(val index: Int, val color: SpectrumColor, val left: Float, val width: Float)

data class Orb(val x: Float, val y: Float, val vx: Float, val vy: Float)

data class BoardSpec(
    val stageIndex: Int,
    val seed: Int,
    val pegs: List<Peg>,
    val receivers: List<Receiver>,
    val sequence: List<SpectrumColor>,
    val wellBudget: Int,
    val integrity: Int
)

data class SimulationStep(
    val orb: Orb,
    val hitPeg: Int,
    val settledReceiver: Int
)
