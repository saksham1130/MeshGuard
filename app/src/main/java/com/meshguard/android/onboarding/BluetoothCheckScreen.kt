package com.meshguard.android.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BluetoothCheckScreen(
    bluetoothStatusManager: BluetoothStatusManager,
    onBluetoothEnabled: (BluetoothStatus) -> Unit,
    onBluetoothLoading: (Boolean) -> Unit,
    onBluetoothNotSupported: (BluetoothStatus) -> Unit
) {
    val bluetoothStatus by bluetoothStatusManager.bluetoothStatus.collectAsState()
    val isChecking by bluetoothStatusManager.isChecking.collectAsState()

    LaunchedEffect(Unit) {
        bluetoothStatusManager.checkBluetoothStatus()
    }

    LaunchedEffect(bluetoothStatus) {
        when (bluetoothStatus) {
            BluetoothStatus.ENABLED -> onBluetoothEnabled(bluetoothStatus)
            BluetoothStatus.DISABLED -> { /* Handled by content */ }
            BluetoothStatus.NOT_SUPPORTED -> onBluetoothNotSupported(bluetoothStatus)
            BluetoothStatus.UNKNOWN -> { /* Initial state, handled by isChecking */ }
            BluetoothStatus.CHECKING -> { /* Handled by content */ }
            BluetoothStatus.PERMISSION_REQUIRED -> { /* Handled by content */ }
        }
    }

    LaunchedEffect(isChecking) {
        onBluetoothLoading(isChecking)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (bluetoothStatus) {
            BluetoothStatus.UNKNOWN, BluetoothStatus.CHECKING -> BluetoothCheckingContent()
            BluetoothStatus.DISABLED -> BluetoothDisabledContent(bluetoothStatusManager::requestEnableBluetooth)
            BluetoothStatus.NOT_SUPPORTED -> BluetoothNotSupportedContent()
            BluetoothStatus.ENABLED -> {
                Text(
                    text = "Bluetooth Enabled!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
            }
            BluetoothStatus.PERMISSION_REQUIRED -> BluetoothPermissionRequiredContent(bluetoothStatusManager::requestBluetoothPermissions)
        }
    }
}

@Composable
fun BluetoothCheckingContent() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.BluetoothSearching,
        contentDescription = "Checking Bluetooth",
                tint = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Checking Bluetooth Status...",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
}

@Composable
fun BluetoothDisabledContent(onEnableBluetooth: () -> Unit) {
    Icon(
        imageVector = Icons.Default.BluetoothDisabled,
        contentDescription = "Bluetooth Disabled",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Bluetooth is disabled.",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "MeshGuard requires Bluetooth to connect with nearby devices.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        modifier = Modifier.padding(horizontal = 32.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onEnableBluetooth) {
        Text("Enable Bluetooth")
    }
}

@Composable
fun BluetoothPermissionRequiredContent(onRequestPermissions: () -> Unit) {
    Icon(
        imageVector = Icons.Default.BluetoothDisabled,
        contentDescription = "Bluetooth Permission Required",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Bluetooth Permission Required",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "MeshGuard requires Bluetooth permissions to discover and connect to nearby devices.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        modifier = Modifier.padding(horizontal = 32.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onRequestPermissions) {
        Text("Grant Permissions")
    }
}

@Composable
fun BluetoothNotSupportedContent() {
    Icon(
        imageVector = Icons.Default.Error,
        contentDescription = "Bluetooth Not Supported",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Bluetooth Not Supported",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Your device does not support Bluetooth, which is required for MeshGuard.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        modifier = Modifier.padding(horizontal = 32.dp)
    )
}
