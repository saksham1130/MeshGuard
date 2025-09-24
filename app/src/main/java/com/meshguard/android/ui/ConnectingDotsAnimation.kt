package com.meshguard.android.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * An offline-friendly device connection animation for MeshGuard.
 *
 * Displays several dots scattered around the screen. As the connection process starts,
 * lines smoothly appear between the dots, using fade and scale effects. The lines and dots
 * gently pulse to indicate activity and then lock in place once connected.
 * The animation loops while scanning or searching for devices.
 *
 * The design is abstract and privacy-focused, using soft, modern colors that work in both
 * light and dark mode. It's implemented using Jetpack Compose's Canvas and animation tools.
 *
 * @param modifier The modifier to be applied to the animation.
 * @param isConnected A boolean indicating whether the device is connected.
 *                    If true, the animation locks in place; otherwise, it loops.
 * @param numDots The number of dots to display in the animation (3 to 6 recommended).
 * @param animationDurationMillis The duration of one cycle of the pulsing animation in milliseconds.
 * @param dotRadius The base radius of the dots in dp.
 * @param lineStrokeWidth The stroke width of the connecting lines in dp.
 */
@Composable
fun ConnectingDotsAnimation(
    modifier: Modifier = Modifier,
    isConnected: Boolean = false,
    numDots: Int = 5,
    animationDurationMillis: Int = 2000,
    dotRadius: Float = 10f,
    lineStrokeWidth: Float = 4f
) {
    val isDarkTheme = isSystemInDarkTheme()
    val primaryColor = MaterialTheme.colorScheme.primary
    // Adjust line and dot colors for better visibility in light/dark themes
    val lineColor = if (isDarkTheme) primaryColor.copy(alpha = 0.7f) else primaryColor.copy(alpha = 0.5f)
    val dotColor = if (isDarkTheme) Color.White.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.8f)

    // Animatable for controlling the animation progress (0f to 1f)
    val animatedProgress = remember { Animatable(0f) }

    // Generate random, normalized positions for the dots once
    val dotPositions = remember {
        List(numDots) {
            Offset(
                x = Random.nextFloat(), // Normalized x-coordinate (0.0 to 1.0)
                y = Random.nextFloat()  // Normalized y-coordinate (0.0 to 1.0)
            )
        }
    }

    // Effect to manage animation state based on connection status
    LaunchedEffect(isConnected) {
        if (!isConnected) {
            // Loop animation indefinitely when scanning/searching for devices
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(animationDurationMillis, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse // Pulse back and forth
                )
            )
        } else {
            // Stop ongoing animation and animate to a final state when connected
            animatedProgress.stop()
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(500, easing = FastOutSlowInEasing) // Smooth transition to connected state
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Draw connecting lines between all pairs of dots
        for (i in dotPositions.indices) {
            for (j in i + 1 until dotPositions.size) {
                // Scale normalized dot positions to actual canvas coordinates
                val start = Offset(dotPositions[i].x * canvasWidth, dotPositions[i].y * canvasHeight)
                val end = Offset(dotPositions[j].x * canvasWidth, dotPositions[j].y * canvasHeight)

                // Determine line opacity based on connection status and animation progress
                val currentAlpha = if (isConnected) {
                    1f // Lines are fully opaque when connected
                } else {
                    // Pulsing effect for lines during scanning, ensuring visibility
                    animatedProgress.value.coerceIn(0.2f, 0.8f)
                }

                drawLine(
                    color = lineColor.copy(alpha = currentAlpha),
                    start = start,
                    end = end,
                    strokeWidth = lineStrokeWidth.dp.toPx(),
                    cap = StrokeCap.Round // Rounded caps for a softer look
                )
            }
        }

        // Draw dots at their calculated positions
        dotPositions.forEach { normalizedPosition ->
            // Scale normalized dot position to actual canvas coordinates
            val position = Offset(normalizedPosition.x * canvasWidth, normalizedPosition.y * canvasHeight)

            // Determine dot radius based on connection status and animation progress
            val currentRadius = if (isConnected) {
                dotRadius // Dots maintain fixed size when connected
            } else {
                // Pulsing effect for dots during scanning, scaling up slightly
                dotRadius * (1f + animatedProgress.value * 0.2f) // Scale up to 20% larger
            }

            drawCircle(
                color = dotColor,
                radius = currentRadius.dp.toPx(),
                center = position
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConnectingDotsAnimationPreviewScanning() {
    MaterialTheme {
        ConnectingDotsAnimation(isConnected = false)
    }
}

@Preview(showBackground = true)
@Composable
fun ConnectingDotsAnimationPreviewConnected() {
    MaterialTheme { // Use MaterialTheme for consistent preview styling
        ConnectingDotsAnimation(isConnected = true)
    }
}