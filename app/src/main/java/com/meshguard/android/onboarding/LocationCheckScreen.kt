package com.meshguard.android.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationSearching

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
fun LocationCheckScreen(
    locationStatusManager: LocationStatusManager,
    onLocationEnabled: (LocationStatus) -> Unit,
    onLocationLoading: (Boolean) -> Unit,
    onLocationNotAvailable: (LocationStatus) -> Unit
) {
    val locationStatus by locationStatusManager.locationStatus.collectAsState()
    val isChecking by locationStatusManager.isChecking.collectAsState()

    LaunchedEffect(Unit) {
        locationStatusManager.checkLocationStatus()
    }

    LaunchedEffect(locationStatus) {
        when (locationStatus) {
            LocationStatus.ENABLED -> onLocationEnabled(locationStatus)
            LocationStatus.DISABLED -> { /* Handled by content */ }
            LocationStatus.NOT_AVAILABLE -> onLocationNotAvailable(locationStatus)
            LocationStatus.UNKNOWN -> { /* Initial state, handled by isChecking */ }
            LocationStatus.CHECKING -> { /* Handled by content */ }
            LocationStatus.PERMISSION_REQUIRED -> { /* Handled by content */ }
        }
    }

    LaunchedEffect(isChecking) {
        onLocationLoading(isChecking)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (locationStatus) {
            LocationStatus.UNKNOWN, LocationStatus.CHECKING -> LocationCheckingContent()
            LocationStatus.DISABLED -> LocationDisabledContent(locationStatusManager::requestEnableLocation)
            LocationStatus.NOT_AVAILABLE -> LocationNotAvailableContent()
            LocationStatus.ENABLED -> {
                Text(
                    text = "Location Enabled!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
            }
            LocationStatus.PERMISSION_REQUIRED -> LocationPermissionRequiredContent(locationStatusManager::requestLocationPermissions)
        }
    }
}

@Composable
fun LocationCheckingContent() {
    Icon(
        imageVector = Icons.Default.LocationSearching,
        contentDescription = "Checking Location",
        tint = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Checking Location Status...",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
}

@Composable
fun LocationDisabledContent(onEnableLocation: () -> Unit) {
    Icon(
        imageVector = Icons.Default.LocationDisabled,
        contentDescription = "Location Disabled",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Location is disabled.",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "MeshGuard requires Location to scan for nearby Bluetooth devices.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        modifier = Modifier.padding(horizontal = 32.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onEnableLocation) {
        Text("Enable Location")
    }
}

@Composable
fun LocationPermissionRequiredContent(onRequestPermissions: () -> Unit) {
    Icon(
        imageVector = Icons.Default.LocationDisabled,
        contentDescription = "Location Permission Required",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Location Permission Required",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "MeshGuard requires location permissions to scan for nearby Bluetooth devices.",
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
fun LocationNotAvailableContent() {
    Icon(
        imageVector = Icons.Default.Error,
        contentDescription = "Location Not Available",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Location Not Available",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Your device does not have location services, which is required for MeshGuard.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        modifier = Modifier.padding(horizontal = 32.dp)
    )
}
