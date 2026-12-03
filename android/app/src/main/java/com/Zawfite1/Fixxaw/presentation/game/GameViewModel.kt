package com.Zawfite1.Fixxaw.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Zawfite1.Fixxaw.core.config.Formatting
import com.Zawfite1.Fixxaw.core.config.GameConfig
import com.Zawfite1.Fixxaw.data.sample.SampleData
import com.Zawfite1.Fixxaw.domain.model.BoardSpec
import com.Zawfite1.Fixxaw.domain.model.GameSettings
import com.Zawfite1.Fixxaw.domain.model.GravityWell
import com.Zawfite1.Fixxaw.domain.model.MissionEvent
import com.Zawfite1.Fixxaw.domain.model.Orb
import com.Zawfite1.Fixxaw.domain.model.OrbSpeed
import com.Zawfite1.Fixxaw.domain.model.Polarity
import com.Zawfite1.Fixxaw.domain.model.ShardBonus
import com.Zawfite1.Fixxaw.domain.model.StageResult
import com.Zawfite1.Fixxaw.domain.model.StageSpec
import com.Zawfite1.Fixxaw.domain.repository.CollectionRepository
import com.Zawfite1.Fixxaw.domain.repository.MissionRepository
import com.Zawfite1.Fixxaw.domain.repository.ProgressRepository
import com.Zawfite1.Fixxaw.domain.repository.SettingsRepository
import com.Zawfite1.Fixxaw.domain.usecase.AwardStageUseCase
import com.Zawfite1.Fixxaw.domain.usecase.GenerateBoardUseCase
import com.Zawfite1.Fixxaw.domain.usecase.ResolveCatchUseCase
import com.Zawfite1.Fixxaw.domain.usecase.StepSimulationUseCase
import com.Zawfite1.Fixxaw.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val missionRepository: MissionRepository,
    private val collectionRepository: CollectionRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val stepSimulation: StepSimulationUseCase,
    private val resolveCatch: ResolveCatchUseCase,
    private val awardStage: AwardStageUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = _events.receiveAsFlow()

    private var board: BoardSpec? = null
    private var stage: StageSpec = SampleData.stageAt(1)
    private var settings: GameSettings = GameSettings()
    private var equippedBonus: ShardBonus? = null
    private var wellRadius: Float = GameConfig.WELL_RADIUS
    private var attempts: MutableMap<Int, Int> = HashMap()
    private var random: Random = Random(1)

    private var loopJob: Job? = null
    private var resolveJob: Job? = null
    private var idleJob: Job? = null
    private var hintJob: Job? = null

    private var fractures = 0
    private var correctCatches = 0
    private var bestChain = 1
    private var attractUsed = false
    private var wellsPlaced = 0
    private var stageCompleted = false
    private var flightTicks = 0

    fun prepareStage(stageIndex: Int) {
        stopJobs()
        stageCompleted = false
        fractures = 0
        correctCatches = 0
        bestChain = 1
        attractUsed = false
        wellsPlaced = 0
        _state.value = GameUiState(stageIndex = stageIndex, phase = GamePhase.LOADING)

        viewModelScope.launch {
            val loadedSettings = withContext(Dispatchers.Default) { settingsRepository.load() }
            val collection = withContext(Dispatchers.Default) { collectionRepository.load() }
            settings = loadedSettings
            equippedBonus = if (collection.equipped > 0) {
                SampleData.shardAt(collection.equipped).bonus
            } else {
                null
            }
            wellRadius = if (equippedBonus == ShardBonus.WIDE_FIELD) {
                GameConfig.WELL_RADIUS_WIDE
            } else {
                GameConfig.WELL_RADIUS
            }
            stage = SampleData.stageAt(stageIndex)
            val attempt = (attempts[stageIndex] ?: 0) + 1
            attempts[stageIndex] = attempt
            val seed = stageIndex * 7919 xor (attempt * 104729)
            random = Random(seed)
            val budget = stage.wellBudget + if (equippedBonus == ShardBonus.EXTRA_CHARGE) 1 else 0
            val generated = withContext(Dispatchers.Default) {
                generateBoard(stage, seed, budget)
            }
            board = generated
            _state.value = GameUiState(
                stageIndex = stageIndex,
                district = stage.district,
                phase = GamePhase.READY,
                pegs = generated.pegs,
                pegFlash = List(generated.pegs.size) { 0f },
                receivers = generated.receivers,
                sequence = generated.sequence,
                wells = emptyList(),
                wellsLeft = budget,
                wellBudget = budget,
                polarity = settings.defaultPolarity,
                integrity = generated.integrity,
                maxIntegrity = generated.integrity,
                scoreText = Formatting.grouped(0),
                markersOn = settings.colorMarkers,
                hintVisible = true
            )
            armIdleBackstop()
            armHintTimer()
        }
    }

    fun togglePolarity() {
        if (stageCompleted) return
        _state.update {
            it.copy(
                polarity = if (it.polarity == Polarity.ATTRACT) Polarity.REPEL else Polarity.ATTRACT
            )
        }
        armIdleBackstop()
    }

    fun aimAt(x: Float, y: Float) {
        val current = _state.value
        if (current.phase != GamePhase.READY || current.paused) return
        val point = TrailPoint(x, y)
        val preview = if (settings.refractionPreview && current.wellsLeft > 0) {
            predictPath(x, y, current)
        } else {
            emptyList()
        }
        _state.update { it.copy(aim = point, preview = preview) }
    }

    fun commitAim(x: Float, y: Float) {
        val current = _state.value
        _state.update { it.copy(aim = null, preview = emptyList()) }
        if (current.phase != GamePhase.READY || current.paused) return

        val existing = current.wells.indexOfFirst { well ->
            distance(well.x, well.y, x, y) <= GameConfig.WELL_REMOVE_RADIUS
        }
        if (existing >= 0) {
            val removed = current.wells.toMutableList()
            removed.removeAt(existing)
            wellsPlaced = max(0, wellsPlaced - 1)
            _state.update {
                it.copy(
                    wells = removed,
                    wellsLeft = (it.wellsLeft + 1).coerceAtMost(it.wellBudget)
                )
            }
            armIdleBackstop()
            return
        }

        if (current.wellsLeft <= 0) return
        if (y < GameConfig.PEG_TOP - 4f || y > GameConfig.SETTLE_Y - 8f) return
        if (current.wells.any { distance(it.x, it.y, x, y) < GameConfig.WELL_CORE }) return
        val onPeg = current.pegs.any {
            distance(it.x, it.y, x, y) < GameConfig.PEG_RADIUS + 2.5f
        }
        if (onPeg) return

        val well = GravityWell(x, y, current.polarity, wellRadius)
        if (current.polarity == Polarity.ATTRACT) attractUsed = true
        wellsPlaced += 1
        _state.update {
            it.copy(
                wells = it.wells + well,
                wellsLeft = it.wellsLeft - 1,
                hintVisible = false
            )
        }
        armIdleBackstop()
    }

    fun drop() {
        val currentBoard = board ?: return
        val current = _state.value
        if (current.phase != GamePhase.READY || current.paused || stageCompleted) return
        val startX = GameConfig.SIM_WIDTH / 2f +
            (random.nextFloat() * 2f - 1f) * GameConfig.DROP_SPREAD
        _state.update {
            it.copy(
                phase = GamePhase.FALLING,
                orb = Orb(startX, GameConfig.FUNNEL_Y, 0f, GameConfig.DROP_SPEED),
                trail = emptyList(),
                aim = null,
                preview = emptyList(),
                hintVisible = false,
                wrongReceiver = -1,
                highlightReceiver = -1
            )
        }
        flightTicks = 0
        armIdleBackstop()
        startLoop(currentBoard)
    }

    fun openPause() {
        if (stageCompleted) return
        loopJob?.cancel()
        idleJob?.cancel()
        _state.update { it.copy(paused = true) }
    }

    fun closePause() {
        val current = _state.value
        if (!current.paused) return
        _state.update { it.copy(paused = false) }
        armIdleBackstop()
        val currentBoard = board
        if (current.phase == GamePhase.FALLING && current.orb != null && currentBoard != null) {
            startLoop(currentBoard)
        }
    }

    fun pause() {
        stopJobs()
    }

    private fun startLoop(currentBoard: BoardSpec) {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.STEP_MS)
                if (!advance(currentBoard)) break
            }
        }
    }

    private fun advance(currentBoard: BoardSpec): Boolean {
        val current = _state.value
        var orb = current.orb ?: return false
        val speed = if (settings.orbSpeed == OrbSpeed.CALM) GameConfig.CALM_FACTOR else 1f
        val dt = (GameConfig.STEP_SECONDS / GameConfig.SUB_STEPS) * speed
        val flash = current.pegFlash.toMutableList()
        var settled = -1
        for (index in 0 until GameConfig.SUB_STEPS) {
            val result = stepSimulation(
                orb,
                currentBoard,
                current.wells,
                dt,
                GameConfig.TANGENT_JITTER,
                random
            )
            orb = result.orb
            if (result.hitPeg >= 0 && result.hitPeg < flash.size) flash[result.hitPeg] = 1f
            if (result.settledReceiver >= 0) {
                settled = result.settledReceiver
                break
            }
        }
        for (index in flash.indices) {
            flash[index] = (flash[index] - 0.07f).coerceAtLeast(0f)
        }
        val movedOrb = orb
        val trail = (current.trail + TrailPoint(movedOrb.x, movedOrb.y))
            .takeLast(GameConfig.TRAIL_LENGTH)
        _state.update { it.copy(orb = movedOrb, trail = trail, pegFlash = flash) }
        flightTicks += 1
        if (settled < 0 && flightTicks > GameConfig.MAX_FLIGHT_TICKS) {
            val slot = GameConfig.SIM_WIDTH / currentBoard.receivers.size
            settled = (movedOrb.x / slot).toInt().coerceIn(0, currentBoard.receivers.size - 1)
        }
        if (settled >= 0) {
            resolve(currentBoard, settled)
            return false
        }
        return true
    }

    private fun resolve(currentBoard: BoardSpec, receiverIndex: Int) {
        loopJob?.cancel()
        val current = _state.value
        val required = currentBoard.sequence.getOrNull(current.filled) ?: return
        val caught = currentBoard.receivers[receiverIndex].color
        val outcome = resolveCatch(
            caught,
            required,
            current.chain,
            current.score,
            current.wellsLeft,
            current.wellBudget,
            current.filled,
            current.integrity
        )
        if (outcome.matched) {
            correctCatches += 1
            bestChain = max(bestChain, outcome.chain)
        } else {
            fractures += 1
        }
        _state.update {
            it.copy(
                phase = GamePhase.RESOLVING,
                score = outcome.score,
                scoreText = Formatting.grouped(outcome.score),
                chain = outcome.chain,
                wellsLeft = outcome.wellsLeft,
                filled = outcome.filled,
                integrity = outcome.integrity,
                highlightReceiver = if (outcome.matched) receiverIndex else -1,
                wrongReceiver = if (outcome.matched) -1 else receiverIndex,
                failedChip = if (outcome.matched) -1 else it.filled
            )
        }
        resolveJob?.cancel()
        resolveJob = viewModelScope.launch {
            delay(GameConfig.RESOLVE_DELAY_MS)
            val after = _state.value
            when {
                after.filled >= currentBoard.sequence.size -> {
                    delay(GameConfig.SEAL_DELAY_MS)
                    finishStage(true)
                }
                after.integrity <= 0 -> finishStage(false)
                else -> _state.update {
                    it.copy(
                        phase = GamePhase.READY,
                        orb = null,
                        trail = emptyList(),
                        highlightReceiver = -1,
                        wrongReceiver = -1,
                        failedChip = -1
                    )
                }
            }
        }
    }

    private fun finishStage(cleared: Boolean) {
        if (stageCompleted) return
        stageCompleted = true
        stopJobs()
        val current = _state.value
        val currentBoard = board
        viewModelScope.launch {
            val progress = withContext(Dispatchers.Default) { progressRepository.load() }
            val collection = withContext(Dispatchers.Default) { collectionRepository.load() }
            val award = awardStage(
                progress,
                collection,
                equippedBonus,
                stage,
                cleared,
                current.score,
                bestChain,
                fractures,
                correctCatches
            )
            withContext(Dispatchers.Default) {
                progressRepository.save(award.progress)
                collectionRepository.save(award.collection)
                var missions = missionRepository.load()
                for (index in 0 until correctCatches) {
                    missions = updateMissions(missions, MissionEvent.CorrectCatch)
                }
                missions = updateMissions(missions, MissionEvent.ChainReached(bestChain))
                missions = updateMissions(
                    missions,
                    MissionEvent.OrderedRun(current.filled, fractures == 0)
                )
                if (cleared) {
                    missions = updateMissions(
                        missions,
                        MissionEvent.StageCleared(
                            stageIndex = stage.index,
                            onlyRepelWells = !attractUsed && wellsPlaced > 0,
                            everyChargeLeft = wellsPlaced == 0
                        )
                    )
                }
                missions = updateMissions(
                    missions,
                    MissionEvent.TokensBanked(award.progress.tokens)
                )
                missionRepository.save(missions)
            }
            val matched = currentBoard?.sequence?.indices?.map { it < current.filled } ?: emptyList()
            val result = StageResult(
                stageIndex = stage.index,
                district = stage.district,
                cleared = cleared,
                score = current.score + award.stars * GameConfig.STAR_BONUS,
                bestChain = bestChain,
                tokensAwarded = award.tokensAwarded,
                stars = award.stars,
                fractures = fractures,
                shardUnlocked = award.shardUnlocked,
                sequence = currentBoard?.sequence ?: emptyList(),
                matched = matched,
                nextStageAvailable = award.nextStageAvailable
            )
            _events.send(GameEvent.Finished(result))
        }
    }

    private fun predictPath(x: Float, y: Float, current: GameUiState): List<TrailPoint> {
        val currentBoard = board ?: return emptyList()
        val ghost = GravityWell(x, y, current.polarity, wellRadius)
        val wells = current.wells + ghost
        var orb = Orb(GameConfig.SIM_WIDTH / 2f, GameConfig.FUNNEL_Y, 0f, GameConfig.DROP_SPEED)
        val dt = GameConfig.STEP_SECONDS / GameConfig.SUB_STEPS
        val points = ArrayList<TrailPoint>()
        var ticks = 0
        while (ticks < 900 && points.size < GameConfig.PREVIEW_POINTS) {
            val result = stepSimulation(orb, currentBoard, wells, dt, 0f, null)
            orb = result.orb
            if (ticks % 8 == 0) points.add(TrailPoint(orb.x, orb.y))
            if (result.hitPeg >= 0 || result.settledReceiver >= 0) break
            ticks++
        }
        return points
    }

    private fun armIdleBackstop() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_BACKSTOP_MS)
            if (!stageCompleted) finishStage(false)
        }
    }

    private fun armHintTimer() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(GameConfig.HINT_VISIBLE_MS)
            if (stage.index > 1) {
                _state.update { it.copy(hintVisible = false) }
            }
        }
    }

    private fun stopJobs() {
        loopJob?.cancel()
        resolveJob?.cancel()
        idleJob?.cancel()
        hintJob?.cancel()
        loopJob = null
        resolveJob = null
        idleJob = null
        hintJob = null
    }

    private fun distance(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = ax - bx
        val dy = ay - by
        return sqrt(dx * dx + dy * dy)
    }

    override fun onCleared() {
        stopJobs()
        super.onCleared()
    }
}
