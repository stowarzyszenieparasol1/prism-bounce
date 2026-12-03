package com.Zawfite1.Fixxaw.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LevelMapUiState(
    val unlockedStages: Int = 1,
    val currentStage: Int = 1,
    val stars: Map<Int, Int> = emptyMap()
)

class LevelMapViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            _state.update {
                it.copy(
                    unlockedStages = progress.unlockedStages,
                    currentStage = progress.currentStage,
                    stars = progress.stars
                )
            }
        }
    }
}
