package com.meshguard.android.util

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

object BleUtil {

    fun isBleSupported(context: Context): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
    }

    fun isBle5Supported(context: Context): Boolean {
        if (!isBleSupported(context)) {
            return false
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) { // Android 8.0 (Oreo) is API 26, BLE 5.0 features started appearing around then
            return false
        }

        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter = bluetoothManager.adapter ?: return false

        // Check for specific BLE 5.0 features
        // LE 2M PHY and LE Coded PHY
        val supportsLe2MPhy = bluetoothAdapter.isLe2MPhySupported
        val supportsLeCodedPhy = bluetoothAdapter.isLeCodedPhySupported
        val supportsLeExtendedAdvertising = bluetoothAdapter.isLeExtendedAdvertisingSupported
        val supportsLePeriodicAdvertising = bluetoothAdapter.isLePeriodicAdvertisingSupported

        return supportsLe2MPhy && supportsLeCodedPhy && supportsLeExtendedAdvertising
    }

    // This function can be expanded to return a more detailed BLE version if needed
    // For now, it primarily distinguishes between BLE 4.x and BLE 5.0+ based on key features
    fun getBleVersion(context: Context): String {
        if (!isBleSupported(context)) {
            return "BLE Not Supported"
        }

        if (isBle5Supported(context)) {
            return "BLE 5.0+"
        } else {
            // Further checks could be added here to differentiate between BLE 4.0, 4.1, 4.2
            // For simplicity, we'll just say 4.x if 5.0 is not supported.
            // To be more precise, one would need to check specific API levels and features
            // that were introduced in 4.1 and 4.2.
            return "BLE 4.x"
        }
    }
}
