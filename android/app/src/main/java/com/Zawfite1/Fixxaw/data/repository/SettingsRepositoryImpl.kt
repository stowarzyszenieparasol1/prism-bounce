package com.Zawfite1.Fixxaw.data.repository

import com.Zawfite1.Fixxaw.data.local.PrismPreferences
import com.Zawfite1.Fixxaw.domain.model.GameSettings
import com.Zawfite1.Fixxaw.domain.model.OrbSpeed
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val preferences: PrismPreferences) : SettingsRepository {

    override fun load(): GameSettings = GameSettings(
        defaultPolarity = if (preferences.readBoolean(PrismPreferences.KEY_POLARITY, true)) {
            Polarity.ATTRACT
        } else {
            Polarity.REPEL
        },
        refractionPreview = preferences.readBoolean(PrismPreferences.KEY_PREVIEW, true),
        orbSpeed = if (preferences.readBoolean(PrismPreferences.KEY_SPEED, false)) {
            OrbSpeed.CALM
        } else {
            OrbSpeed.STANDARD
        },
        colorMarkers = preferences.readBoolean(PrismPreferences.KEY_MARKERS, false)
    )

    override fun save(settings: GameSettings) {
        preferences.writeBoolean(
            PrismPreferences.KEY_POLARITY,
            settings.defaultPolarity == Polarity.ATTRACT
        )
        preferences.writeBoolean(PrismPreferences.KEY_PREVIEW, settings.refractionPreview)
        preferences.writeBoolean(PrismPreferences.KEY_SPEED, settings.orbSpeed == OrbSpeed.CALM)
        preferences.writeBoolean(PrismPreferences.KEY_MARKERS, settings.colorMarkers)
    }
}
