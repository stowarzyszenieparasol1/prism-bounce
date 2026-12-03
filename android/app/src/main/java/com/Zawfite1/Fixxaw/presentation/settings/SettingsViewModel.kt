package com.Zawfite1.Fixxaw.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.domain.model.GameSettings
import com.Zawfite1.Fixxaw.domain.model.OrbSpeed
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import com.Zawfite1.Fixxaw.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: GameSettings = GameSettings(),
    val confirmReset: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
    private val missionRepository: MissionRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val loaded = settingsRepository.load()
            _state.update { it.copy(settings = loaded) }
        }
    }

    fun setPolarity(polarity: Polarity) {
        store(_state.value.settings.copy(defaultPolarity = polarity))
    }

    fun setPreview(enabled: Boolean) {
        store(_state.value.settings.copy(refractionPreview = enabled))
    }

    fun setSpeed(speed: OrbSpeed) {
        store(_state.value.settings.copy(orbSpeed = speed))
    }

    fun setMarkers(enabled: Boolean) {
        store(_state.value.settings.copy(colorMarkers = enabled))
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun cancelReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            progressRepository.reset()
            missionRepository.reset()
            collectionRepository.reset()
            _state.update { it.copy(confirmReset = false) }
        }
    }

    private fun store(settings: GameSettings) {
        viewModelScope.launch {
            settingsRepository.save(settings)
            _state.update { it.copy(settings = settings) }
        }
    }
}
