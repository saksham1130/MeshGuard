package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.data.PresenceStatus

@Composable
fun AnimatedPresenceIndicator(
    status: PresenceStatus,
    modifier: Modifier = Modifier
) {
    val targetColor = when (status) {
        PresenceStatus.ONLINE -> Color(0xFF4CAF50)
        PresenceStatus.OFFLINE -> Color.Gray
    }
    
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(500),
        label = "presence_color"
    )
    
    // Pulsing effect for online status
    val infiniteTransition = rememberInfiniteTransition(label = "presence_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (status == PresenceStatus.ONLINE) 1.3f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = if (status == PresenceStatus.ONLINE) 0.8f else 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    
    Canvas(
        modifier = modifier.size(12.dp)
    ) {
        val radius = size.minDimension / 2
        
        // Outer pulse ring for online status
        if (status == PresenceStatus.ONLINE) {
            drawCircle(
                color = animatedColor.copy(alpha = pulseAlpha),
                radius = radius * pulseScale
            )
        }
        
        // Main dot
        drawCircle(
            color = animatedColor,
            radius = radius * 0.8f
        )
    }
}

@Composable
fun PulsingUserAvatar(
    displayName: String,
    permanentKey: String,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isOnline) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_scale"
    )
    
    UserAvatarWithFingerprint(
        displayName = displayName,
        permanentKey = permanentKey,
        presenceStatus = if (isOnline) PresenceStatus.ONLINE else PresenceStatus.OFFLINE,
        modifier = modifier.scale(scale)
    )
}
