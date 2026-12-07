package com.example.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.EngineSoundPlayer
import com.example.domain.engine.BikePhysicsEngine
import com.example.domain.engine.HyderabadRoadGenerator
import com.example.domain.model.CollectibleType
import com.example.domain.model.ControlInput
import com.example.domain.model.GameEvent
import com.example.domain.model.SimulationSnapshot
import com.example.domain.model.TimeOfDay
import com.example.domain.model.TurnIndicator
import com.example.domain.model.UserPreferences
import com.example.domain.repository.SimulatorPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val snapshot: SimulationSnapshot = SimulationSnapshot(),
    val preferences: UserPreferences = UserPreferences(),
    val isPaused: Boolean = false,
    val isRideFinished: Boolean = false,
    val headlightOn: Boolean = false,
    val turnIndicator: TurnIndicator = TurnIndicator.OFF,
    val blinkerOnPhase: Boolean = false,
    val throttleActive: Boolean = false,
    val brakeActive: Boolean = false,
    val hornActive: Boolean = false
)

class GameViewModel(
    private val preferencesRepository: SimulatorPreferencesRepository,
    val roadGenerator: HyderabadRoadGenerator,
    private val physicsEngine: BikePhysicsEngine,
    private val audioEngine: EngineSoundPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile
    private var currentInput = ControlInput()

    private var initializedEnvironmentId: String? = null
    private var blinkerAccumSec: Float = 0f

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                audioEngine.setEnabled(prefs.soundEnabled)
                val shouldReset = initializedEnvironmentId == null
                if (shouldReset) {
                    initializedEnvironmentId = prefs.environment.id
                    val initial = physicsEngine.createInitialSnapshot(prefs.environment)
                    val defaultHeadlight = prefs.timeOfDay == TimeOfDay.FESTIVE_EVENING
                    currentInput = currentInput.copy(headlightOn = defaultHeadlight)
                    _uiState.update {
                        it.copy(
                            snapshot = initial.copy(bike = initial.bike.copy(headlightOn = defaultHeadlight)),
                            preferences = prefs,
                            headlightOn = defaultHeadlight
                        )
                    }
                } else {
                    _uiState.update { it.copy(preferences = prefs) }
                }
            }
        }
    }

    fun startOrResumeSession() {
        val prefs = _uiState.value.preferences
        audioEngine.setEnabled(prefs.soundEnabled)
        if (!_uiState.value.isPaused && !_uiState.value.isRideFinished && prefs.soundEnabled) {
            audioEngine.startEngine()
        }
    }

    fun pauseAudioOnly() {
        audioEngine.stopEngine()
    }

    fun onPauseToggled(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused) }
        if (paused) {
            clearTouchControls()
            audioEngine.stopEngine()
        } else if (_uiState.value.preferences.soundEnabled && !_uiState.value.isRideFinished) {
            audioEngine.startEngine()
        }
    }

    fun onFinishRide() {
        val stars = _uiState.value.snapshot.stats.stars
        viewModelScope.launch {
            preferencesRepository.recordBestStarsIfHigher(stars)
        }
        clearTouchControls()
        audioEngine.stopEngine()
        _uiState.update { it.copy(isPaused = true, isRideFinished = true) }
    }

    fun onRestartRide() {
        val prefs = _uiState.value.preferences
        val fresh = physicsEngine.createInitialSnapshot(prefs.environment)
        val defaultLight = prefs.timeOfDay == TimeOfDay.FESTIVE_EVENING
        currentInput = ControlInput(headlightOn = defaultLight)
        blinkerAccumSec = 0f
        _uiState.update {
            it.copy(
                snapshot = fresh.copy(bike = fresh.bike.copy(headlightOn = defaultLight)),
                isPaused = false,
                isRideFinished = false,
                headlightOn = defaultLight,
                turnIndicator = TurnIndicator.OFF,
                blinkerOnPhase = false,
                throttleActive = false,
                brakeActive = false,
                hornActive = false
            )
        }
        if (prefs.soundEnabled) {
            audioEngine.startEngine()
        }
    }

    fun onToggleSound() {
        val next = !_uiState.value.preferences.soundEnabled
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(next)
        }
        audioEngine.setEnabled(next)
        if (next && !_uiState.value.isPaused && !_uiState.value.isRideFinished) {
            audioEngine.startEngine()
        }
    }

    fun onToggleHeadlight() {
        val next = !_uiState.value.headlightOn
        currentInput = currentInput.copy(headlightOn = next)
        _uiState.update { it.copy(headlightOn = next) }
    }

    fun onToggleTurnIndicator(target: TurnIndicator) {
        val next = if (_uiState.value.turnIndicator == target) TurnIndicator.OFF else target
        currentInput = currentInput.copy(turnIndicator = next)
        blinkerAccumSec = 0f
        val litNow = next != TurnIndicator.OFF
        if (litNow) {
            audioEngine.playIndicatorTick()
        }
        _uiState.update { it.copy(turnIndicator = next, blinkerOnPhase = litNow) }
    }

    fun setThrottle(active: Boolean) {
        currentInput = currentInput.copy(throttle = active)
        _uiState.update { it.copy(throttleActive = active) }
    }

    fun setBrake(active: Boolean) {
        currentInput = currentInput.copy(brake = active)
        _uiState.update { it.copy(brakeActive = active) }
    }

    fun setSteerLeft(active: Boolean) {
        currentInput = currentInput.copy(steerLeft = active)
    }

    fun setSteerRight(active: Boolean) {
        currentInput = currentInput.copy(steerRight = active)
    }

    fun setHorn(active: Boolean) {
        currentInput = currentInput.copy(hornPressed = active)
        _uiState.update { it.copy(hornActive = active) }
    }

    fun stepFrame(dtSec: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isRideFinished) return

        // Authentic 0.42s turn-indicator blink relay cycle with soft tick
        var blinkerPhase = state.blinkerOnPhase
        if (state.turnIndicator != TurnIndicator.OFF) {
            blinkerAccumSec += dtSec
            if (blinkerAccumSec >= 0.42f) {
                blinkerAccumSec -= 0.42f
                blinkerPhase = !blinkerPhase
                audioEngine.playIndicatorTick()
            }
        } else {
            blinkerPhase = false
        }

        val (nextSnapshot, events) = physicsEngine.step(
            snapshot = state.snapshot,
            input = currentInput,
            environment = state.preferences.environment,
            rideMode = state.preferences.rideMode,
            dtSec = dtSec
        )

        audioEngine.updateEngineState(
            rpm = nextSnapshot.bike.rpm,
            throttleOpen = currentInput.throttle,
            speedKmh = nextSnapshot.bike.speedKmh
        )

        for (event in events) {
            when (event) {
                is GameEvent.GearShifted -> audioEngine.playGearShiftTick()
                GameEvent.SpeedBreakerHit -> audioEngine.playSpeedBreakerThud()
                is GameEvent.CollectiblePicked -> when (event.type) {
                    CollectibleType.GOLD_STAR -> audioEngine.playStarChime()
                    CollectibleType.IRANI_CHAI,
                    CollectibleType.HYD_TROPHY,
                    CollectibleType.FUEL_CAN -> audioEngine.playChaiPowerup()
                }
                is GameEvent.WheelieAwarded -> audioEngine.playWheelieFanfare()
                GameEvent.HornHonked -> audioEngine.playHorn()
                GameEvent.WobbleRecovered -> audioEngine.playSpeedBreakerThud()
                is GameEvent.LandmarkPassed -> Unit
            }
        }

        _uiState.update { it.copy(snapshot = nextSnapshot, blinkerOnPhase = blinkerPhase) }
    }

    private fun clearTouchControls() {
        currentInput = currentInput.copy(
            throttle = false,
            brake = false,
            leanBack = false,
            leanForward = false,
            steerLeft = false,
            steerRight = false,
            hornPressed = false
        )
        _uiState.update {
            it.copy(throttleActive = false, brakeActive = false, hornActive = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopEngine()
    }
}
