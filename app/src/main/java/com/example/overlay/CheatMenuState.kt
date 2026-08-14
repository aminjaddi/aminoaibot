package com.example.overlay

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CheatState(
    val aimbotEnabled: Boolean = false,
    val aimbotSensitivity: Int = 85,
    val headshot100Enabled: Boolean = false,
    val autoKillEnabled: Boolean = false,
    val espLocationsEnabled: Boolean = false,
    val speedBoost9Enabled: Boolean = false,
    val isOverlayActive: Boolean = false
)

object CheatMenuManager {
    private val _state = MutableStateFlow(CheatState())
    val state: StateFlow<CheatState> = _state.asStateFlow()

    fun toggleAimbot() {
        _state.value = _state.value.copy(aimbotEnabled = !_state.value.aimbotEnabled)
    }

    fun setAimbotSensitivity(value: Int) {
        _state.value = _state.value.copy(aimbotSensitivity = value)
    }

    fun toggleHeadshot() {
        _state.value = _state.value.copy(headshot100Enabled = !_state.value.headshot100Enabled)
    }

    fun toggleAutoKill() {
        _state.value = _state.value.copy(autoKillEnabled = !_state.value.autoKillEnabled)
    }

    fun toggleEsp() {
        _state.value = _state.value.copy(espLocationsEnabled = !_state.value.espLocationsEnabled)
    }

    fun toggleSpeedBoost() {
        _state.value = _state.value.copy(speedBoost9Enabled = !_state.value.speedBoost9Enabled)
    }

    fun setOverlayActive(active: Boolean) {
        _state.value = _state.value.copy(isOverlayActive = active)
    }

    fun resetAll() {
        _state.value = _state.value.copy(
            aimbotEnabled = false,
            headshot100Enabled = false,
            autoKillEnabled = false,
            espLocationsEnabled = false,
            speedBoost9Enabled = false
        )
    }
}
