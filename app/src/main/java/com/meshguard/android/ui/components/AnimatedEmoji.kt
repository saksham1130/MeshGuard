package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun AnimatedEmojiEffect(
    emoji: String,
    isVisible: Boolean,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animationStarted by remember { mutableStateOf(false) }
    
    // Animation values
    val scale by animateFloatAsState(
        targetValue = if (isVisible && animationStarted) 2.5f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isVisible && animationStarted) 0f else 1f,
        animationSpec = tween(
            durationMillis = 1500,
            easing = EaseOutCubic
        )
    )
    
    val offsetY by animateFloatAsState(
        targetValue = if (isVisible && animationStarted) -100f else 0f,
        animationSpec = tween(
            durationMillis = 1500,
            easing = EaseOutCubic
        )
    )
    
    val rotation by animateFloatAsState(
        targetValue = if (isVisible && animationStarted) Random.nextFloat() * 360f else 0f,
        animationSpec = tween(
            durationMillis = 1500,
            easing = EaseOutCubic
        )
    )
    
    LaunchedEffect(isVisible) {
        if (isVisible) {
            animationStarted = true
            delay(1500)
            onAnimationEnd()
        }
    }
    
    if (isVisible) {
        Text(
            text = emoji,
            fontSize = 24.sp,
            modifier = modifier
                .scale(scale)
                .alpha(alpha)
                .graphicsLayer {
                    translationY = offsetY
                    rotationZ = rotation
                }
        )
    }
}

@Composable
fun FloatingEmojis(
    emojis: List<String>,
    modifier: Modifier = Modifier
) {
    val activeEmojis = remember { mutableStateListOf<Pair<String, Int>>() }
    
    LaunchedEffect(emojis) {
        emojis.forEach { emoji ->
            val id = Random.nextInt()
            activeEmojis.add(emoji to id)
            
            // Remove after animation
            delay(1600)
            activeEmojis.removeAll { it.second == id }
        }
    }
    
    Box(modifier = modifier) {
        activeEmojis.forEach { (emoji, id) ->
            AnimatedEmojiEffect(
                emoji = emoji,
                isVisible = true,
                onAnimationEnd = { 
                    activeEmojis.removeAll { it.second == id }
                },
                modifier = Modifier
                    .offset(
                        x = Random.nextInt(-50, 50).dp,
                        y = Random.nextInt(-20, 20).dp
                    )
            )
        }
    }
}

@Composable
fun PulsingEmoji(
    emoji: String,
    isPulsing: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isPulsing) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = if (isPulsing) 5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Text(
        text = emoji,
        fontSize = 20.sp,
        modifier = modifier
            .scale(scale)
            .graphicsLayer { rotationZ = rotation }
    )
}
