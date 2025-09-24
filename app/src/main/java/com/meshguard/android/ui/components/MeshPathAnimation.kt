package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
fun MeshPathAnimation(
    hopCount: Int,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mesh_path")
    
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = if (isAnimating) {
            infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        } else {
            infiniteRepeatable(
                animation = tween(0),
                repeatMode = RepeatMode.Restart
            )
        },
        label = "path_progress"
    )
    
    val pathColor = MaterialTheme.colorScheme.primary
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        if (hopCount > 0) {
            drawMeshPath(
                hopCount = hopCount,
                progress = progress,
                color = pathColor,
                isAnimating = isAnimating
            )
        }
    }
}

private fun DrawScope.drawMeshPath(
    hopCount: Int,
    progress: Float,
    color: Color,
    isAnimating: Boolean
) {
    val width = size.width
    val height = size.height
    val nodeRadius = 8.dp.toPx()
    
    // Calculate node positions
    val nodes = mutableListOf<Offset>()
    for (i in 0..hopCount) {
        val x = (width / (hopCount + 1)) * (i + 1)
        val y = height / 2 + sin(i * 0.5) * 20 // Slight wave pattern
        nodes.add(Offset(x.toFloat(), y.toFloat()))
    }
    
    // Draw connections between nodes
    for (i in 0 until nodes.size - 1) {
        val start = nodes[i]
        val end = nodes[i + 1]
        
        // Draw connection line
        drawLine(
            color = color.copy(alpha = 0.3f),
            start = start,
            end = end,
            strokeWidth = 2.dp.toPx()
        )
        
        // Draw animated data packet
        if (isAnimating) {
            val segmentProgress = (progress * nodes.size - i).coerceIn(0f, 1f)
            if (segmentProgress > 0f) {
                val packetPos = Offset(
                    x = start.x + (end.x - start.x) * segmentProgress,
                    y = start.y + (end.y - start.y) * segmentProgress
                )
                
                // Glowing packet
                drawCircle(
                    color = color.copy(alpha = 0.8f),
                    radius = 6.dp.toPx(),
                    center = packetPos
                )
                drawCircle(
                    color = color.copy(alpha = 0.4f),
                    radius = 12.dp.toPx(),
                    center = packetPos
                )
            }
        }
    }
    
    // Draw nodes
    nodes.forEachIndexed { index, node ->
        val nodeColor = when (index) {
            0 -> Color.Green // Sender
            nodes.size - 1 -> Color.Blue // Receiver
            else -> color.copy(alpha = 0.7f) // Relay nodes
        }
        
        drawCircle(
            color = nodeColor,
            radius = nodeRadius,
            center = node
        )
        
        // Node pulse effect
        if (isAnimating) {
            val pulseRadius = nodeRadius * (1 + progress * 0.5f)
            drawCircle(
                color = nodeColor.copy(alpha = 0.3f * (1 - progress)),
                radius = pulseRadius,
                center = node
            )
        }
    }
}

@Composable
fun DeliveryPathHighlight(
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1000),
        finishedListener = { onAnimationComplete() },
        label = "delivery_highlight"
    )
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val width = size.width
        val height = size.height
        
        // Draw progress wave
        val path = Path().apply {
            moveTo(0f, height / 2)
            for (x in 0..width.toInt() step 10) {
                val y = height / 2 + sin(x * 0.02f + progress * 10) * height / 4
                lineTo(x.toFloat(), y)
            }
        }
        
        drawPath(
            path = path,
            color = Color.Green.copy(alpha = 0.8f),
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
