package com.meshguard.android.mesh

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.StateFlow

class BluetoothMeshHopper(
    private val context: Context,
    private val bleScanner: BLEBeaconScanner
) {
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    
    companion object {
        private const val TAG = "BluetoothMeshHopper"
    }
    
    fun getAvailableHops(): List<BLEDevice> {
        // Return all discovered Bluetooth devices as potential hops
        return bleScanner.meshGuardDevices.value.values.toList()
    }
    
    fun findBestHopToTarget(targetAddress: String): BLEDevice? {
        val availableHops = getAvailableHops()
        
        // Prioritize by signal strength and device type
        return availableHops
            .filter { it.rssi > -80 } // Only use devices with decent signal
            .sortedWith(compareByDescending<BLEDevice> { it.hasMeshGuard } // MeshGuard devices first
                .thenByDescending { getDevicePriority(it.deviceType) } // Then by device type
                .thenByDescending { it.rssi }) // Then by signal strength
            .firstOrNull()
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
        // All Bluetooth devices can potentially be used as hops
        return device.rssi > -90 && // Minimum signal strength
               System.currentTimeMillis() - device.lastSeen < 60000 // Seen within last minute
    }
    
    fun routeMessageThroughHops(message: String, targetAddress: String): Boolean {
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
