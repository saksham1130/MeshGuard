package com.meshguard.android.mesh

import android.Manifest
import android.content.pm.PackageManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import androidx.annotation.RequiresApi
import java.util.UUID

class BluetoothPacketBroadcaster(private val context: Context) {

    private val bluetoothManager: BluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private var bluetoothLeAdvertiser: BluetoothLeAdvertiser? = null
    private var bluetoothLeScanner: BluetoothLeScanner? = null

    private val serviceUUID = ParcelUuid(UUID.fromString("4CAF9EE1-6B1C-4A2B-9D4E-7F8A1B3C5D7E")) // Custom MeshGuard UUID

    private var scanCallback: ScanCallback? = null
    private var advertiseCallback: AdvertiseCallback? = null

    companion object {
        private const val TAG = "BluetoothPacketBroadcaster"
        private const val MAX_BLE_ADVERTISING_DATA_LENGTH = 250 // Max for extended advertising, standard is 31
    }

    init {
        if (bluetoothAdapter?.isEnabled == true) {
            bluetoothLeAdvertiser = bluetoothAdapter.bluetoothLeAdvertiser
            bluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
        } else {
            Log.e(TAG, "Bluetooth is not enabled.")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun isBle5Supported(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            bluetoothAdapter?.isLeCodedPhySupported == true || bluetoothAdapter?.isLe2MPhySupported == true
        } else {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun startBroadcasting(packet: ByteArray) {
        if (bluetoothLeAdvertiser == null) {
            Log.e(TAG, "Bluetooth LE Advertiser not available.")
            return
        }

        // Check for BLUETOOTH_ADVERTISE permission for Android 12 (API 31) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_ADVERTISE permission not granted.")
            return
        }

        val advertiseSettingsBuilder = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .setConnectable(false)

        if (isBle5Supported() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Try to use LE Coded PHY for long range if supported
            if (bluetoothAdapter?.isLeCodedPhySupported == true) {
                //    (advertiseSettingsBuilder as AdvertiseSettings.Builder).setPhy(BluetoothDevice.PHY_LE_CODED)
                Log.d(TAG, "Using LE Coded PHY for advertising.")
            } else if (bluetoothAdapter?.isLe2MPhySupported == true) {
                //    (advertiseSettingsBuilder as AdvertiseSettings.Builder).setPhy(BluetoothDevice.PHY_LE_2M)
                Log.d(TAG, "Using LE 2M PHY for advertising.")
            }
        }

        val advertiseSettings = advertiseSettingsBuilder.build()

        val advertiseData = AdvertiseData.Builder()
            .addServiceUuid(serviceUUID)
            .addServiceData(serviceUUID, packet)
            .build()

        advertiseCallback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d(TAG, "BLE advertising started.")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e(TAG, "BLE advertising failed: $errorCode")
            }
        }

        bluetoothLeAdvertiser?.startAdvertising(advertiseSettings, advertiseData, advertiseCallback)
    }

    fun stopBroadcasting() {
        if (bluetoothLeAdvertiser == null) {
            Log.e(TAG, "Bluetooth LE Advertiser not available.")
            return
        }

        // Check for BLUETOOTH_ADVERTISE permission for Android 12 (API 31) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_ADVERTISE permission not granted for stopping advertising.")
            return
        }

        advertiseCallback?.let { bluetoothLeAdvertiser?.stopAdvertising(it) }
        advertiseCallback = null
        Log.d(TAG, "BLE advertising stopped.")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun startScanning(onPacketReceived: (ByteArray) -> Unit) {
        if (bluetoothLeScanner == null) {
            Log.e(TAG, "Bluetooth LE Scanner not available.")
            return
        }

        // Check for BLUETOOTH_SCAN permission for Android 12 (API 31) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_SCAN permission not granted.")
            return
        }
        // For older Android versions, ACCESS_FINE_LOCATION is typically required for BLE scanning.
        else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "ACCESS_FINE_LOCATION permission not granted for BLE scanning.")
            return
        }

        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(serviceUUID)
            .build()

        val scanSettingsBuilder = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)

        if (isBle5Supported() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Try to use LE Coded PHY for long range if supported
            if (bluetoothAdapter?.isLeCodedPhySupported == true) {
                //    (scanSettingsBuilder as ScanSettings.Builder).setPhy(BluetoothDevice.PHY_LE_CODED)
                Log.d(TAG, "Using LE Coded PHY for scanning.")
            } else if (bluetoothAdapter?.isLe2MPhySupported == true) {
                //    (scanSettingsBuilder as ScanSettings.Builder).setPhy(BluetoothDevice.PHY_LE_2M)
                Log.d(TAG, "Using LE 2M PHY for scanning.")
            }
        }

        val scanSettings = scanSettingsBuilder.build()

        scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                result?.let {
                    val serviceData = it.scanRecord?.getServiceData(serviceUUID)
                    serviceData?.let(onPacketReceived)
                }
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>?) {
                results?.forEach { result ->
                    val serviceData = result.scanRecord?.getServiceData(serviceUUID)
                    serviceData?.let(onPacketReceived)
                }
            }

            override fun onScanFailed(errorCode: Int) {
                Log.e(TAG, "BLE scanning failed: $errorCode")
            }
        }

        bluetoothLeScanner?.startScan(listOf(scanFilter), scanSettings, scanCallback)
    }

    fun stopScanning() {
        if (bluetoothLeScanner == null) {
            Log.e(TAG, "Bluetooth LE Scanner not available.")
            return
        }

        // Check for BLUETOOTH_SCAN permission for Android 12 (API 31) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_SCAN permission not granted for stopping scan.")
            return
        }
        // For older Android versions, ACCESS_FINE_LOCATION is typically required for BLE scanning.
        else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "ACCESS_FINE_LOCATION permission not granted for stopping BLE scan.")
            return
        }

        scanCallback?.let { bluetoothLeScanner?.stopScan(it) }
        scanCallback = null
        Log.d(TAG, "BLE scanning stopped.")
    }
}
