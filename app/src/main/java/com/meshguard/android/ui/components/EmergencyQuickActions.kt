package com.meshguard.android.ui.components

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun EmergencyQuickActions(
    onSilentSOSClick: () -> Unit,
    onLoudSOSClick: (Context) -> Unit,
    onLocationShare: () -> Unit,
    onStopAlarm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SOS Options Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Silent SOS - No sound, no light
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FloatingActionButton(
                    onClick = onSilentSOSClick,
                    containerColor = Color.Gray,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        Icons.Default.VolumeOff,
                        contentDescription = "Silent SOS",
                        tint = Color.White
                    )
                }
                Text("Silent SOS", color = Color.Gray)
                Text("(Under threat)", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
            
            // Loud SOS - Alarm + Flash
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FloatingActionButton(
                    onClick = { onLoudSOSClick(context) },
                    containerColor = Color.Red,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Loud SOS",
                        tint = Color.White
                    )
                }
                Text("Loud SOS", color = Color.Red)
                Text("(Alarm + Flash)", color = Color.Red, style = MaterialTheme.typography.bodySmall)
            }
        }
        
        // Other Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Location Share
            FloatingActionButton(
                onClick = onLocationShare,
                containerColor = Color.Blue,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = "Share Location",
                    tint = Color.White
                )
            }
            
            // Stop Alarm
            FloatingActionButton(
                onClick = onStopAlarm,
                containerColor = Color(0xFFFFA500),
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Default.Stop,
                    contentDescription = "Stop Alarm",
                    tint = Color.White
                )
            }
        }
    }
}
