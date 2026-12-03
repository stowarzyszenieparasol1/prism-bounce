package com.Zawfite1.Fixxaw.domain.usecase

import com.Zawfite1.Fixxaw.domain.model.MissionEvent
import com.Zawfite1.Fixxaw.domain.model.MissionState
import kotlin.math.max

class UpdateMissionsUseCase {

    operator fun invoke(state: MissionState, event: MissionEvent): MissionState {
        val progress = state.progress.toMutableMap()
        when (event) {
            is MissionEvent.CorrectCatch -> bump(progress, MISSION_TRUE_DROPS, 1)
            is MissionEvent.ChainReached -> raise(progress, MISSION_LONG_CHAIN, event.chain)
            is MissionEvent.OrderedRun ->
                if (event.withoutFracture) raise(progress, MISSION_ORDERED_LIGHT, event.filled)
            is MissionEvent.StageCleared -> {
                if (event.onlyRepelWells) raise(progress, MISSION_PURE_REPULSION, 1)
                if (event.stageIndex == 6 && event.everyChargeLeft) {
                    raise(progress, MISSION_UNTOUCHED_FIELD, 1)
                }
            }
            is MissionEvent.TokensBanked -> raise(progress, MISSION_PRISM_VAULT, event.total)
        }
        return state.copy(progress = progress)
    }

    private fun bump(progress: MutableMap<Int, Int>, id: Int, amount: Int) {
        progress[id] = (progress[id] ?: 0) + amount
    }

    private fun raise(progress: MutableMap<Int, Int>, id: Int, value: Int) {
        progress[id] = max(progress[id] ?: 0, value)
    }

    companion object {
        const val MISSION_ORDERED_LIGHT = 1
        const val MISSION_LONG_CHAIN = 2
        const val MISSION_PURE_REPULSION = 3
        const val MISSION_TRUE_DROPS = 4
        const val MISSION_UNTOUCHED_FIELD = 5
        const val MISSION_PRISM_VAULT = 6
    }
}
