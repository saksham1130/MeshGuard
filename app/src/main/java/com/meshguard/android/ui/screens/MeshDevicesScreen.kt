package com.meshguard.android.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.meshguard.android.R
import com.meshguard.android.mesh.BLEDevice
import com.meshguard.android.ui.viewmodel.SharedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeshDevicesScreen(navController: NavController, sharedViewModel: SharedViewModel) {
    val meshGuardDevices by sharedViewModel.meshGuardDevices.collectAsState()
    val discoveredDevices by sharedViewModel.discoveredBLEDevices.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "MeshGuard Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Mesh Network")
                            Text(
                                "${meshGuardDevices.size} devices connected",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { sharedViewModel.refreshMeshNetwork() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Network Statistics Card
            item {
                NetworkStatsCard(meshGuardDevices.values.toList(), discoveredDevices.values.toList())
            }
            
            // Connected Mesh Devices
            item {
                Text(
                    "Connected Mesh Devices",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            items(meshGuardDevices.values.toList()) { device ->
                MeshDeviceCard(device = device)
            }
            
            // Discovered Devices (not in mesh)
            if (discoveredDevices.isNotEmpty()) {
                item {
                    Text(
                        "Available Devices",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(discoveredDevices.values.filter { it.address !in meshGuardDevices.keys }) { device ->
                    AvailableDeviceCard(device = device)
                }
            }
        }
    }
}

@Composable
private fun NetworkStatsCard(meshDevices: List<BLEDevice>, allDevices: List<BLEDevice>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Network Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("Mesh Nodes", meshDevices.size.toString(), Icons.Filled.Hub)
                StatItem("Total Devices", allDevices.size.toString(), Icons.Filled.Devices)
                StatItem("Signal Avg", getAverageSignal(meshDevices), Icons.Filled.SignalWifi4Bar)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MeshDeviceCard(device: BLEDevice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Device Icon
            Icon(
                getDeviceIcon(device.deviceType),
                contentDescription = device.deviceType,
                modifier = Modifier.size(32.dp),
                tint = Color(0xFF4CAF50) // Green for connected
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Device Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    device.name ?: "Unknown Device",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    device.deviceType,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Signal: ${device.rssi} dBm",
                    style = MaterialTheme.typography.labelSmall,
                    color = getSignalColor(device.rssi)
                )
            }
            
            // Connection Status
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF4CAF50).copy(alpha = 0.2f)
            ) {
                Text(
                    "CONNECTED",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AvailableDeviceCard(device: BLEDevice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                getDeviceIcon(device.deviceType),
                contentDescription = device.deviceType,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    device.name ?: "Unknown Device",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    device.deviceType,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
            ) {
                Text(
                    "AVAILABLE",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getDeviceIcon(type: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type.lowercase()) {
        "phone", "smartphone" -> Icons.Filled.Phone
        "headphones", "airpods", "earbuds" -> Icons.Filled.Headphones
        "speaker" -> Icons.Filled.Speaker
        "watch", "smartwatch" -> Icons.Filled.Watch
        "laptop", "computer" -> Icons.Filled.Computer
        "meshguard" -> Icons.Filled.Security
        else -> Icons.Filled.Bluetooth
    }
}

private fun getSignalColor(rssi: Int): Color {
    return when {
        rssi > -50 -> Color(0xFF4CAF50) // Excellent - Green
        rssi > -70 -> Color(0xFF8BC34A) // Good - Light Green
        rssi > -85 -> Color(0xFFFF9800) // Fair - Orange
        else -> Color(0xFFF44336) // Poor - Red
    }
}

private fun getAverageSignal(devices: List<BLEDevice>): String {
    if (devices.isEmpty()) return "N/A"
    val avgRssi = devices.map { it.rssi }.average()
    return when {
        avgRssi > -50 -> "Excellent"
        avgRssi > -70 -> "Good"
        avgRssi > -85 -> "Fair"
        else -> "Weak"
    }
}
