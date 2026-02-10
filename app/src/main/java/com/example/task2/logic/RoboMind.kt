package com.example.task2.logic

import com.example.task2.model.Emotion

/**
 * Raw sensor and signal inputs for the Robo Brain.
 */
data class RoboInputs(
    val faceDetected: Boolean = false,
    val soundLevel: Float = 0f,
    val shakeDetected: Boolean = false,
    val proximityNear: Boolean = false,
    val lastFaceSeenTime: Long = 0L,
    val lastActiveTime: Long = 0L,
    val stateStartTime: Long = 0L
)

/**
 * States of the Robo Mind.
 */
sealed class RoboState {
    abstract val emotion: Emotion
    open val name: String = this::class.simpleName ?: "Unknown"

    object Idle : RoboState() {
        override val emotion = Emotion.Idle
    }

    object Curious : RoboState() {
        override val emotion = Emotion.Curious
    }

    object Happy : RoboState() {
        override val emotion = Emotion.Happy
    }

    object Angry : RoboState() {
        override val emotion = Emotion.Angry
    }

    object Sleep : RoboState() {
        override val emotion = Emotion.Sleep
    }
}

/**
 * The Brain of the Robo, managing state transitions based on inputs and priorities.
 */
class RoboBrain {
    var currentState: RoboState = RoboState.Idle
        private set

    fun update(inputs: RoboInputs): RoboState {
        val currentTime = System.currentTimeMillis()
        
        // --- PRIORITY 1: Angry (Loud sound or Shake) ---
        // Overrides everything.
        if (inputs.soundLevel > 0.7f || inputs.shakeDetected) {
            currentState = RoboState.Angry
            return currentState
        }

        // --- PRIORITY 2: Sleep (Proximity Near or 10s Inactivity) ---
        // Overrides Happy, Curious, and Idle.
        val timeSinceLastActive = currentTime - inputs.lastActiveTime
        if (inputs.proximityNear || timeSinceLastActive >= 10000) {
            // Only transition to sleep if not currently recovering from Angry
            if (currentState !is RoboState.Angry || (currentTime - inputs.stateStartTime >= 5000)) {
                currentState = RoboState.Sleep
                return currentState
            }
        }

        // --- STATE TRANSITION LOGIC ---
        currentState = when (currentState) {
            is RoboState.Angry -> {
                // Wait 5 seconds to cool down
                if (currentTime - inputs.stateStartTime >= 5000) {
                    // Decide next state based on current inputs
                    if (inputs.faceDetected) RoboState.Curious else RoboState.Idle
                } else {
                    currentState
                }
            }
            is RoboState.Sleep -> {
                // Wake up if face detected AND proximity is NOT near (which keeps it asleep)
                if (inputs.faceDetected && !inputs.proximityNear) {
                    RoboState.Curious
                } else {
                    currentState
                }
            }
            is RoboState.Happy -> {
                // Lose happiness if face is lost
                if (!inputs.faceDetected) {
                    RoboState.Idle
                } else {
                    currentState
                }
            }
            is RoboState.Curious -> {
                if (!inputs.faceDetected) {
                    RoboState.Idle
                } else if (currentTime - inputs.lastFaceSeenTime >= 3000) {
                    // Face detected for 3 seconds continuously -> Happy
                    RoboState.Happy
                } else {
                    currentState
                }
            }
            is RoboState.Idle -> {
                if (inputs.faceDetected) {
                    RoboState.Curious
                } else {
                    currentState
                }
            }
        }

        return currentState
    }
}
