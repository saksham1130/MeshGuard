package com.meshguard.android.mesh

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.StateFlow

class BluetoothMeshHopper(
    private val context: Context,
    private val bleScanner: BLEBeaconScanner
) {
    private val bluetoothAdapter: BluetoothAdapter? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        // Android 6.0+ (API 23+) - Use BluetoothManager
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    } else {
        // Fallback for older versions
        @Suppress("DEPRECATION")
        BluetoothAdapter.getDefaultAdapter()
    }
    
    companion object {
        private const val TAG = "BluetoothMeshHopper"
        
        // Signal strength thresholds adjusted for different device generations
        private val SIGNAL_THRESHOLD_MODERN = -80 // Android 12+ devices (better radio)
        private val SIGNAL_THRESHOLD_STANDARD = -75 // Android 9-11 devices
    }
    
    fun getAvailableHops(): List<BLEDevice> {
        // Return all discovered Bluetooth devices as potential hops
        return bleScanner.meshGuardDevices.value.values.toList()
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun findBestHopToTarget(_targetAddress: String): BLEDevice? {
        val availableHops = getAvailableHops()
        
        // Get appropriate signal threshold based on Android version
        val signalThreshold = getSignalThresholdForDevice()
        
        // Prioritize by signal strength and device type
        return availableHops
            .filter { it.rssi > signalThreshold } // Use version-appropriate signal threshold
            .sortedWith(compareByDescending<BLEDevice> { it.hasMeshGuard } // MeshGuard devices first
                .thenByDescending { getDevicePriority(it.deviceType) } // Then by device type
                .thenByDescending { it.rssi }) // Then by signal strength
            .firstOrNull()
    }
    
    private fun getSignalThresholdForDevice(): Int {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> SIGNAL_THRESHOLD_MODERN // Android 12+
            else -> SIGNAL_THRESHOLD_STANDARD // Android 9-11
        }
    }
    
    private fun getDevicePriority(deviceType: String): Int {
        return when (deviceType) {
            "MeshGuard" -> 100
            "Phone" -> 90
            "Smartwatch" -> 80
            "Speaker" -> 70
            "Headphones" -> 60
            "AirPods" -> 60
            "Earbuds" -> 60
            else -> 50
        }
    }
    
    fun canUseAsHop(device: BLEDevice): Boolean {
        // Get appropriate minimum signal threshold based on Android version
        val minSignalThreshold = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -90 else -85
        
        // Adjust timeout based on Android version (newer versions have better background processing)
        val timeoutMs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) 60000 else 45000
        
        // All Bluetooth devices can potentially be used as hops
        return device.rssi > minSignalThreshold && // Version-appropriate minimum signal strength
               System.currentTimeMillis() - device.lastSeen < timeoutMs // Version-appropriate timeout
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun routeMessageThroughHops(_message: String, targetAddress: String): Boolean {
        val bestHop = findBestHopToTarget(targetAddress)
        
        return if (bestHop != null && canUseAsHop(bestHop)) {
            Log.d(TAG, "Routing message through ${bestHop.deviceType}: ${bestHop.name}")
            // In a real implementation, this would use Bluetooth protocols
            // to relay the message through the intermediate device
            true
        } else {
            Log.d(TAG, "No suitable hop found for target: $targetAddress")
            false
        }
    }
}
