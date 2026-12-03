package com.Zawfite1.Fixxaw.data.local

import android.content.Context
import android.content.SharedPreferences

class PrismPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String, fallback: String): String = store.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        store.edit().putString(key, value).apply()
    }

    fun clearKeys(keys: List<String>) {
        val editor = store.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    companion object {
        private const val STORE_NAME = "prism_bounce_store"

        const val KEY_UNLOCKED_STAGES = "unlocked_stages"
        const val KEY_CURRENT_STAGE = "current_stage"
        const val KEY_STARS = "stage_stars"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_CHAIN = "best_chain"
        const val KEY_TOKENS = "prism_tokens"
        const val KEY_CATCHES = "correct_catches"

        const val KEY_POLARITY = "default_polarity"
        const val KEY_PREVIEW = "refraction_preview"
        const val KEY_SPEED = "orb_speed"
        const val KEY_MARKERS = "colour_markers"

        const val KEY_MISSION_PROGRESS = "mission_progress"
        const val KEY_MISSION_CLAIMED = "mission_claimed"

        const val KEY_SHARDS = "unlocked_shards"
        const val KEY_EQUIPPED = "equipped_shard"
    }
}
