package com.example.task2.logic

import com.example.task2.model.Emotion

/**
 * Events that can trigger state transitions in the Robo Mind.
 */
sealed class RoboEvent {
    object FaceDetected : RoboEvent()
    object FaceLost : RoboEvent()
    object LoudSound : RoboEvent()
    object InactivityTimeout : RoboEvent()
    object Reset : RoboEvent()
}

/**
 * States of the Robo Mind.
 */
sealed class RoboState {
    abstract val emotion: Emotion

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
 * Finite State Machine for the Robo Mind.
 */
class RoboMind {
    private var currentState: RoboState = RoboState.Idle

    fun onEvent(event: RoboEvent): RoboState {
        currentState = when (currentState) {
            is RoboState.Idle -> when (event) {
                RoboEvent.FaceDetected -> RoboState.Curious
                RoboEvent.LoudSound -> RoboState.Angry
                RoboEvent.InactivityTimeout -> RoboState.Sleep
                else -> currentState
            }
            is RoboState.Curious -> when (event) {
                RoboEvent.FaceDetected -> RoboState.Happy
                RoboEvent.FaceLost -> RoboState.Idle
                RoboEvent.LoudSound -> RoboState.Angry
                else -> currentState
            }
            is RoboState.Happy -> when (event) {
                RoboEvent.FaceLost -> RoboState.Idle
                RoboEvent.LoudSound -> RoboState.Angry
                else -> currentState
            }
            is RoboState.Angry -> when (event) {
                RoboEvent.Reset -> RoboState.Idle // Auto reset after time in ViewModel
                RoboEvent.FaceLost -> RoboState.Angry // Stay angry for a bit
                else -> currentState
            }
            is RoboState.Sleep -> when (event) {
                RoboEvent.FaceDetected -> RoboState.Curious
                RoboEvent.LoudSound -> RoboState.Angry
                else -> currentState
            }
        }
        return currentState
    }

    fun getState() = currentState
}
