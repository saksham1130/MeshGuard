package com.meshguard.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MeshNetworkVisualizer(
    sharedViewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    val connectedDevices by sharedViewModel.connectedDevices.collectAsState()
    val primaryColor = MaterialTheme.colorScheme.primary
    
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            drawMeshNetwork(
                deviceCount = connectedDevices.size,
                color = primaryColor,
                drawScope = this
            )
        }
    }
}

private fun drawMeshNetwork(
    deviceCount: Int,
    color: Color,
    drawScope: DrawScope
) {
    val center = Offset(drawScope.size.width / 2, drawScope.size.height / 2)
    val radius = minOf(drawScope.size.width, drawScope.size.height) / 3
    
    // Draw center node
    drawScope.drawCircle(
        color = color,
        radius = 8f,
        center = center
    )
    
    // Draw connected devices
    repeat(deviceCount.coerceAtMost(8)) { index ->
        val angle = (index * 2 * Math.PI / 8).toFloat()
        val deviceCenter = Offset(
            center.x + cos(angle) * radius,
            center.y + sin(angle) * radius
        )
        
        // Draw connection line
        drawScope.drawLine(
            color = color.copy(alpha = 0.5f),
            start = center,
            end = deviceCenter,
            strokeWidth = 2f
        )
        
        // Draw device node
        drawScope.drawCircle(
            color = color,
            radius = 6f,
            center = deviceCenter
        )
    }
}
