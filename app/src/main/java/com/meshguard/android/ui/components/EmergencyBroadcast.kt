package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun EmergencyBroadcastButton(
    onEmergencyBroadcast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEmergencyDialog by remember { mutableStateOf(false) }
    var isEmergencyActive by remember { mutableStateOf(false) }
    
    // Pulsing animation for emergency state
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    // Emergency Button
    Button(
        onClick = { showEmergencyDialog = true },
        modifier = modifier
            .scale(if (isEmergencyActive) scale else 1f),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isEmergencyActive) Color.Red else Color(0xFFFF5722)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = "Emergency",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            if (isEmergencyActive) "EMERGENCY ACTIVE" else "EMERGENCY",
            fontWeight = FontWeight.Bold
        )
    }
    
    // Emergency Dialog
    if (showEmergencyDialog) {
        EmergencyDialog(
            onDismiss = { showEmergencyDialog = false },
            onSendEmergency = { message ->
                onEmergencyBroadcast(message)
                isEmergencyActive = true
                showEmergencyDialog = false
            }
        )
    }

    // Auto-deactivate after 5 minutes
    LaunchedEffect(isEmergencyActive) {
        if (isEmergencyActive) {
            delay(300000) // 5 minutes
            isEmergencyActive = false
        }
    }
}

@Composable
private fun EmergencyDialog(
    onDismiss: () -> Unit,
    onSendEmergency: (String) -> Unit
) {
    var selectedEmergency by remember { mutableStateOf("") }
    var customMessage by remember { mutableStateOf("") }
    
    val emergencyTypes = listOf(
        "🚨 HELP NEEDED - Medical Emergency",
        "🔥 FIRE - Evacuate Area",
        "⚠️ DANGER - Avoid This Location", 
        "🚗 ACCIDENT - Need Assistance",
        "🌊 FLOOD - Water Rising",
        "📍 LOST - Need Directions",
        "🔋 LOW BATTERY - Need Charging",
        "📱 CUSTOM MESSAGE"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Emergency Broadcast", color = Color.Red, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    "This will broadcast to ALL nearby devices in the mesh network.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                emergencyTypes.forEach { emergency ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedEmergency == emergency,
                            onClick = { selectedEmergency = emergency }
                        )
                        Text(
                            emergency,
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                
                if (selectedEmergency == "📱 CUSTOM MESSAGE") {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { Text("Custom Emergency Message") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val message = if (selectedEmergency == "📱 CUSTOM MESSAGE") {
                        "🚨 EMERGENCY: $customMessage"
                    } else {
                        "🚨 EMERGENCY: $selectedEmergency"
                    }
                    onSendEmergency(message)
                },
                enabled = selectedEmergency.isNotEmpty() && 
                         (selectedEmergency != "📱 CUSTOM MESSAGE" || customMessage.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("BROADCAST EMERGENCY", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
