package com.meshguard.android.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

object MeshGuardIcons {
    // Message Status
    val MessageSent: ImageVector = Icons.Filled.Check
    val MessageDelivered: ImageVector = Icons.Filled.DoneAll
    val MessagePending: ImageVector = Icons.Filled.Schedule
    val MessageFailed: ImageVector = Icons.Filled.Error
    val MessageEncrypted: ImageVector = Icons.Filled.Lock
    
    // Connectivity
    val BluetoothConnected: ImageVector = Icons.Filled.Bluetooth
    val BluetoothDisconnected: ImageVector = Icons.Filled.BluetoothDisabled
    val SignalStrength: ImageVector = Icons.Filled.SignalCellular4Bar
    val MeshNetwork: ImageVector = Icons.Filled.Hub
    val WifiDirect: ImageVector = Icons.Filled.Wifi
    
    // User & Identity
    val UserOnline: ImageVector = Icons.Filled.Person
    val UserOffline: ImageVector = Icons.Outlined.Person
    val UserVerified: ImageVector = Icons.Filled.Verified
    val PermanentKey: ImageVector = Icons.Filled.Key
    val Shield: ImageVector = Icons.Filled.Shield
    
    // Chat Types
    val PublicChat: ImageVector = Icons.Filled.Forum
    val PrivateChat: ImageVector = Icons.Filled.Lock
    val GroupChat: ImageVector = Icons.Filled.Group
    
    // Settings & Tools
    val Settings: ImageVector = Icons.Filled.Settings
    val EditNickname: ImageVector = Icons.Filled.Edit
    val DeveloperMode: ImageVector = Icons.Filled.Code
    val DebugLogs: ImageVector = Icons.Filled.BugReport
    val NetworkGraph: ImageVector = Icons.Filled.AccountTree
    
    // Device Info
    val DeviceInfo: ImageVector = Icons.Filled.PhoneAndroid
    val BleVersion: ImageVector = Icons.Filled.Info
    val RangeEstimate: ImageVector = Icons.Filled.MyLocation
    
    // Animations & Status
    val Connecting: ImageVector = Icons.Filled.Sync
    val Connected: ImageVector = Icons.Filled.CheckCircle
    val Disconnected: ImageVector = Icons.Filled.Cancel
    val Syncing: ImageVector = Icons.Filled.CloudSync
}
