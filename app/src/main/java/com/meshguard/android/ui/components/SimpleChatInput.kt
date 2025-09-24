package com.meshguard.android.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel

@Composable
fun SimpleChatInput(
    sharedViewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    var message by remember { mutableStateOf("") }
    var showFeatures by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Image picker
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bytes = inputStream?.readBytes() ?: ByteArray(0)
            inputStream?.close()
            if (bytes.isNotEmpty()) {
                sharedViewModel.sendImageFast(bytes)
            }
        }
    }
    
    Column(modifier = modifier) {
        // Feature buttons
        if (showFeatures) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Emergency
                    IconButton(onClick = { 
                        showEmergencyDialog = true
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Warning, contentDescription = "Emergency", tint = Color.Red)
                            Text("SOS", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Location
                    IconButton(onClick = { 
                        sharedViewModel.sendMessage("📍 Location: 40.7128, -74.0060")
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.LocationOn, contentDescription = "Location", tint = Color.Blue)
                            Text("Location", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Status
                    IconButton(onClick = { 
                        sharedViewModel.setUserStatus("Available")
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Status", tint = Color.Green)
                            Text("Status", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Battery
                    IconButton(onClick = { 
                        sharedViewModel.sendMessage("🔋 Battery: 85%")
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Battery6Bar, contentDescription = "Battery", tint = Color.Green)
                            Text("Battery", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Network
                    IconButton(onClick = { 
                        sharedViewModel.sendMessage("📡 Network: 3 devices")
                    }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.NetworkWifi, contentDescription = "Network", tint = Color.Blue)
                            Text("Network", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        
        // Main input
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Features toggle
                IconButton(onClick = { showFeatures = !showFeatures }) {
                    Icon(
                        if (showFeatures) Icons.Filled.ExpandLess else Icons.Filled.Add,
                        contentDescription = "Features"
                    )
                }
                
                // Image button
                IconButton(onClick = { imageLauncher.launch("image/*") }) {
                    Icon(
                        Icons.Filled.Image,
                        contentDescription = "Image",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                
                // Text input
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type message...") },
                    shape = RoundedCornerShape(20.dp)
                )
                
                // Send button
                IconButton(
                    onClick = {
                        if (message.isNotBlank()) {
                            sharedViewModel.sendMessage(message)
                            message = ""
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
    
    // Emergency location sharing dialog
    if (showEmergencyDialog) {
        EmergencyLocationDialog(
            onDismiss = { showEmergencyDialog = false },
            onShareLocation = { option ->
                sharedViewModel.shareEmergencyLocation(option)
                showEmergencyDialog = false
            }
        )
    }
}
