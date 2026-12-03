package com.Zawfite1.Fixxaw.core.navigation

import com.Zawfite1.Fixxaw.domain.model.StageResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val stageIndex: Int) : Screen
    data class GameOver(val result: StageResult) : Screen
    data object LevelMap : Screen
    data object Tutorial : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
