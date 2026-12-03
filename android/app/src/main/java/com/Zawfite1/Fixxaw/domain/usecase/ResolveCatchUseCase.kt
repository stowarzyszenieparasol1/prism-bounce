package com.Zawfite1.Fixxaw.domain.usecase

import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import kotlin.math.min

data class CatchOutcome(
    val matched: Boolean,
    val score: Int,
    val chain: Int,
    val wellsLeft: Int,
    val filled: Int,
    val integrity: Int
)

class ResolveCatchUseCase {

    operator fun invoke(
        caught: SpectrumColor,
        required: SpectrumColor,
        chain: Int,
        score: Int,
        wellsLeft: Int,
        wellBudget: Int,
        filled: Int,
        integrity: Int
    ): CatchOutcome {
        if (caught != required) {
            return CatchOutcome(
                matched = false,
                score = score,
                chain = 1,
                wellsLeft = wellsLeft,
                filled = filled,
                integrity = integrity - 1
            )
        }
        val nextChain = chain + 1
        return CatchOutcome(
            matched = true,
            score = score + GameConfig.SCORE_PER_CATCH * nextChain,
            chain = nextChain,
            wellsLeft = min(wellBudget, wellsLeft + 1),
            filled = filled + 1,
            integrity = integrity
        )
    }
}
