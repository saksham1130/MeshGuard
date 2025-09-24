package com.meshguard.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MeshRoutingVisualizer(
    routingPath: List<String>,
    canReachTarget: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Route,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Message Routing Path",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            
            if (routingPath.isEmpty()) {
                // No route available
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "No routing path available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Text(
                    text = "Messages can only reach devices with MeshGuard installed nearby.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            } else {
                // Show routing path
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                ) {
                    drawRoutingPath(routingPath, canReachTarget)
                }
                
                // Path explanation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hops: ${routingPath.size - 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (canReachTarget) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                            contentDescription = null,
                            tint = if (canReachTarget) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (canReachTarget) "Reachable" else "Limited Range",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (canReachTarget) Color(0xFF4CAF50) else Color(0xFFFF9800)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRoutingPath(
    routingPath: List<String>,
    canReachTarget: Boolean
) {
    if (routingPath.isEmpty()) return
    
    val nodeRadius = 12.dp.toPx()
    val spacing = size.width / (routingPath.size + 1)
    val centerY = size.height / 2
    
    // Draw connections
    for (i in 0 until routingPath.size - 1) {
        val startX = spacing * (i + 1)
        val endX = spacing * (i + 2)
        
        val connectionColor = if (canReachTarget) {
            androidx.compose.ui.graphics.Color(0xFF4CAF50)
        } else {
            androidx.compose.ui.graphics.Color(0xFFFF9800)
        }
        
        drawLine(
            color = connectionColor,
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = 3.dp.toPx()
        )
    }
    
    // Draw nodes
    routingPath.forEachIndexed { index, _ ->
        val x = spacing * (index + 1)
        
        val nodeColor = when (index) {
            0 -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Source (you)
            routingPath.size - 1 -> if (canReachTarget) {
                androidx.compose.ui.graphics.Color(0xFF4CAF50) // Target (reachable)
            } else {
                androidx.compose.ui.graphics.Color(0xFFFF9800) // Target (limited)
            }
            else -> androidx.compose.ui.graphics.Color(0xFF9C27B0) // Relay nodes
        }
        
        // Outer ring
        drawCircle(
            color = nodeColor.copy(alpha = 0.3f),
            radius = nodeRadius * 1.5f,
            center = Offset(x, centerY)
        )
        
        // Inner node
        drawCircle(
            color = nodeColor,
            radius = nodeRadius,
            center = Offset(x, centerY)
        )
        
        // Node border
        drawCircle(
            color = androidx.compose.ui.graphics.Color.White,
            radius = nodeRadius,
            center = Offset(x, centerY),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
