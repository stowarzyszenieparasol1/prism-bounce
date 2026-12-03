package com.Zawfite1.Fixxaw.domain.usecase

import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.domain.model.CollectionState
import com.Zawfite1.Fixxaw.domain.model.PlayerProgress
import com.Zawfite1.Fixxaw.domain.model.ShardBonus
import com.Zawfite1.Fixxaw.domain.model.StageSpec
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class AwardOutcome(
    val progress: PlayerProgress,
    val collection: CollectionState,
    val stars: Int,
    val tokensAwarded: Int,
    val shardUnlocked: Int,
    val nextStageAvailable: Boolean
)

class AwardStageUseCase {

    operator fun invoke(
        progress: PlayerProgress,
        collection: CollectionState,
        equippedBonus: ShardBonus?,
        stage: StageSpec,
        cleared: Boolean,
        score: Int,
        bestChain: Int,
        fractures: Int,
        correctCatches: Int
    ): AwardOutcome {
        val stars = if (!cleared) 0 else when (fractures) {
            0 -> 3
            1 -> 2
            else -> 1
        }
        val rawTokens = if (cleared) {
            GameConfig.TOKENS_BASE + GameConfig.TOKENS_PER_STAGE * stage.index
        } else {
            0
        }
        val boosted = if (equippedBonus == ShardBonus.TOKEN_BOOST) {
            (rawTokens * GameConfig.TOKEN_BOOST).roundToInt()
        } else {
            rawTokens
        }
        val totalScore = score + stars * GameConfig.STAR_BONUS

        val starMap = progress.stars.toMutableMap()
        if (stars > 0) starMap[stage.index] = max(starMap[stage.index] ?: 0, stars)

        val unlockedStages = if (cleared) {
            max(progress.unlockedStages, min(stage.index + 1, GameConfig.TOTAL_STAGES))
        } else {
            progress.unlockedStages
        }
        val nextStage = if (cleared && stage.index < GameConfig.TOTAL_STAGES) {
            stage.index + 1
        } else {
            stage.index
        }

        val shardUnlocked = if (cleared && !collection.unlocked.contains(stage.index) &&
            stage.index <= GameConfig.TOTAL_SHARDS
        ) {
            stage.index
        } else {
            0
        }
        val newCollection = if (shardUnlocked > 0) {
            collection.copy(unlocked = collection.unlocked + shardUnlocked)
        } else {
            collection
        }

        val newProgress = progress.copy(
            unlockedStages = unlockedStages,
            currentStage = nextStage,
            stars = starMap,
            bestScore = max(progress.bestScore, totalScore),
            bestChain = max(progress.bestChain, bestChain),
            tokens = progress.tokens + boosted,
            correctCatches = progress.correctCatches + correctCatches
        )

        return AwardOutcome(
            progress = newProgress,
            collection = newCollection,
            stars = stars,
            tokensAwarded = boosted,
            shardUnlocked = shardUnlocked,
            nextStageAvailable = cleared && stage.index < GameConfig.TOTAL_STAGES
        )
    }
}
