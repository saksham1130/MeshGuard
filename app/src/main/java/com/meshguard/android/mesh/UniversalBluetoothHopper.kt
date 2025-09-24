package com.meshguard.android.mesh

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UniversalBluetoothHopper(
    private val context: Context,
    private val bleScanner: BLEBeaconScanner
) {
    private val _activeHops = MutableStateFlow<List<HopRoute>>(emptyList())
    val activeHops: StateFlow<List<HopRoute>> = _activeHops
    
    private val _messageHops = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val messageHops: StateFlow<Map<String, List<String>>> = _messageHops
    
    companion object {
        private const val TAG = "UniversalBluetoothHopper"
    }
    
    data class HopRoute(
        val deviceAddress: String,
        val deviceName: String,
        val deviceType: String,
        val signalStrength: Int,
        val hopCount: Int,
        val isActive: Boolean
    )
    
    fun routeMessageThroughAnyDevice(message: String, targetAddress: String): Boolean {
        val availableDevices = bleScanner.meshGuardDevices.value.values.toList()
        
        // Create multi-hop route through any available Bluetooth devices
        val hopRoute = createOptimalRoute(availableDevices, targetAddress)
        
        if (hopRoute.isNotEmpty()) {
            Log.d(TAG, "Routing message through ${hopRoute.size} devices: ${hopRoute.joinToString(" -> ") { it.name ?: it.address }}")
            
            // Store hop route for visualization
            val currentHops = _messageHops.value.toMutableMap()
            currentHops[message.hashCode().toString()] = hopRoute.map { it.name ?: it.address }
            _messageHops.value = currentHops
            
            // Simulate message hopping through devices
            simulateMessageHopping(message, hopRoute)
            return true
        }
        
        return false
    }
    
    private fun createOptimalRoute(devices: List<BLEDevice>, targetAddress: String): List<BLEDevice> {
        // Filter usable devices (any Bluetooth device with decent signal)
        val usableDevices = devices.filter { device ->
            device.rssi > -85 && // Minimum signal strength
            System.currentTimeMillis() - device.lastSeen < 30000 // Seen recently
        }
        
        // Sort by priority: MeshGuard > Phones > Audio devices > Others
        val sortedDevices = usableDevices.sortedWith(
            compareByDescending<BLEDevice> { getDeviceHopPriority(it.deviceType) }
                .thenByDescending { it.rssi }
        )
        
        // Create route with up to 3 hops for optimal performance
        return sortedDevices.take(3)
    }
    
    private fun getDeviceHopPriority(deviceType: String): Int {
        return when (deviceType.lowercase()) {
            "meshguard" -> 100
            "phone", "smartphone" -> 90
            "tablet" -> 85
            "laptop", "computer" -> 80
            "smartwatch", "watch" -> 75
            "speaker", "bluetooth speaker" -> 70
            "headphones", "headset" -> 65
            "airpods", "earbuds" -> 60
            "mouse", "keyboard" -> 50
            else -> 40
        }
    }
    
    private fun simulateMessageHopping(message: String, route: List<BLEDevice>) {
        val hopRoutes = route.mapIndexed { index, device ->
            HopRoute(
                deviceAddress = device.address,
                deviceName = device.name ?: "Unknown",
                deviceType = device.deviceType,
                signalStrength = device.rssi,
                hopCount = index + 1,
                isActive = true
            )
        }
        
        _activeHops.value = hopRoutes
        Log.d(TAG, "Message hopping simulation: ${route.size} hops created")
    }
    
    fun getHopStatistics(): Map<String, Int> {
        val devices = bleScanner.meshGuardDevices.value.values
        return mapOf(
            "Total Devices" to devices.size,
            "Phones" to devices.count { it.deviceType.contains("phone", true) },
            "Audio Devices" to devices.count { 
                it.deviceType.contains("headphone", true) || 
                it.deviceType.contains("speaker", true) ||
                it.deviceType.contains("airpods", true)
            },
            "Watches" to devices.count { it.deviceType.contains("watch", true) },
            "Other Devices" to devices.count { 
                !it.deviceType.contains("phone", true) && 
                !it.deviceType.contains("headphone", true) && 
                !it.deviceType.contains("speaker", true) &&
                !it.deviceType.contains("watch", true)
            }
        )
    }
}
