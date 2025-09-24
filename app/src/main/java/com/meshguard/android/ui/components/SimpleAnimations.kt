package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.data.PresenceStatus
import com.meshguard.android.model.ChatMessage

@Composable
fun SimpleTypingIndicator(
    userName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$userName is typing",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        
        // Simple animated dots
        repeat(3) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "typing_$index")
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_scale_$index"
            )
            
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .scale(scale)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
            if (index < 2) Spacer(modifier = Modifier.width(2.dp))
        }
    }
}

@Composable
fun SimplePresenceIndicator(
    status: PresenceStatus,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        PresenceStatus.ONLINE -> Color(0xFF4CAF50)
        PresenceStatus.OFFLINE -> Color.Gray
    }
    
    Canvas(modifier = modifier.size(12.dp)) {
        drawCircle(color = color, radius = size.minDimension / 2)
    }
}

@Composable
fun SimpleMessageStatus(
    status: ChatMessage.MessageStatus,
    modifier: Modifier = Modifier
) {
    when (status) {
        ChatMessage.MessageStatus.SENT -> {
            Icon(
                Icons.Filled.Check,
                contentDescription = "Sent",
                modifier = modifier.size(16.dp),
                tint = Color.Gray
            )
        }
        ChatMessage.MessageStatus.DELIVERED -> {
            Row {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Delivered",
                    modifier = modifier.size(16.dp),
                    tint = Color.Gray
                )
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Delivered",
                    modifier = modifier.size(16.dp),
                    tint = Color.Gray
                )
            }
        }
        ChatMessage.MessageStatus.READ -> {
            Row {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Read",
                    modifier = modifier.size(16.dp),
                    tint = Color(0xFF00C853)
                )
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Read",
                    modifier = modifier.size(16.dp),
                    tint = Color(0xFF00C853)
                )
            }
        }
        else -> {
            // No indicator
        }
    }
}
