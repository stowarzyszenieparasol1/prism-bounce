package com.Zawfite1.Fixxaw.data.repository

import com.Zawfite1.Fixxaw.data.local.PrismPreferences
import com.Zawfite1.Fixxaw.domain.model.MissionState
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository

class MissionRepositoryImpl(private val preferences: PrismPreferences) : MissionRepository {

    override fun load(): MissionState = MissionState(
        progress = decodeMap(preferences.readString(PrismPreferences.KEY_MISSION_PROGRESS, "")),
        claimed = decodeSet(preferences.readString(PrismPreferences.KEY_MISSION_CLAIMED, ""))
    )

    override fun save(state: MissionState) {
        preferences.writeString(PrismPreferences.KEY_MISSION_PROGRESS, encodeMap(state.progress))
        preferences.writeString(PrismPreferences.KEY_MISSION_CLAIMED, encodeSet(state.claimed))
    }

    override fun reset() {
        preferences.clearKeys(
            listOf(
                PrismPreferences.KEY_MISSION_PROGRESS,
                PrismPreferences.KEY_MISSION_CLAIMED
            )
        )
    }

    private fun encodeMap(values: Map<Int, Int>): String =
        values.entries.joinToString(separator = ",") { entry -> entry.key.toString() + ":" + entry.value }

    private fun decodeMap(raw: String): Map<Int, Int> {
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

    private fun encodeSet(values: Set<Int>): String = values.joinToString(separator = ",")

    private fun decodeSet(raw: String): Set<Int> {
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
}
