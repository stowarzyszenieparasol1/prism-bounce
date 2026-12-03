package com.Zawfite1.Fixxaw.data.repository

import com.Zawfite1.Fixxaw.data.local.PrismPreferences
import com.Zawfite1.Fixxaw.domain.model.CollectionState
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository

class CollectionRepositoryImpl(private val preferences: PrismPreferences) : CollectionRepository {

    override fun load(): CollectionState = CollectionState(
        unlocked = decodeSet(preferences.readString(PrismPreferences.KEY_SHARDS, "")),
        equipped = preferences.readInt(PrismPreferences.KEY_EQUIPPED, 0)
    )

    override fun save(state: CollectionState) {
        preferences.writeString(PrismPreferences.KEY_SHARDS, state.unlocked.joinToString(separator = ","))
        preferences.writeInt(PrismPreferences.KEY_EQUIPPED, state.equipped)
    }

    override fun reset() {
        preferences.clearKeys(
            listOf(
                PrismPreferences.KEY_SHARDS,
                PrismPreferences.KEY_EQUIPPED
            )
        )
    }

    private fun decodeSet(raw: String): Set<Int> {
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
}
