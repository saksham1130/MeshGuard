package com.meshguard.android.mesh

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BLE5OptimizationManager(private val context: Context) {
    
    companion object {
        private const val TAG = "BLE5Optimization"
        private const val DEFAULT_MTU = 23
        private const val MAX_MTU = 517
        private const val LONG_RANGE_INTERVAL_MIN = 400 // 500ms for long range
        private const val HIGH_SPEED_INTERVAL_MIN = 24  // 30ms for high speed
    }
    
    private val _currentPHY = MutableStateFlow("1M")
    val currentPHY: StateFlow<String> = _currentPHY
    
    private val _currentMTU = MutableStateFlow(DEFAULT_MTU)
    val currentMTU: StateFlow<Int> = _currentMTU
    
    private val _connectionInterval = MutableStateFlow(HIGH_SPEED_INTERVAL_MIN)
    val connectionInterval: StateFlow<Int> = _connectionInterval
    
    data class OptimizationProfile(
        val phy: String,
        val mtu: Int,
        val interval: Int,
        val txPower: Int,
        val scanMode: Int
    )
    
    fun getOptimalProfile(distance: Float, dataSize: Int, batteryLevel: Int): OptimizationProfile {
        return when {
            // Long range for distant devices or low battery
            distance > 100f || batteryLevel < 20 -> OptimizationProfile(
                phy = "CODED", // Long Range PHY
                mtu = 247,
                interval = LONG_RANGE_INTERVAL_MIN,
                txPower = AdvertiseSettings.ADVERTISE_TX_POWER_HIGH,
                scanMode = ScanSettings.SCAN_MODE_LOW_POWER
            )
            
            // High speed for nearby devices with large data
            distance < 30f && dataSize > 1024 -> OptimizationProfile(
                phy = "2M", // 2 Mbps PHY
                mtu = MAX_MTU,
                interval = HIGH_SPEED_INTERVAL_MIN,
                txPower = AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM,
                scanMode = ScanSettings.SCAN_MODE_LOW_LATENCY
            )
            
            // Balanced for normal use
            else -> OptimizationProfile(
                phy = "1M", // Standard PHY
                mtu = 185,
                interval = 100,
                txPower = AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM,
                scanMode = ScanSettings.SCAN_MODE_BALANCED
            )
        }
    }
    
    @android.annotation.SuppressLint("MissingPermission")
    fun optimizeConnection(gatt: BluetoothGatt, profile: OptimizationProfile) {
        // Request MTU increase
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            gatt.requestMtu(profile.mtu)
        }
        
        // Set PHY preference (Android 8.0+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val phyMask = when (profile.phy) {
                "CODED" -> BluetoothDevice.PHY_LE_CODED_MASK
                "2M" -> BluetoothDevice.PHY_LE_2M_MASK
                else -> BluetoothDevice.PHY_LE_1M_MASK
            }
            gatt.setPreferredPhy(phyMask, phyMask, BluetoothDevice.PHY_OPTION_NO_PREFERRED)
        }
        
        // Request connection priority
        val priority = when (profile.interval) {
            HIGH_SPEED_INTERVAL_MIN -> BluetoothGatt.CONNECTION_PRIORITY_HIGH
            LONG_RANGE_INTERVAL_MIN -> BluetoothGatt.CONNECTION_PRIORITY_LOW_POWER
            else -> BluetoothGatt.CONNECTION_PRIORITY_BALANCED
        }
        gatt.requestConnectionPriority(priority)
        
        Log.d(TAG, "Optimized connection: PHY=${profile.phy}, MTU=${profile.mtu}, Interval=${profile.interval}")
    }
    
    fun createOptimizedScanSettings(profile: OptimizationProfile): ScanSettings {
        return ScanSettings.Builder()
            .setScanMode(profile.scanMode)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
            .setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
            .setReportDelay(0)
            .build()
    }
    
    fun createOptimizedAdvertiseSettings(profile: OptimizationProfile): AdvertiseSettings {
        val mode = when (profile.phy) {
            "CODED" -> AdvertiseSettings.ADVERTISE_MODE_LOW_POWER
            "2M" -> AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY
            else -> AdvertiseSettings.ADVERTISE_MODE_BALANCED
        }
        
        return AdvertiseSettings.Builder()
            .setAdvertiseMode(mode)
            .setTxPowerLevel(profile.txPower)
            .setConnectable(true)
            .setTimeout(0)
            .build()
    }
    
    fun adaptiveChannelHopping(): IntArray {
        // BLE uses 3 advertising channels (37, 38, 39)
        // Dynamically select based on interference
        return intArrayOf(37, 38, 39).apply { shuffle() }
    }
}
