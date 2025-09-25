package com.meshguard.android.ui.viewmodel

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class EmergencyViewModel : ViewModel() {
    
    // Emergency state
    private val _isEmergencyMode = MutableStateFlow(false)
    val isEmergencyMode: StateFlow<Boolean> = _isEmergencyMode.asStateFlow()
    
    private val _emergencyContacts = MutableStateFlow<List<String>>(emptyList())
    val emergencyContacts: StateFlow<List<String>> = _emergencyContacts.asStateFlow()
    
    private val _lastKnownLocation = MutableStateFlow<String?>(null)
    val lastKnownLocation: StateFlow<String?> = _lastKnownLocation.asStateFlow()
    
    private val _batteryLevel = MutableStateFlow(100)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()
    
    private val _nearbyDevices = MutableStateFlow<List<String>>(emptyList())
    val nearbyDevices: StateFlow<List<String>> = _nearbyDevices.asStateFlow()
    
    private var toneGenerator: ToneGenerator? = null
    private var isAlarmPlaying = false
    
    // Emergency functions
    fun activateEmergencyMode() {
        _isEmergencyMode.value = true
        broadcastEmergencySignal()
    }
    
    fun deactivateEmergencyMode() {
        _isEmergencyMode.value = false
        stopAlarm()
    }
    
    // Standard SOS function for backward compatibility
    fun sendSOSMessage(message: String = "SOS - Emergency assistance needed") {
        viewModelScope.launch {
            broadcastMessage("🆘 $message")
        }
    }
    
    // Loud SOS with alarm and flashlight
    fun sendLoudSOS(context: Context, message: String = "SOS - Emergency assistance needed") {
        viewModelScope.launch {
            // Start loud alarm
            startLoudAlarm(context)
            
            // Flash screen/flashlight
            startEmergencyFlashing(context)
            
            // Vibrate continuously
            startEmergencyVibration(context)
            
            // Broadcast SOS message
            broadcastMessage("🚨 LOUD SOS: $message")
        }
    }
    
    // Silent SOS - no sound, no light, no vibration
    fun sendSilentSOS(message: String = "Silent SOS - Under threat, need help") {
        viewModelScope.launch {
            // Only send message, no alerts on sender's device
            broadcastMessage("🤫 SILENT SOS: $message")
        }
    }
    
    private fun startLoudAlarm(context: Context) {
        if (!isAlarmPlaying) {
            isAlarmPlaying = true
            toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            
            viewModelScope.launch {
                repeat(30) { // Play for 30 seconds
                    if (isAlarmPlaying) {
                        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1000)
                        delay(1000)
                    }
                }
                stopAlarm()
            }
        }
    }
    
    private fun startEmergencyFlashing(context: Context) {
        viewModelScope.launch {
            repeat(60) { // Flash for 60 times
                if (isAlarmPlaying) {
                    // Toggle flashlight (implementation would use CameraManager)
                    delay(500)
                }
            }
        }
    }
    
    private fun startEmergencyVibration(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        val pattern = longArrayOf(0, 500, 200, 500, 200, 500) // SOS pattern
        
        viewModelScope.launch {
            repeat(10) { // Vibrate SOS pattern 10 times
                if (isAlarmPlaying) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                    } else {
                        // Deprecated for API < 26
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(pattern, -1)
                    }
                    delay(3000)
                }
            }
        }
    }
    
    fun stopAlarm() {
        isAlarmPlaying = false
        toneGenerator?.release()
        toneGenerator = null
    }
    
    fun shareLocation(location: String) {
        _lastKnownLocation.value = location
        viewModelScope.launch {
            broadcastMessage("📍 Location: $location")
        }
    }
    
    fun addEmergencyContact(contact: String) {
        val current = _emergencyContacts.value.toMutableList()
        current.add(contact)
        _emergencyContacts.value = current
    }
    
    fun updateBatteryLevel(level: Int) {
        _batteryLevel.value = level
        if (level < 20) {
            broadcastMessage("🔋 Low battery: ${level}%")
        }
    }
    
    fun scanForNearbyDevices() {
        viewModelScope.launch {
            // Simulate device discovery
            _nearbyDevices.value = listOf("Device1", "Device2", "Device3")
        }
    }
    
    private fun broadcastEmergencySignal() {
        viewModelScope.launch {
            broadcastMessage("🚨 EMERGENCY MODE ACTIVATED")
        }
    }
    
    private fun broadcastMessage(message: String) {
        // Broadcast to all available channels (BLE, WiFi Direct, etc.)
        // Implementation would use actual mesh networking
    }
}
