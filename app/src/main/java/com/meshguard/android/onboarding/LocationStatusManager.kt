package com.meshguard.android.onboarding

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocationStatusManager(
    private val context: Context,
    private val activity: ComponentActivity
) {

    companion object {
        private const val TAG = "LocationStatusManager"
    }

    private var locationManager: LocationManager? = null
    private var locationSettingsLauncher: ActivityResultLauncher<Intent>? = null
    private var permissionLauncher: ActivityResultLauncher<Array<String>>? = null

    private val _locationStatus = MutableStateFlow(LocationStatus.UNKNOWN)
    val locationStatus: StateFlow<LocationStatus> = _locationStatus.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    init {
        setupLocationManager()
        setupLocationSettingsLauncher()
        setupPermissionLauncher()
    }

    private fun setupLocationManager() {
        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    }

    private fun setupLocationSettingsLauncher() {
        locationSettingsLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { _ ->
            checkLocationStatus()
        }
    }

    private fun setupPermissionLauncher() {
        permissionLauncher = activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions.values.all { it }) {
                Log.d(TAG, "All location permissions granted.")
                checkLocationStatus()
            } else {
                Log.w(TAG, "Not all location permissions were granted.")
                _locationStatus.value = LocationStatus.PERMISSION_REQUIRED
            }
        }
    }

    fun checkLocationStatus() {
        _isChecking.value = true
        _locationStatus.value = LocationStatus.CHECKING

        if (!hasLocationPermissions()) {
            _locationStatus.value = LocationStatus.PERMISSION_REQUIRED
            _isChecking.value = false
            return
        }

        when {
            locationManager == null -> {
                _locationStatus.value = LocationStatus.NOT_AVAILABLE
                Log.d(TAG, "Location services not available on this device.")
            }
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
            locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true -> {
                _locationStatus.value = LocationStatus.ENABLED
                Log.d(TAG, "Location is enabled.")
            }
            else -> {
                _locationStatus.value = LocationStatus.DISABLED
                Log.d(TAG, "Location is disabled.")
            }
        }
        _isChecking.value = false
    }

    fun requestEnableLocation() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        locationSettingsLauncher?.launch(intent)
        Log.d(TAG, "Requested user to enable location via settings.")
    }

    fun requestLocationPermissions() {
        permissionLauncher?.launch(getRequiredLocationPermissions())
    }

    private fun hasLocationPermissions(): Boolean {
        return getRequiredLocationPermissions().all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun getRequiredLocationPermissions(): Array<String> {
        return arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    fun isLocationEnabled(): Boolean {
        return locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
               locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
    }

    fun getDiagnostics(): String {
        return buildString {
            appendLine("Location Status Manager Diagnostics:")
            appendLine("Location Manager: ${locationManager != null}")
            appendLine("Location Enabled: ${isLocationEnabled()}")
            appendLine("Current Status: ${locationStatus.value}")
            appendLine()
        }
    }

    fun logLocationStatus() {
        Log.d(TAG, getDiagnostics())
    }

    fun getStatusMessage(status: LocationStatus): String {
        return when (status) {
            LocationStatus.UNKNOWN -> "Unknown location status."
            LocationStatus.CHECKING -> "Checking location status..."
            LocationStatus.ENABLED -> "Location is enabled."
            LocationStatus.DISABLED -> "Location is disabled. Please enable it."
            LocationStatus.NOT_AVAILABLE -> "Location services are not available on this device."
            LocationStatus.PERMISSION_REQUIRED -> "Location permissions are required to scan for nearby devices."
        }
    }
}
