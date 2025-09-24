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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel

@Composable
fun SuperChatInput(
    sharedViewModel: SharedViewModel,
    modifier: Modifier = Modifier
) {
    var message by remember { mutableStateOf("") }
    var showFeatures by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    // Image picker
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bytes = inputStream?.readBytes() ?: ByteArray(0)
            inputStream?.close()
            sharedViewModel.sendImageFast(bytes)
        }
    }
    
    Column(modifier = modifier) {
        // Feature buttons row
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
                    // Feature 1: Emergency Alert
                    IconButton(
                        onClick = { 
                            sharedViewModel.sendMessage("🚨 EMERGENCY ALERT - Need immediate help!")
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Warning, contentDescription = "Emergency", tint = Color.Red)
                            Text("SOS", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Feature 2: Location Share
                    IconButton(
                        onClick = { 
                            sharedViewModel.sendMessage("📍 Location: Lat 40.7128, Lng -74.0060 (NYC)")
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.LocationOn, contentDescription = "Location", tint = Color.Blue)
                            Text("Location", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Feature 3: Quick Status
                    IconButton(
                        onClick = { 
                            sharedViewModel.sendMessage("✅ Status: Online and available")
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Status", tint = Color.Green)
                            Text("Status", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Feature 4: Battery Level
                    IconButton(
                        onClick = { 
                            sharedViewModel.sendMessage("🔋 Battery: 85% - Device ready")
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Battery6Bar, contentDescription = "Battery", tint = Color(0xFF4CAF50))
                            Text("Battery", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    
                    // Feature 5: Network Info
                    IconButton(
                        onClick = { 
                            sharedViewModel.sendMessage("📡 Network: 5 devices connected, signal strong")
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.NetworkWifi, contentDescription = "Network", tint = Color(0xFF2196F3))
                            Text("Network", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        
        // Main input row
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Features toggle
                IconButton(
                    onClick = { showFeatures = !showFeatures }
                ) {
                    Icon(
                        if (showFeatures) Icons.Filled.ExpandLess else Icons.Filled.Add,
                        contentDescription = "Features",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                // Image button
                IconButton(
                    onClick = { imageLauncher.launch("image/*") }
                ) {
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
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 3
                )
                
                // Voice/Send button
                IconButton(
                    onClick = {
                        if (message.isBlank()) {
                            // Simulate voice message
                            val fakeAudio = ByteArray(1000) { it.toByte() }
                            sharedViewModel.sendVoiceFast(fakeAudio)
                        } else {
                            sharedViewModel.sendMessage(message)
                            message = ""
                        }
                    }
                ) {
                    Icon(
                        if (message.isBlank()) Icons.Filled.Mic else Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (message.isBlank()) "Voice" else "Send",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
