package com.Zawfite1.Fixxaw.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.data.sample.SampleData
import com.Zawfite1.Fixxaw.domain.model.MissionReward
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MissionUi(
    val id: Int,
    val current: Int,
    val goal: Int,
    val reward: MissionReward,
    val rewardAmount: Int,
    val claimed: Boolean
) {
    val complete: Boolean get() = current >= goal
    val fraction: Float get() = if (goal <= 0) 0f else (current.toFloat() / goal).coerceIn(0f, 1f)
}

data class MissionsUiState(
    val missions: List<MissionUi> = emptyList(),
    val allClaimed: Boolean = false
)

class MissionsViewModel(
    private val missionRepository: MissionRepository,
    private val progressRepository: ProgressRepository,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val missionState = missionRepository.load()
            val list = SampleData.missions.map { mission ->
                MissionUi(
                    id = mission.id,
                    current = (missionState.progress[mission.id] ?: 0).coerceAtMost(mission.goal),
                    goal = mission.goal,
                    reward = mission.reward,
                    rewardAmount = mission.rewardAmount,
                    claimed = missionState.claimed.contains(mission.id)
                )
            }
            _state.update {
                it.copy(
                    missions = list,
                    allClaimed = list.all { entry -> entry.claimed }
                )
            }
        }
    }

    fun claim(id: Int) {
        viewModelScope.launch {
            val mission = SampleData.missions.firstOrNull { it.id == id } ?: return@launch
            val missionState = missionRepository.load()
            if (missionState.claimed.contains(id)) return@launch
            if ((missionState.progress[id] ?: 0) < mission.goal) return@launch

            missionRepository.save(missionState.copy(claimed = missionState.claimed + id))
            if (mission.reward == MissionReward.TOKENS) {
                val progress = progressRepository.load()
                progressRepository.save(progress.copy(tokens = progress.tokens + mission.rewardAmount))
            } else {
                val collection = collectionRepository.load()
                val nextShard = SampleData.shards
                    .firstOrNull { !collection.unlocked.contains(it.id) }
                if (nextShard != null) {
                    collectionRepository.save(
                        collection.copy(unlocked = collection.unlocked + nextShard.id)
                    )
                }
            }
            refresh()
        }
    }
}
