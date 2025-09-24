package com.meshguard.android.core.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun ConnectingDotsAnimation(modifier: Modifier = Modifier) {
    val numDots = 5
    val connectionColor = Color(0xFF64B5F6) // Soft blue
    val dotColor = Color(0xFF42A5F5) // Slightly darker blue for dots

    val dotPositions = remember {
        List(numDots) {
            Offset(
                x = Random.nextFloat() * 1000, // Placeholder, will be adjusted by Canvas size
                y = Random.nextFloat() * 1000  // Placeholder
            )
        }
    }

    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val dotRadius = 8.dp.toPx() // Convert dp to pixels for Canvas drawing

        // Adjust dot positions based on canvas size
        val actualDotPositions = dotPositions.map {
            Offset(
                x = it.x % canvasWidth,
                y = it.y % canvasHeight
            )
        }

        // Draw lines
        for (i in actualDotPositions.indices) {
            for (j in i + 1 until actualDotPositions.size) {
                val start = actualDotPositions[i]
                val end = actualDotPositions[j]
                drawLine(
                    color = connectionColor.copy(alpha = animatedProgress.value),
                    start = start,
                    end = end,
                    strokeWidth = 2.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }

        // Draw dots
        actualDotPositions.forEach { position ->
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = position,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = dotColor.copy(alpha = 0.3f),
                radius = dotRadius * (1 + animatedProgress.value * 0.5f), // Pulse effect
                center = position,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}
