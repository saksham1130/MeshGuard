package com.meshguard.android.ui.screens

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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.meshguard.android.ui.components.EmergencyButtons
import com.meshguard.android.ui.viewmodel.EmergencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    emergencyViewModel: EmergencyViewModel = viewModel()
) {
    val context = LocalContext.current
    val isEmergencyMode by emergencyViewModel.isEmergencyMode.collectAsState()
    val batteryLevel by emergencyViewModel.batteryLevel.collectAsState()
    val nearbyDevices by emergencyViewModel.nearbyDevices.collectAsState()
    val lastLocation by emergencyViewModel.lastKnownLocation.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Emergency Mode Toggle
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isEmergencyMode) Color.Red else MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isEmergencyMode) "🚨 EMERGENCY MODE ACTIVE" else "Emergency Mode",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEmergencyMode) Color.White else MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = {
                        if (isEmergencyMode) {
                            emergencyViewModel.deactivateEmergencyMode()
                        } else {
                            emergencyViewModel.activateEmergencyMode()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEmergencyMode) Color.White else Color.Red
                    )
                ) {
                    Text(
                        text = if (isEmergencyMode) "Deactivate" else "Activate Emergency",
                        color = if (isEmergencyMode) Color.Red else Color.White
                    )
                }
            }
        }
        
        // Emergency Buttons with Descriptions
        EmergencyButtons(
            onEmergencyClick = { ctx -> emergencyViewModel.sendLoudSOS(ctx) },
            onSilentEmergencyClick = { emergencyViewModel.sendSilentSOS() },
            context = context
        )
        
        // Status Information
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("System Status", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Battery Level:")
                    Text("$batteryLevel%", color = if (batteryLevel < 20) Color.Red else Color.Green)
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Nearby Devices:")
                    Text("${nearbyDevices.size} found")
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Last Location:")
                    Text(lastLocation ?: "Unknown")
                }
            }
        }
        
        // Offline Features
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Offline Features", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mesh Network")
                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = Color.Green)
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bluetooth LE")
                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = Color.Green)
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("WiFi Direct")
                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = Color.Green)
                }
                
                Button(
                    onClick = { emergencyViewModel.scanForNearbyDevices() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Scan for Devices")
                }
            }
        }
    }
}
