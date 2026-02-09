package com.example.task2.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.example.task2.model.Emotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoboEye(
    emotion: Emotion,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "eyePulse")
    
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (emotion == Emotion.Angry) 1.2f else 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (emotion == Emotion.Angry) 400 else 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (emotion == Emotion.Curious) 3000 else 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val eyeColor = when (emotion) {
        Emotion.Angry -> Color(0xFFFF3D00)
        Emotion.Sad -> Color(0xFF00B0FF).copy(alpha = 0.6f)
        Emotion.Sleep -> Color(0xFF00B0FF).copy(alpha = 0.2f)
        else -> Color(0xFF00E5FF)
    }

    val glowColor = eyeColor.copy(alpha = 0.5f)

    Canvas(modifier = modifier.size(120.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2

        withTransform({
            if (emotion == Emotion.Curious) {
                rotate(degrees = rotation, pivot = center)
            }
        }) {
            // 1. Outer Identity Ring (Cyan Neon)
            drawCircle(
                color = eyeColor,
                radius = radius * 0.9f * (if (emotion == Emotion.Sleep) 0.5f else 1f),
                center = center,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Outer Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            if (emotion != Emotion.Sleep) {
                // 2. Inner Processing Layer (Blue)
                drawCircle(
                    color = eyeColor.copy(alpha = 0.7f),
                    radius = radius * 0.7f * pulse,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // 3. Inner Bright Core (Energy Source)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, eyeColor),
                        center = center,
                        radius = radius * 0.4f
                    ),
                    radius = radius * 0.4f,
                    center = center
                )

                // 4. Circuit-like radial lines and dots
                drawCircuitDetails(center, radius, eyeColor)
            }
        }
    }
}

private fun DrawScope.drawCircuitDetails(
    center: Offset,
    radius: Float,
    color: Color
) {
    val lineCount = 8
    val innerR = radius * 0.5f
    val outerR = radius * 0.8f

    for (i in 0 until lineCount) {
        val angle = (i * 360f / lineCount) * (PI / 180).toFloat()
        val start = Offset(
            center.x + cos(angle) * innerR,
            center.y + sin(angle) * innerR
        )
        val end = Offset(
            center.x + cos(angle) * outerR,
            center.y + sin(angle) * outerR
        )
        drawLine(
            color = color.copy(alpha = 0.4f),
            start = start,
            end = end,
            strokeWidth = 1.dp.toPx()
        )
        
        // Small dots at the end
        drawCircle(
            color = color,
            radius = 2.dp.toPx(),
            center = end
        )
    }
}
