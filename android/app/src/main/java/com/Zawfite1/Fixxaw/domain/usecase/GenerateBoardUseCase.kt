package com.Zawfite1.Fixxaw.domain.usecase

import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.domain.model.BoardSpec
import com.Zawfite1.Fixxaw.domain.model.GravityWell
import com.Zawfite1.Fixxaw.domain.model.Orb
import com.Zawfite1.Fixxaw.domain.model.Peg
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.model.Receiver
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import com.Zawfite1.Fixxaw.domain.model.StageSpec
import kotlin.random.Random

class GenerateBoardUseCase(private val step: StepSimulationUseCase) {

    operator fun invoke(spec: StageSpec, seed: Int, wellBudget: Int): BoardSpec {
        var attempt = 0
        while (attempt < GameConfig.MAX_BOARD_ATTEMPTS) {
            val board = build(spec, seed + attempt * 31, wellBudget)
            val reached = reachableReceivers(board)
            val required = board.sequence.map { color ->
                board.receivers.first { it.color == color }.index
            }
            if (required.all { reached.contains(it) }) return board
            attempt++
        }
        return fallback(spec, seed, wellBudget)
    }

    private fun build(spec: StageSpec, seed: Int, wellBudget: Int): BoardSpec {
        val random = Random(seed)
        val pegs = ArrayList<Peg>()
        val usable = GameConfig.SIM_WIDTH - 2f * GameConfig.PEG_MARGIN
        val pitch = usable / spec.pegCols
        for (row in 0 until spec.pegRows) {
            val even = row % 2 == 0
            val count = if (even) spec.pegCols else spec.pegCols - 1
            for (column in 0 until count) {
                val baseX = GameConfig.PEG_MARGIN +
                    if (even) pitch * (column + 0.5f) else pitch * (column + 1f)
                val jitterX = (random.nextFloat() * 2f - 1f) * GameConfig.PEG_JITTER
                val jitterY = (random.nextFloat() * 2f - 1f) * (GameConfig.PEG_JITTER * 0.5f)
                pegs.add(Peg(baseX + jitterX, GameConfig.PEG_TOP + row * GameConfig.ROW_GAP + jitterY))
            }
        }

        val palette = SpectrumColor.take(spec.receiverCount).shuffled(random)
        val slot = GameConfig.SIM_WIDTH / spec.receiverCount
        val receivers = palette.mapIndexed { index, color ->
            Receiver(index, color, slot * index, slot)
        }

        val sequence = palette.shuffled(random).take(spec.sequenceLength)

        return BoardSpec(
            stageIndex = spec.index,
            seed = seed,
            pegs = pegs,
            receivers = receivers,
            sequence = sequence,
            wellBudget = wellBudget,
            integrity = spec.integrity
        )
    }

    private fun fallback(spec: StageSpec, seed: Int, wellBudget: Int): BoardSpec {
        val pegs = ArrayList<Peg>()
        val usable = GameConfig.SIM_WIDTH - 2f * GameConfig.PEG_MARGIN
        val pitch = usable / spec.pegCols
        for (row in 0 until spec.pegRows) {
            val even = row % 2 == 0
            val count = if (even) spec.pegCols else spec.pegCols - 1
            for (column in 0 until count) {
                val baseX = GameConfig.PEG_MARGIN +
                    if (even) pitch * (column + 0.5f) else pitch * (column + 1f)
                pegs.add(Peg(baseX, GameConfig.PEG_TOP + row * GameConfig.ROW_GAP))
            }
        }
        val palette = SpectrumColor.take(spec.receiverCount)
        val slot = GameConfig.SIM_WIDTH / spec.receiverCount
        val receivers = palette.mapIndexed { index, color -> Receiver(index, color, slot * index, slot) }
        return BoardSpec(
            stageIndex = spec.index,
            seed = seed,
            pegs = pegs,
            receivers = receivers,
            sequence = palette.take(spec.sequenceLength),
            wellBudget = wellBudget,
            integrity = spec.integrity
        )
    }

    private fun reachableReceivers(board: BoardSpec): Set<Int> {
        val result = HashSet<Int>()
        val samples = GameConfig.SOLVABILITY_SAMPLES
        val wellSlots = GameConfig.SOLVABILITY_WELLS
        for (entry in 0 until samples) {
            val x = 12f + 76f * entry / (samples - 1).toFloat()
            for (slot in 0 until wellSlots) {
                val wells = when (slot) {
                    0 -> emptyList()
                    else -> listOf(
                        GravityWell(
                            x = 18f + 64f * (slot - 1) / (wellSlots - 2).toFloat(),
                            y = 74f,
                            polarity = if (slot % 2 == 0) Polarity.ATTRACT else Polarity.REPEL,
                            radius = GameConfig.WELL_RADIUS
                        )
                    )
                }
                val landed = dropVirtual(board, x, wells)
                if (landed >= 0) result.add(landed)
            }
        }
        return result
    }

    private fun dropVirtual(board: BoardSpec, entryX: Float, wells: List<GravityWell>): Int {
        var orb = Orb(entryX, GameConfig.FUNNEL_Y, 0f, GameConfig.DROP_SPEED)
        val dt = GameConfig.STEP_SECONDS / GameConfig.SUB_STEPS
        var ticks = 0
        while (ticks < 4000) {
            val result = step(orb, board, wells, dt, 0f, null)
            orb = result.orb
            if (result.settledReceiver >= 0) return result.settledReceiver
            ticks++
        }
        return -1
    }
}
