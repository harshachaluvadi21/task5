package com.example.task2.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.task2.model.Emotion
import kotlin.random.Random

@Composable
fun RoboMouth(
    emotion: Emotion,
    modifier: Modifier = Modifier
) {
    val barCount = 12
    val infiniteTransition = rememberInfiniteTransition(label = "mouthBars")

    val color = when (emotion) {
        Emotion.Angry -> Color(0xFFFF3D00)
        Emotion.Sad -> Color(0xFF00B0FF).copy(alpha = 0.5f)
        Emotion.Sleep -> Color(0xFF00B0FF).copy(alpha = 0.1f)
        else -> Color(0xFF00E5FF)
    }

    Row(
        modifier = modifier
            .width(200.dp)
            .height(40.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(barCount) { index ->
            val randomOffset = remember { Random.nextFloat() }
            val heightMultiplier by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue = when (emotion) {
                    Emotion.Happy -> 0.8f + randomOffset * 0.2f
                    Emotion.Angry -> 1.0f
                    Emotion.Sad -> 0.3f
                    Emotion.Sleep -> 0.1f
                    else -> 0.5f + randomOffset * 0.2f
                },
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = if (emotion == Emotion.Angry) 200 else 600,
                        delayMillis = (index * 50),
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "barHeight_$index"
            )

            Canvas(modifier = Modifier
                .width(8.dp)
                .fillMaxHeight()
            ) {
                val barHeight = size.height * heightMultiplier
                val topOffset = (size.height - barHeight) / 2
                
                drawRoundRect(
                    color = color,
                    topLeft = Offset(0f, topOffset),
                    size = Size(size.width, barHeight),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                // Glow effect
                drawRoundRect(
                    color = color.copy(alpha = 0.3f),
                    topLeft = Offset(-2.dp.toPx(), topOffset - 2.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), barHeight + 4.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
    }
}
