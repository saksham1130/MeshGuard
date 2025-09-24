package com.meshguard.android

import android.app.Application
import android.bluetooth.BluetoothManager
import android.content.Context
import android.location.LocationManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel

import com.meshguard.android.onboarding.BluetoothStatus
import com.meshguard.android.onboarding.LocationStatus
import com.meshguard.android.onboarding.OnboardingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import android.util.Log

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _onboardingState = MutableStateFlow(OnboardingState.INITIALIZING)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _bluetoothStatus = MutableStateFlow(BluetoothStatus.UNKNOWN)
    val bluetoothStatus: StateFlow<BluetoothStatus> = _bluetoothStatus.asStateFlow()

    private val _isBluetoothLoading = MutableStateFlow(false)
    val isBluetoothLoading: StateFlow<Boolean> = _isBluetoothLoading.asStateFlow()

    private val _locationStatus = MutableStateFlow(LocationStatus.UNKNOWN)
    val locationStatus: StateFlow<LocationStatus> = _locationStatus.asStateFlow()

    private val _isLocationLoading = MutableStateFlow(false)
    val isLocationLoading: StateFlow<Boolean> = _isLocationLoading.asStateFlow()

    

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<String>()
    val navigationEvents: SharedFlow<String> = _navigationEvents

    init {
        checkBluetoothStatus()
        checkLocationStatus()
        updateOnboardingStateBasedOnStatus()
    }

    private fun updateOnboardingStateBasedOnStatus() {
        val currentBluetoothStatus = _bluetoothStatus.value
        val currentLocationStatus = _locationStatus.value

        if (currentBluetoothStatus == BluetoothStatus.ENABLED && currentLocationStatus == LocationStatus.ENABLED) {
            updateOnboardingState(OnboardingState.COMPLETE)
        } else if (currentBluetoothStatus == BluetoothStatus.DISABLED ||
                   currentBluetoothStatus == BluetoothStatus.NOT_SUPPORTED ||
                   currentLocationStatus == LocationStatus.DISABLED ||
                   currentLocationStatus == LocationStatus.NOT_AVAILABLE) {
            // Assuming if either is not enabled, we need to go through permission explanation/request
            updateOnboardingState(OnboardingState.PERMISSION_EXPLANATION)
        } else {
            // If still checking or unknown, remain in INITIALIZING or handle accordingly
            // For now, we'll assume the initial checks are synchronous enough
            Log.d("MainViewModel", "Still in INITIALIZING, waiting for status updates.")
        }
    }

    fun navigateToMainApp() {
        viewModelScope.launch {
            _navigationEvents.emit("nicknameScreen")
        }
    }

    fun updateOnboardingState(newState: OnboardingState) {
        if (_onboardingState.value != newState) {
            Log.d("MainViewModel", "Updating onboarding state from ${_onboardingState.value} to $newState")
            _onboardingState.value = newState
        }
    }

    fun updateBluetoothStatus(newStatus: BluetoothStatus) {
        _bluetoothStatus.value = newStatus
    }

    fun updateBluetoothLoading(isLoading: Boolean) {
        _isBluetoothLoading.value = isLoading
    }

    fun updateLocationStatus(newStatus: LocationStatus) {
        _locationStatus.value = newStatus
    }

    fun updateLocationLoading(isLoading: Boolean) {
        _isLocationLoading.value = isLoading
    }

    

    fun updateErrorMessage(message: String?) {
        _errorMessage.value = message
    }

    fun checkBluetoothStatus() {
        val bluetoothManager = getApplication<Application>().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter = bluetoothManager.adapter
        Log.e("MainViewModel", "checkBluetoothStatus: bluetoothAdapter.isEnabled = ${bluetoothAdapter?.isEnabled}")
        val newStatus = if (bluetoothAdapter?.isEnabled == true) BluetoothStatus.ENABLED else BluetoothStatus.DISABLED
        if (_bluetoothStatus.value != newStatus) {
            _bluetoothStatus.value = newStatus
            Log.e("MainViewModel", "Bluetooth status updated to: $newStatus")
        }
    }

    fun checkLocationStatus() {
        val locationManager = getApplication<Application>().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val newStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Log.e("MainViewModel", "checkLocationStatus: locationManager.isLocationEnabled = ${locationManager.isLocationEnabled}")
            if (locationManager.isLocationEnabled) LocationStatus.ENABLED else LocationStatus.DISABLED
        } else {
            @Suppress("DEPRECATION")
            val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            Log.e("MainViewModel", "checkLocationStatus (deprecated): GPS_PROVIDER enabled = $gpsEnabled, NETWORK_PROVIDER enabled = $networkEnabled")
            if (gpsEnabled || networkEnabled) LocationStatus.ENABLED else LocationStatus.DISABLED
        }
        if (_locationStatus.value != newStatus) {
            _locationStatus.value = newStatus
            Log.d("MainViewModel", "Location status updated to: $newStatus")
        }
    }
}