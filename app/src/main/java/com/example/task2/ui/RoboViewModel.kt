package com.example.task2.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task2.logic.RoboBrain
import com.example.task2.logic.RoboInputs
import com.example.task2.logic.RoboState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoboViewModel : ViewModel() {
    private val brain = RoboBrain()
    
    private val _state = MutableStateFlow<RoboState>(RoboState.Idle)
    val state = _state.asStateFlow()

    private val _inputs = MutableStateFlow(RoboInputs())
    val inputs = _inputs.asStateFlow()

    private var lastInteractedTime = System.currentTimeMillis()
    private var lastFaceDetectedTime = 0L
    private var stateStartTime = System.currentTimeMillis()

    init {
        // Continuous update loop
        viewModelScope.launch {
            while (true) {
                updateBrain()
                delay(100) // Update every 100ms
            }
        }
    }

    fun onFaceDetected(detected: Boolean) {
        val currentTime = System.currentTimeMillis()
        if (detected && !_inputs.value.faceDetected) {
            lastFaceDetectedTime = currentTime
        }
        
        _inputs.value = _inputs.value.copy(
            faceDetected = detected,
            lastFaceSeenTime = if (detected) lastFaceDetectedTime else 0L
        )
        
        // Face detection (even just being present) counts as activity
        if (detected) {
            lastInteractedTime = currentTime
        }
    }

    fun onSoundLevelChanged(level: Float) {
        _inputs.value = _inputs.value.copy(soundLevel = level)
        if (level > 0.2f) { // Any noise counts as activity
            lastInteractedTime = System.currentTimeMillis()
        }
    }

    fun onShakeDetected() {
        val currentTime = System.currentTimeMillis()
        _inputs.value = _inputs.value.copy(shakeDetected = true)
        lastInteractedTime = currentTime
        
        // Reset shake after a short delay
        viewModelScope.launch {
            delay(500)
            _inputs.value = _inputs.value.copy(shakeDetected = false)
        }
    }

    fun onProximityChanged(near: Boolean) {
        val currentTime = System.currentTimeMillis()
        _inputs.value = _inputs.value.copy(proximityNear = near)
        if (near) {
            lastInteractedTime = currentTime
        }
    }

    private fun updateBrain() {
        val currentTime = System.currentTimeMillis()
        val currentInputs = _inputs.value.copy(
            lastActiveTime = lastInteractedTime,
            stateStartTime = stateStartTime
        )
        
        val newState = brain.update(currentInputs)
        if (newState != _state.value) {
            _state.value = newState
            stateStartTime = currentTime
        }
    }
}
