package com.Zawfite1.Fixxaw.presentation.app

import androidx.lifecycle.ViewModel
import com.Zawfite1.Fixxaw.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayList<Screen>()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.add(current)
        _screen.value = target
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back() {
        if (backStack.isEmpty()) {
            openMenu()
            return
        }
        val previous = backStack.removeAt(backStack.size - 1)
        _screen.value = previous
    }
}
