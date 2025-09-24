package com.meshguard.android.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.meshguard.android.ui.animations.ScaleAnimation
import kotlin.math.sqrt

@Composable
fun PatternLockDialog(
    title: String,
    onDismiss: () -> Unit,
    onPatternComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pattern by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        showDialog = true
    }
    
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(
            visible = showDialog,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                initialOffsetY = { it }
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                animationSpec = tween(200),
                targetOffsetY = { it }
            ) + fadeOut(animationSpec = tween(200))
        ) {
            Card(
                modifier = modifier.padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Animated title
                    AnimatedContent(
                        targetState = title,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        },
                        label = "title"
                    ) { titleText ->
                        Text(
                            text = titleText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Animated pattern grid
                    ScaleAnimation(targetScale = 1f) {
                        PatternGrid(
                            pattern = pattern,
                            onPatternChange = { newPattern ->
                                pattern = newPattern
                                if (newPattern.length >= 4) {
                                    onPatternComplete(newPattern)
                                } else if (newPattern.length > 0) {
                                    showError = newPattern.length < 4
                                }
                            },
                            modifier = Modifier.size(250.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Animated instruction text
                    AnimatedContent(
                        targetState = if (showError) "Pattern too short (minimum 4 dots)" else "Draw pattern (minimum 4 dots)",
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        },
                        label = "instruction"
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (showError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Animated buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScaleAnimation(targetScale = 1f) {
                            TextButton(onClick = onDismiss) {
                                Text("Cancel")
                            }
                        }
                        
                        ScaleAnimation(targetScale = 1f) {
                            TextButton(
                                onClick = {
                                    pattern = ""
                                    showError = false
                                }
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternGrid(
    pattern: String,
    onPatternChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var currentPattern by remember { mutableStateOf("") }
    var animatedDots by remember { mutableStateOf(setOf<Int>()) }
    
    // Animate dots when pattern changes
    LaunchedEffect(pattern) {
        if (pattern.isNotEmpty()) {
            val dots = pattern.map { it.toString().toIntOrNull() ?: 0 }.toSet()
            animatedDots = dots
        } else {
            animatedDots = emptySet()
        }
    }
    
    Box(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(12.dp)
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPattern = ""
                        // Simple pattern detection - in real implementation would be more sophisticated
                        val dotNumber = getDotFromPosition(offset, size.width.toFloat(), size.height.toFloat())
                        if (dotNumber > 0) {
                            currentPattern = dotNumber.toString()
                            onPatternChange(currentPattern)
                        }
                    },
                    onDragEnd = {
                        // Pattern complete
                    },
                    onDrag = { _, _ ->
                        // Continue pattern detection
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPatternGrid(this, animatedDots)
        }
    }
}

private fun drawPatternGrid(drawScope: DrawScope, activeDots: Set<Int>) {
    val dotRadius = 20f
    val spacing = drawScope.size.width / 4
    
    // Draw 3x3 grid of dots with animation
    for (row in 0..2) {
        for (col in 0..2) {
            val x = spacing + col * spacing
            val y = spacing + row * spacing
            val dotNumber = row * 3 + col + 1
            
            val isActive = activeDots.contains(dotNumber)
            val color = if (isActive) Color.Blue else Color.Gray
            val radius = if (isActive) dotRadius * 1.2f else dotRadius
            
            drawScope.drawCircle(
                color = color,
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

private fun getDotFromPosition(offset: Offset, width: Float, height: Float): Int {
    val spacing = width / 4
    val col = ((offset.x - spacing / 2) / spacing).toInt()
    val row = ((offset.y - spacing / 2) / spacing).toInt()
    
    return if (row in 0..2 && col in 0..2) {
        row * 3 + col + 1
    } else {
        0
    }
}
