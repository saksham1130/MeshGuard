package com.meshguard.android.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.data.PresenceStatus

@Composable
fun DeviceInfoCard(
    displayName: String,
    permanentKey: String,
    bleVersion: String,
    signalStrength: Int,
    presenceStatus: PresenceStatus,
    rangeEstimate: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // User avatar with fingerprint
            UserAvatarWithFingerprint(
                displayName = displayName,
                permanentKey = permanentKey,
                presenceStatus = presenceStatus,
                size = 48
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Device info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // BLE version
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            MeshGuardIcons.BluetoothConnected,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bleVersion,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    // Signal strength
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            MeshGuardIcons.SignalStrength,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = when {
                                signalStrength > -50 -> Color.Green
                                signalStrength > -70 -> Color(0xFFFF9800)
                                else -> Color.Red
                            }
                        )
                        Text(
                            text = "${signalStrength}dBm",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    // Range estimate
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            MeshGuardIcons.RangeEstimate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = rangeEstimate,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // Connection status
            Icon(
                if (presenceStatus == PresenceStatus.ONLINE) 
                    MeshGuardIcons.Connected 
                else 
                    MeshGuardIcons.Disconnected,
                contentDescription = null,
                tint = if (presenceStatus == PresenceStatus.ONLINE) 
                    Color.Green 
                else 
                    Color.Gray
            )
        }
    }
}
