package com.Zawfite1.Fixxaw.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.core.config.Formatting
import com.Zawfite1.Fixxaw.domain.model.StageResult
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameOverViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun bind(result: StageResult) {
        viewModelScope.launch {
            val progress = progressRepository.load()
            _state.update {
                it.copy(
                    scoreText = Formatting.grouped(result.score),
                    tokensText = Formatting.grouped(result.tokensAwarded),
                    bestScoreText = Formatting.grouped(progress.bestScore),
                    totalTokensText = Formatting.grouped(progress.tokens)
                )
            }
        }
    }
}
