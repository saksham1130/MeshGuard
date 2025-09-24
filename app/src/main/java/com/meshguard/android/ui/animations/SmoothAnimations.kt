package com.meshguard.android.ui.animations

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer

// Smooth fade in/out animation
@Composable
fun AnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(300)) + slideInVertically(
            animationSpec = tween(300),
            initialOffsetY = { it / 4 }
        ),
        exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(
            animationSpec = tween(200),
            targetOffsetY = { -it / 4 }
        ),
        content = { content() }
    )
}

// Smooth scale animation
@Composable
fun ScaleAnimation(
    targetScale: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    Box(
        modifier = modifier.scale(scale)
    ) {
        content()
    }
}

// Smooth slide animation
@Composable
fun SlideAnimation(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInHorizontally(
            animationSpec = tween(400, easing = FastOutSlowInEasing),
            initialOffsetX = { it }
        ) + fadeIn(animationSpec = tween(400)),
        exit = slideOutHorizontally(
            animationSpec = tween(300, easing = FastOutLinearInEasing),
            targetOffsetX = { -it }
        ) + fadeOut(animationSpec = tween(300)),
        content = { content() }
    )
}

// Smooth rotation animation
@Composable
fun RotationAnimation(
    targetRotation: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "rotation"
    )
    
    Box(
        modifier = modifier.graphicsLayer(rotationZ = rotation)
    ) {
        content()
    }
}

// Smooth alpha animation
@Composable
fun AlphaAnimation(
    targetAlpha: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(300, easing = LinearEasing),
        label = "alpha"
    )
    
    Box(
        modifier = modifier.alpha(alpha)
    ) {
        content()
    }
}
