package com.Zawfite1.Fixxaw.domain.repository

import com.Zawfite1.Fixxaw.domain.model.CollectionState
import com.Zawfite1.Fixxaw.domain.model.GameSettings
import com.Zawfite1.Fixxaw.domain.model.MissionState
import com.Zawfite1.Fixxaw.domain.model.PlayerProgress

interface ProgressRepository {
    fun load(): PlayerProgress
    fun save(progress: PlayerProgress)
    fun reset()
}

interface SettingsRepository {
    fun load(): GameSettings
    fun save(settings: GameSettings)
}

interface MissionRepository {
    fun load(): MissionState
    fun save(state: MissionState)
    fun reset()
}

interface CollectionRepository {
    fun load(): CollectionState
    fun save(state: CollectionState)
    fun reset()
}
