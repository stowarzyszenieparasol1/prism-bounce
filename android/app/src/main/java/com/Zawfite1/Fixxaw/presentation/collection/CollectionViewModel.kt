package com.Zawfite1.Fixxaw.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.data.sample.SampleData
import com.Zawfite1.Fixxaw.domain.model.ShardBonus
import com.Zawfite1.Fixxaw.domain.model.SpectrumColor
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShardUi(
    val id: Int,
    val color: SpectrumColor,
    val bonus: ShardBonus,
    val unlockStage: Int,
    val unlocked: Boolean,
    val equipped: Boolean
)

data class CollectionUiState(
    val shards: List<ShardUi> = emptyList(),
    val unlockedCount: Int = 0,
    val total: Int = GameConfig.TOTAL_SHARDS,
    val selected: Int = 0
)

class CollectionViewModel(
    private val collectionRepository: CollectionRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val collection = collectionRepository.load()
            val shards = SampleData.shards.map { shard ->
                ShardUi(
                    id = shard.id,
                    color = shard.color,
                    bonus = shard.bonus,
                    unlockStage = shard.unlockStage,
                    unlocked = collection.unlocked.contains(shard.id),
                    equipped = collection.equipped == shard.id
                )
            }
            _state.update {
                it.copy(
                    shards = shards,
                    unlockedCount = collection.unlocked.size,
                    selected = if (collection.unlocked.contains(it.selected)) it.selected else 0
                )
            }
        }
    }

    fun select(id: Int) {
        val shard = _state.value.shards.firstOrNull { it.id == id } ?: return
        if (!shard.unlocked) return
        _state.update { it.copy(selected = if (it.selected == id) 0 else id) }
    }

    fun equip(id: Int) {
        viewModelScope.launch {
            val collection = collectionRepository.load()
            if (!collection.unlocked.contains(id)) return@launch
            val next = if (collection.equipped == id) {
                collection.copy(equipped = 0)
            } else {
                collection.copy(equipped = id)
            }
            collectionRepository.save(next)
            progressRepository.save(progressRepository.load())
            refresh()
        }
    }
}
