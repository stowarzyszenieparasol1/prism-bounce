package com.Zawfite1.Fixxaw.data.repository

import com.Zawfite1.Fixxaw.data.local.PrismPreferences
import com.Zawfite1.Fixxaw.domain.model.PlayerProgress
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val preferences: PrismPreferences) : ProgressRepository {

    override fun load(): PlayerProgress = PlayerProgress(
        unlockedStages = preferences.readInt(PrismPreferences.KEY_UNLOCKED_STAGES, 1),
        currentStage = preferences.readInt(PrismPreferences.KEY_CURRENT_STAGE, 1),
        stars = decodeStars(preferences.readString(PrismPreferences.KEY_STARS, "")),
        bestScore = preferences.readInt(PrismPreferences.KEY_BEST_SCORE, 0),
        bestChain = preferences.readInt(PrismPreferences.KEY_BEST_CHAIN, 0),
        tokens = preferences.readInt(PrismPreferences.KEY_TOKENS, 0),
        correctCatches = preferences.readInt(PrismPreferences.KEY_CATCHES, 0)
    )

    override fun save(progress: PlayerProgress) {
        preferences.writeInt(PrismPreferences.KEY_UNLOCKED_STAGES, progress.unlockedStages)
        preferences.writeInt(PrismPreferences.KEY_CURRENT_STAGE, progress.currentStage)
        preferences.writeString(PrismPreferences.KEY_STARS, encodeStars(progress.stars))
        preferences.writeInt(PrismPreferences.KEY_BEST_SCORE, progress.bestScore)
        preferences.writeInt(PrismPreferences.KEY_BEST_CHAIN, progress.bestChain)
        preferences.writeInt(PrismPreferences.KEY_TOKENS, progress.tokens)
        preferences.writeInt(PrismPreferences.KEY_CATCHES, progress.correctCatches)
    }

    override fun reset() {
        preferences.clearKeys(
            listOf(
                PrismPreferences.KEY_UNLOCKED_STAGES,
                PrismPreferences.KEY_CURRENT_STAGE,
                PrismPreferences.KEY_STARS,
                PrismPreferences.KEY_BEST_SCORE,
                PrismPreferences.KEY_BEST_CHAIN,
                PrismPreferences.KEY_TOKENS,
                PrismPreferences.KEY_CATCHES
            )
        )
    }

    private fun encodeStars(stars: Map<Int, Int>): String =
        stars.entries.joinToString(separator = ",") { entry -> entry.key.toString() + ":" + entry.value }

    private fun decodeStars(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = HashMap<Int, Int>()
        raw.split(",").forEach { part ->
            val pieces = part.split(":")
            if (pieces.size == 2) {
                val key = pieces[0].toIntOrNull()
                val value = pieces[1].toIntOrNull()
                if (key != null && value != null) result[key] = value
            }
        }
        return result
    }
}
