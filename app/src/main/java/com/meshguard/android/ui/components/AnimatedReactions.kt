package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedReactions(
    reactions: Map<String, String>,
    onReactionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(reactions.entries.toList()) { (userId, emoji) ->
            AnimatedReactionChip(
                emoji = emoji,
                onClick = { onReactionClick(emoji) }
            )
        }
        
        item {
            AddReactionButton(
                onClick = { /* TODO: Show emoji picker */ }
            )
        }
    }
}

@Composable
private fun AnimatedReactionChip(
    emoji: String,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "reaction_scale"
    )
    
    // Pop animation when first shown
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(emoji) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ),
        exit = scaleOut()
    ) {
        Surface(
            modifier = Modifier
                .scale(scale)
                .clickable { 
                    isPressed = true
                    onClick()
                },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
    
    // Reset pressed state
    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(150)
            isPressed = false
        }
    }
}

@Composable
private fun AddReactionButton(
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "add_reaction")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "add_button_scale"
    )
    
    Surface(
        modifier = Modifier
            .scale(scale)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "➕",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun FloatingReactionEffect(
    emoji: String,
    startPosition: androidx.compose.ui.geometry.Offset,
    onAnimationEnd: () -> Unit
) {
    val offsetY by animateFloatAsState(
        targetValue = -100f,
        animationSpec = tween(1000),
        finishedListener = { onAnimationEnd() },
        label = "floating_reaction"
    )
    
    val scale by animateFloatAsState(
        targetValue = 1.5f,
        animationSpec = tween(500),
        label = "floating_scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = 0f,
        animationSpec = tween(1000, delayMillis = 200),
        label = "floating_alpha"
    )
    
    Box(
        modifier = Modifier
            .offset(
                x = startPosition.x.dp,
                y = (startPosition.y + offsetY).dp
            )
            .scale(scale)
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White.copy(alpha = alpha)
        )
    }
}
