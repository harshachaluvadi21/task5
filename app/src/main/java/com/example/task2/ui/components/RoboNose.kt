package com.example.task2.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.task2.model.Emotion

@Composable
fun RoboNose(
    emotion: Emotion,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "noseGlow")
    val sensorAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sensorAlpha"
    )

    val color = when (emotion) {
        Emotion.Angry -> Color(0xFFFF3D00)
        else -> Color(0xFF00E5FF)
    }

    Canvas(modifier = modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        
        // Inverted V shape
        val path = Path().apply {
            moveTo(w * 0.2f, h * 0.7f)
            lineTo(w * 0.5f, h * 0.3f)
            lineTo(w * 0.8f, h * 0.7f)
        }

        drawPath(
            path = path,
            color = color.copy(alpha = 0.6f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Sensor node (Glowing dot)
        drawCircle(
            color = color.copy(alpha = sensorAlpha),
            radius = 3.dp.toPx(),
            center = Offset(w * 0.5f, h * 0.8f)
        )

        // Subtle glow for the sensor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = sensorAlpha * 0.5f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.8f),
                radius = 8.dp.toPx()
            ),
            radius = 8.dp.toPx(),
            center = Offset(w * 0.5f, h * 0.8f)
        )
    }
}
