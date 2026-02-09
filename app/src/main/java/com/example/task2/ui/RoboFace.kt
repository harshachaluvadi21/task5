package com.example.task2.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.task2.model.Emotion
import com.example.task2.ui.components.RoboEye
import com.example.task2.ui.components.RoboMouth
import com.example.task2.ui.components.RoboNose

@Composable
fun RoboFace(
    emotion: Emotion,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (emotion) {
        Emotion.Angry -> Color(0xFF1A1010)
        else -> Color(0xFF0A0A12)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(backgroundColor.copy(alpha = 0.8f), backgroundColor),
                    radius = 1000f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Eyes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                RoboEye(emotion = emotion)
                Spacer(modifier = Modifier.width(60.dp))
                RoboEye(emotion = emotion)
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Nose
            RoboNose(emotion = emotion)

            Spacer(modifier = Modifier.height(30.dp))

            // Mouth
            RoboMouth(emotion = emotion)
        }
    }
}
