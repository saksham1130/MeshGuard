package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.meshguard.android.model.ChatMessage

@Composable
fun AnimatedMessageStatus(
    status: ChatMessage.MessageStatus,
    modifier: Modifier = Modifier
) {
    when (status) {
        ChatMessage.MessageStatus.SENDING -> {
            PulsingIcon(
                icon = MeshGuardIcons.MessagePending,
                color = Color.Gray,
                modifier = modifier
            )
        }
        ChatMessage.MessageStatus.SENT -> {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn()
            ) {
                MessageStatusIndicator(status = status, modifier = modifier)
            }
        }
        ChatMessage.MessageStatus.DELIVERED -> {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn()
            ) {
                Row {
                    BouncingTick(color = Color.Gray, delay = 0)
                    BouncingTick(color = Color.Gray, delay = 100)
                }
            }
        }
        ChatMessage.MessageStatus.READ -> {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn()
            ) {
                Row {
                    BouncingTick(color = Color(0xFF00C853), delay = 0)
                    BouncingTick(color = Color(0xFF00C853), delay = 100)
                }
            }
        }
        ChatMessage.MessageStatus.FAILED -> {
            ShakingIcon(
                icon = MeshGuardIcons.MessageFailed,
                color = Color.Red,
                modifier = modifier
            )
        }
        else -> {
            // No indicator for received messages
        }
    }
}

@Composable
private fun BouncingTick(
    color: Color,
    delay: Long,
    modifier: Modifier = Modifier
) {
    val scale by rememberInfiniteTransition(label = "bounce").animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, delayMillis = delay.toInt()),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tick_bounce"
    )
    
    Icon(
        MeshGuardIcons.MessageSent,
        contentDescription = null,
        modifier = modifier
            .size(16.dp)
            .scale(scale),
        tint = color
    )
}

@Composable
private fun PulsingIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val alpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )
    
    Icon(
        icon,
        contentDescription = null,
        modifier = modifier.size(16.dp),
        tint = color.copy(alpha = alpha)
    )
}

@Composable
private fun ShakingIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val offsetX by rememberInfiniteTransition(label = "shake").animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_shake"
    )
    
    Icon(
        icon,
        contentDescription = null,
        modifier = modifier
            .size(16.dp)
            .offset(x = offsetX.dp),
        tint = color
    )
}
