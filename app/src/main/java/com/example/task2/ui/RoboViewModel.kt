package com.example.task2.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task2.logic.RoboEvent
import com.example.task2.logic.RoboMind
import com.example.task2.logic.RoboState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoboViewModel : ViewModel() {
    private val mind = RoboMind()
    private val _state = MutableStateFlow<RoboState>(RoboState.Idle)
    val state = _state.asStateFlow()

    private var inactivityJob: Job? = null
    private var recoveryJob: Job? = null

    init {
        startInactivityTimer()
    }

    fun onEvent(event: RoboEvent) {
        _state.value = mind.onEvent(event)
        
        // Reset timers based on interactions
        if (event is RoboEvent.FaceDetected || event is RoboEvent.LoudSound) {
            inactivityJob?.cancel()
            if (_state.value != RoboState.Angry) {
                startInactivityTimer()
            }
        }

        // Special handling for Angry state recovery
        if (_state.value is RoboState.Angry) {
            startRecoveryTimer()
        }
    }

    private fun startInactivityTimer() {
        inactivityJob?.cancel()
        inactivityJob = viewModelScope.launch {
            delay(10000) // 10 seconds to sleep
            onEvent(RoboEvent.InactivityTimeout)
        }
    }

    private fun startRecoveryTimer() {
        recoveryJob?.cancel()
        recoveryJob = viewModelScope.launch {
            delay(5000) // Stay angry for 5 seconds
            onEvent(RoboEvent.Reset)
            startInactivityTimer()
        }
    }
}
