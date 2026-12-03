package com.Zawfite1.Fixxaw.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Zawfite1.Fixxaw.core.di.appViewModelFactory
import com.Zawfite1.Fixxaw.core.navigation.Screen
import com.Zawfite1.Fixxaw.presentation.collection.CollectionPanel
import com.Zawfite1.Fixxaw.presentation.game.GameScreen
import com.Zawfite1.Fixxaw.presentation.gameover.GameOverScreen
import com.Zawfite1.Fixxaw.presentation.levelmap.LevelMapPanel
import com.Zawfite1.Fixxaw.presentation.menu.MenuScreen
import com.Zawfite1.Fixxaw.presentation.missions.MissionsPanel
import com.Zawfite1.Fixxaw.presentation.settings.SettingsPanel
import com.Zawfite1.Fixxaw.presentation.splash.SplashScreen
import com.Zawfite1.Fixxaw.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = appViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(enabled = screen !is Screen.Menu && screen !is Screen.Splash) {
        appViewModel.back()
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 420)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 380))
        },
        modifier = Modifier.fillMaxSize()
    ) { target ->
        when (target) {
            Screen.Splash -> SplashScreen(
                onFinished = { appViewModel.openMenu() }
            )

            Screen.Menu -> MenuScreen(
                onPlay = { stage -> appViewModel.navigate(Screen.Game(stage)) },
                onLevels = { appViewModel.navigate(Screen.LevelMap) },
                onCollection = { appViewModel.navigate(Screen.Collection) },
                onMissions = { appViewModel.navigate(Screen.Missions) },
                onTutorial = { appViewModel.navigate(Screen.Tutorial) },
                onSettings = { appViewModel.navigate(Screen.Settings) }
            )

            is Screen.Game -> GameScreen(
                stageIndex = target.stageIndex,
                onGameOver = { result -> appViewModel.navigate(Screen.GameOver(result)) },
                onMenu = { appViewModel.openMenu() },
                onTutorial = { appViewModel.navigate(Screen.Tutorial) }
            )

            is Screen.GameOver -> GameOverScreen(
                result = target.result,
                onPlayAgain = {
                    appViewModel.navigate(Screen.Game(target.result.stageIndex))
                },
                onNextStage = {
                    appViewModel.navigate(Screen.Game(target.result.stageIndex + 1))
                },
                onMenu = { appViewModel.openMenu() },
                onCollection = { appViewModel.navigate(Screen.Collection) }
            )

            Screen.LevelMap -> LevelMapPanel(
                onBack = { appViewModel.back() },
                onStage = { stage -> appViewModel.navigate(Screen.Game(stage)) }
            )

            Screen.Tutorial -> TutorialPanel(
                onBack = { appViewModel.back() },
                onMenu = { appViewModel.openMenu() }
            )

            Screen.Collection -> CollectionPanel(
                onBack = { appViewModel.back() }
            )

            Screen.Missions -> MissionsPanel(
                onBack = { appViewModel.back() }
            )

            Screen.Settings -> SettingsPanel(
                onBack = { appViewModel.back() }
            )
        }
    }
}
