package com.meshguard.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel

@Composable
fun StatusBar(
    sharedViewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    val batteryLevel by sharedViewModel.batteryLevel.collectAsState()
    val userStatus by sharedViewModel.userStatus.collectAsState()
    val networkStrength by sharedViewModel.networkStrength.collectAsState()
    val emergencyMode by sharedViewModel.emergencyMode.collectAsState()
    val meshDevices by sharedViewModel.meshGuardDevices.collectAsState()
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (emergencyMode) Color.Red.copy(alpha = 0.2f) 
                           else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emergency Status
            StatusItem(
                icon = if (emergencyMode) Icons.Filled.Warning else Icons.Filled.Shield,
                label = if (emergencyMode) "SOS" else "Safe",
                value = if (emergencyMode) "ACTIVE" else "Normal",
                color = if (emergencyMode) Color.Red else Color.Green
            )
            
            // Battery Level
            StatusItem(
                icon = when {
                    batteryLevel > 80 -> Icons.Filled.Battery6Bar
                    batteryLevel > 60 -> Icons.Filled.Battery5Bar
                    batteryLevel > 40 -> Icons.Filled.Battery4Bar
                    batteryLevel > 20 -> Icons.Filled.Battery3Bar
                    else -> Icons.Filled.Battery1Bar
                },
                label = "Battery",
                value = "$batteryLevel%",
                color = when {
                    batteryLevel > 50 -> Color.Green
                    batteryLevel > 20 -> Color(0xFFFF9800)
                    else -> Color.Red
                }
            )
            
            // Network Status
            StatusItem(
                icon = Icons.Filled.NetworkWifi,
                label = "Network",
                value = "${meshDevices.size} devices",
                color = when (networkStrength) {
                    "Strong" -> Color.Green
                    "Medium" -> Color(0xFFFF9800)
                    else -> Color.Red
                }
            )
            
            // User Status
            StatusItem(
                icon = when (userStatus) {
                    "Online" -> Icons.Filled.CheckCircle
                    "Away" -> Icons.Filled.Schedule
                    "Busy" -> Icons.Filled.DoNotDisturb
                    else -> Icons.Filled.Circle
                },
                label = "Status",
                value = userStatus,
                color = when (userStatus) {
                    "Online" -> Color.Green
                    "Away" -> Color(0xFFFF9800)
                    "Busy" -> Color.Red
                    else -> Color.Gray
                }
            )
            
            // Location Status
            StatusItem(
                icon = Icons.Filled.LocationOn,
                label = "Location",
                value = "Shared",
                color = Color.Blue
            )
        }
    }
}

@Composable
private fun StatusItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = color
        )
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
