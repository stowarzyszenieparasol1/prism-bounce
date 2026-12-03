package com.Zawfite1.Fixxaw.core.di

import android.content.Context
import com.Zawfite1.Fixxaw.data.local.PrismPreferences
import com.Zawfite1.Fixxaw.data.repository.CollectionRepositoryImpl
import com.Zawfite1.Fixxaw.data.repository.MissionRepositoryImpl
import com.Zawfite1.Fixxaw.data.repository.ProgressRepositoryImpl
import com.Zawfite1.Fixxaw.data.repository.SettingsRepositoryImpl
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import com.Zawfite1.Fixxaw.domain.repository.SettingsRepository
import com.Zawfite1.Fixxaw.domain.usecase.AwardStageUseCase
import com.Zawfite1.Fixxaw.domain.usecase.GenerateBoardUseCase
import com.Zawfite1.Fixxaw.domain.usecase.ResolveCatchUseCase
import com.Zawfite1.Fixxaw.domain.usecase.StepSimulationUseCase
import com.Zawfite1.Fixxaw.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var progressStore: ProgressRepository? = null
    private var settingsStore: SettingsRepository? = null
    private var missionStore: MissionRepository? = null
    private var collectionStore: CollectionRepository? = null

    val stepSimulation: StepSimulationUseCase = StepSimulationUseCase()
    val generateBoard: GenerateBoardUseCase = GenerateBoardUseCase(stepSimulation)
    val resolveCatch: ResolveCatchUseCase = ResolveCatchUseCase()
    val awardStage: AwardStageUseCase = AwardStageUseCase()
    val updateMissions: UpdateMissionsUseCase = UpdateMissionsUseCase()

    fun init(context: Context) {
        if (progressStore != null) return
        val preferences = PrismPreferences(context.applicationContext)
        progressStore = ProgressRepositoryImpl(preferences)
        settingsStore = SettingsRepositoryImpl(preferences)
        missionStore = MissionRepositoryImpl(preferences)
        collectionStore = CollectionRepositoryImpl(preferences)
    }

    val progress: ProgressRepository get() = checkNotNull(progressStore)
    val settings: SettingsRepository get() = checkNotNull(settingsStore)
    val missions: MissionRepository get() = checkNotNull(missionStore)
    val collection: CollectionRepository get() = checkNotNull(collectionStore)
}
