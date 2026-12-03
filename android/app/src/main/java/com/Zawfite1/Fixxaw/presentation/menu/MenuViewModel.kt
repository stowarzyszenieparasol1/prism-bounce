package com.Zawfite1.Fixxaw.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.core.config.Formatting
import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.data.sample.SampleData
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val collectionRepository: CollectionRepository,
    private val missionRepository: MissionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val collection = collectionRepository.load()
            val missions = missionRepository.load()
            val ready = SampleData.missions.count { mission ->
                !missions.claimed.contains(mission.id) &&
                    (missions.progress[mission.id] ?: 0) >= mission.goal
            }
            _state.update {
                it.copy(
                    currentStage = progress.currentStage,
                    district = Formatting.districtOf(progress.currentStage),
                    clearedStages = progress.clearedStages,
                    totalStages = GameConfig.TOTAL_STAGES,
                    unlockedShards = collection.unlocked.size,
                    totalShards = GameConfig.TOTAL_SHARDS,
                    missionsReady = ready,
                    bestScore = progress.bestScore,
                    bestScoreText = Formatting.grouped(progress.bestScore),
                    tokens = progress.tokens,
                    tokensText = Formatting.grouped(progress.tokens),
                    bestChain = progress.bestChain,
                    stageProgress = progress.clearedStages.toFloat() / GameConfig.TOTAL_STAGES
                )
            }
        }
    }
}
