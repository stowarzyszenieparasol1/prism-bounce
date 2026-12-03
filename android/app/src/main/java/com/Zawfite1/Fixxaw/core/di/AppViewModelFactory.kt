package com.Zawfite1.Fixxaw.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Zawfite1.Fixxaw.presentation.app.AppViewModel
import com.Zawfite1.Fixxaw.presentation.collection.CollectionViewModel
import com.Zawfite1.Fixxaw.presentation.game.GameViewModel
import com.Zawfite1.Fixxaw.presentation.gameover.GameOverViewModel
import com.Zawfite1.Fixxaw.presentation.levelmap.LevelMapViewModel
import com.Zawfite1.Fixxaw.presentation.menu.MenuViewModel
import com.Zawfite1.Fixxaw.presentation.missions.MissionsViewModel
import com.Zawfite1.Fixxaw.presentation.settings.SettingsViewModel
import com.Zawfite1.Fixxaw.presentation.splash.SplashViewModel

val appViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
    initializer { AppViewModel() }
    initializer { SplashViewModel() }
    initializer {
        MenuViewModel(
            progressRepository = ServiceLocator.progress,
            collectionRepository = ServiceLocator.collection,
            missionRepository = ServiceLocator.missions
        )
    }
    initializer {
        GameViewModel(
            progressRepository = ServiceLocator.progress,
            settingsRepository = ServiceLocator.settings,
            missionRepository = ServiceLocator.missions,
            collectionRepository = ServiceLocator.collection,
            generateBoard = ServiceLocator.generateBoard,
            stepSimulation = ServiceLocator.stepSimulation,
            resolveCatch = ServiceLocator.resolveCatch,
            awardStage = ServiceLocator.awardStage,
            updateMissions = ServiceLocator.updateMissions
        )
    }
    initializer { GameOverViewModel(progressRepository = ServiceLocator.progress) }
    initializer { LevelMapViewModel(progressRepository = ServiceLocator.progress) }
    initializer {
        CollectionViewModel(
            collectionRepository = ServiceLocator.collection,
            progressRepository = ServiceLocator.progress
        )
    }
    initializer {
        MissionsViewModel(
            missionRepository = ServiceLocator.missions,
            progressRepository = ServiceLocator.progress,
            collectionRepository = ServiceLocator.collection
        )
    }
    initializer {
        SettingsViewModel(
            settingsRepository = ServiceLocator.settings,
            progressRepository = ServiceLocator.progress,
            missionRepository = ServiceLocator.missions,
            collectionRepository = ServiceLocator.collection
        )
    }
}
