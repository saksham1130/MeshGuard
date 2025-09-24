package com.meshguard.android.mesh

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.Manifest
import android.annotation.SuppressLint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.*

data class BLEDevice(
    val address: String,
    val name: String?,
    val rssi: Int,
    val hasMeshGuard: Boolean,
    val lastSeen: Long = System.currentTimeMillis(),
    val deviceType: String = determineDeviceType(name)
)

private fun determineDeviceType(name: String?): String {
    return when {
        name == null -> "Unknown"
        name.contains("AirPods", ignoreCase = true) -> "AirPods"
        name.contains("Headphones", ignoreCase = true) -> "Headphones"
        name.contains("Earbuds", ignoreCase = true) -> "Earbuds"
        name.contains("Speaker", ignoreCase = true) -> "Speaker"
        name.contains("Watch", ignoreCase = true) -> "Smartwatch"
        name.contains("Phone", ignoreCase = true) -> "Phone"
        name.contains("MeshGuard", ignoreCase = true) -> "MeshGuard"
        else -> "Bluetooth Device"
    }
}

class BLEBeaconScanner(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private val bleScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner

    private fun hasBluetoothConnectPermission(): Boolean {
        return context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    }
    
    private val _discoveredDevices = MutableStateFlow<Map<String, BLEDevice>>(emptyMap())
    val discoveredDevices: StateFlow<Map<String, BLEDevice>> = _discoveredDevices
    
    private val _meshGuardDevices = MutableStateFlow<Map<String, BLEDevice>>(emptyMap())
    val meshGuardDevices: StateFlow<Map<String, BLEDevice>> = _meshGuardDevices
    
    private var scanJob: Job? = null
    private var isScanning = false
    
    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val rssi = result.rssi
            val scanRecord = result.scanRecord
            
            // Check if device has MeshGuard by looking for our service UUID
            val hasMeshGuard = scanRecord?.serviceUuids?.any { 
                it.toString().contains("meshguard", ignoreCase = true) 
            } ?: false
            
            val bleDevice = BLEDevice(
                address = device.address,
                name = device.name ?: "Unknown Device",
                rssi = rssi,
                hasMeshGuard = hasMeshGuard
            )
            
            // Update discovered devices
            val currentDevices = _discoveredDevices.value.toMutableMap()
            currentDevices[device.address] = bleDevice
            _discoveredDevices.value = currentDevices
            
            // Use ALL Bluetooth devices as potential mesh hops
            // This includes earphones, headphones, speakers, etc.
            val meshDevices = _meshGuardDevices.value.toMutableMap()
            meshDevices[device.address] = bleDevice
            _meshGuardDevices.value = meshDevices
        }
        
        override fun onScanFailed(errorCode: Int) {
            // Handle scan failure
        }
    }
    
    @SuppressLint("MissingPermission")
    fun startScanning(durationMs: Long = 30000) { // 30 seconds default
        if (!hasBluetoothConnectPermission()) {
            // Permission not granted, do not start scanning
            return
        }
        if (bluetoothAdapter?.isEnabled == true && !isScanning) {
            isScanning = true
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
                .build()
                
            bleScanner?.startScan(null, settings, scanCallback)
            
            // Auto-stop after duration
            scanJob = CoroutineScope(Dispatchers.Main).launch {
                delay(durationMs)
                stopScanning()
            }
        }
    }
    
    @SuppressLint("MissingPermission")
    fun stopScanning() {
        if (isScanning) {
            isScanning = false
            scanJob?.cancel()
            bleScanner?.stopScan(scanCallback)
        }
    }
    
    fun getRoutingPath(targetDevice: String): List<String> {
        val meshDevices = _meshGuardDevices.value
        val allDevices = _discoveredDevices.value
        
        // If target has MeshGuard, direct route
        if (meshDevices.containsKey(targetDevice)) {
            return listOf(targetDevice)
        }
        
        // Find MeshGuard devices that could relay to target
        val potentialRelays = meshDevices.values.filter { meshDevice ->
            val targetBLE = allDevices[targetDevice]
            if (targetBLE != null) {
                // Check if relay is close enough to both us and target
                meshDevice.rssi > -80 && targetBLE.rssi > -80
            } else false
        }
        
        return if (potentialRelays.isNotEmpty()) {
            // Use closest MeshGuard device as relay
            val bestRelay = potentialRelays.maxByOrNull { it.rssi }
            listOf(bestRelay!!.address, targetDevice)
        } else {
            emptyList() // No route available
        }
    }
    
    fun canReachDevice(targetAddress: String): Boolean {
        val meshDevices = _meshGuardDevices.value
        val allDevices = _discoveredDevices.value
        
        // Direct MeshGuard connection
        if (meshDevices.containsKey(targetAddress)) {
            return true
        }
        
        // Check if any MeshGuard device can reach target
        val targetDevice = allDevices[targetAddress] ?: return false
        
        return meshDevices.values.any { meshDevice ->
            // Both devices have strong enough signal
            meshDevice.rssi > -80 && targetDevice.rssi > -80
        }
    }
}
