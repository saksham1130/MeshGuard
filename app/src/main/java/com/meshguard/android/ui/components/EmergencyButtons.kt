package com.meshguard.android.ui.components

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meshguard.android.ui.animations.ScaleAnimation

@Composable
fun EmergencyButtons(
    onEmergencyClick: (Context) -> Unit,
    onSilentEmergencyClick: () -> Unit,
    context: Context,
    modifier: Modifier = Modifier
) {
    var emergencyPressed by remember { mutableStateOf(false) }
    var silentPressed by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Emergency Button (Loud) with pulse animation
        ScaleAnimation(targetScale = if (emergencyPressed) 0.95f else 1f) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Red)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Animated icon with rotation
                    var iconRotation by remember { mutableStateOf(0f) }
                    val rotation by animateFloatAsState(
                        targetValue = iconRotation,
                        animationSpec = tween(200),
                        label = "icon_rotation"
                    )
                    
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Emergency",
                        tint = Color.White,
                        modifier = Modifier
                            .size(48.dp)
                            .scale(rotation / 360f + 1f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Animated text
                    AnimatedContent(
                        targetState = "EMERGENCY",
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        },
                        label = "emergency_text"
                    ) { text ->
                        Text(
                            text = text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Text(
                        text = "Loud alarm + flashlight + vibration\nUse when safe to make noise",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    Button(
                        onClick = { 
                            emergencyPressed = true
                            iconRotation = 360f
                            onEmergencyClick(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Red
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SEND EMERGENCY",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
        
        // Silent Emergency Button with fade animation
        ScaleAnimation(targetScale = if (silentPressed) 0.95f else 1f) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Gray)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Animated icon with alpha
                    var iconAlpha by remember { mutableStateOf(1f) }
                    val alpha by animateFloatAsState(
                        targetValue = iconAlpha,
                        animationSpec = tween(300),
                        label = "icon_alpha"
                    )
                    
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Silent Emergency",
                        tint = Color.White.copy(alpha = alpha),
                        modifier = Modifier.size(48.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    AnimatedContent(
                        targetState = "SILENT EMERGENCY",
                        transitionSpec = {
                            slideInVertically { it } + fadeIn() togetherWith
                                    slideOutVertically { -it } + fadeOut()
                        },
                        label = "silent_text"
                    ) { text ->
                        Text(
                            text = text,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    Text(
                        text = "No sound, no light, no vibration\nUse when someone is watching you",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    Button(
                        onClick = {
                            silentPressed = true
                            iconAlpha = 0.3f
                            onSilentEmergencyClick()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SEND SILENT SOS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
