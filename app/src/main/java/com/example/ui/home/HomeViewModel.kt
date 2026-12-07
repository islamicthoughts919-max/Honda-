package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.EngineSoundPlayer
import com.example.domain.model.BikeColor
import com.example.domain.model.HelmetStyle
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideMode
import com.example.domain.model.TimeOfDay
import com.example.domain.model.UserPreferences
import com.example.domain.repository.SimulatorPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val preferencesRepository: SimulatorPreferencesRepository,
    private val audioEngine: EngineSoundPlayer
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    private val _garageRevving = MutableStateFlow(false)
    val garageRevving: StateFlow<Boolean> = _garageRevving.asStateFlow()

    private val _garageHornPulse = MutableStateFlow(false)
    val garageHornPulse: StateFlow<Boolean> = _garageHornPulse.asStateFlow()

    fun selectEnvironment(environment: HyderabadEnvironment) {
        viewModelScope.launch {
            preferencesRepository.setEnvironment(environment)
        }
    }

    fun selectTimeOfDay(timeOfDay: TimeOfDay) {
        viewModelScope.launch {
            preferencesRepository.setTimeOfDay(timeOfDay)
        }
    }

    fun selectBikeColor(color: BikeColor) {
        viewModelScope.launch {
            preferencesRepository.setBikeColor(color)
        }
    }

    fun selectHelmetStyle(style: HelmetStyle) {
        viewModelScope.launch {
            preferencesRepository.setHelmetStyle(style)
        }
    }

    fun selectRideMode(mode: RideMode) {
        viewModelScope.launch {
            preferencesRepository.setRideMode(mode)
        }
    }

    fun toggleSound() {
        val next = !preferences.value.soundEnabled
        audioEngine.setEnabled(next)
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(next)
        }
    }

    fun testEngineRev() {
        val soundOn = preferences.value.soundEnabled
        viewModelScope.launch {
            _garageRevving.value = true
            if (soundOn) {
                audioEngine.setEnabled(true)
                audioEngine.startEngine()
                audioEngine.updateEngineState(rpm = 5600f, throttleOpen = true, speedKmh = 20f)
                delay(520)
                audioEngine.updateEngineState(rpm = 7200f, throttleOpen = true, speedKmh = 45f)
                delay(420)
                audioEngine.updateEngineState(rpm = 1400f, throttleOpen = false, speedKmh = 0f)
                delay(450)
                audioEngine.stopEngine()
            } else {
                delay(850)
            }
            _garageRevving.value = false
        }
    }

    fun testHorn() {
        val soundOn = preferences.value.soundEnabled
        viewModelScope.launch {
            _garageHornPulse.value = true
            if (soundOn) {
                audioEngine.setEnabled(true)
                audioEngine.startEngine()
                audioEngine.updateEngineState(rpm = 1250f, throttleOpen = false, speedKmh = 0f)
                audioEngine.playHorn()
                delay(550)
                audioEngine.stopEngine()
            } else {
                delay(450)
            }
            _garageHornPulse.value = false
        }
    }
}
