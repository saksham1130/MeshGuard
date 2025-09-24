package com.meshguard.android.onboarding

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BluetoothStatusManager(
    private val context: Context,
    private val activity: ComponentActivity
) {

    companion object {
        private const val TAG = "BluetoothStatusManager"
    }

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothEnableLauncher: ActivityResultLauncher<Intent>? = null
    private var permissionLauncher: ActivityResultLauncher<Array<String>>? = null


    private val _bluetoothStatus = MutableStateFlow(BluetoothStatus.UNKNOWN)
    val bluetoothStatus: StateFlow<BluetoothStatus> = _bluetoothStatus.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    init {
        setupBluetoothAdapter()
        setupBluetoothEnableLauncher()
        setupPermissionLauncher()
    }

    private fun setupBluetoothAdapter() {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        bluetoothAdapter = bluetoothManager?.adapter
    }

    private fun setupBluetoothEnableLauncher() {
        bluetoothEnableLauncher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "Bluetooth enabled by user.")
                onBluetoothEnabled()
            } else {
                Log.w(TAG, "Bluetooth not enabled by user.")
                onBluetoothDisabled()
            }
        }
    }

    private fun setupPermissionLauncher() {
        permissionLauncher = activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions.values.all { it }) {
                Log.d(TAG, "All Bluetooth permissions granted.")
                checkBluetoothStatus()
            } else {
                Log.w(TAG, "Not all Bluetooth permissions were granted.")
                _bluetoothStatus.value = BluetoothStatus.PERMISSION_REQUIRED
            }
        }
    }

    fun checkBluetoothStatus() {
        _isChecking.value = true
        _bluetoothStatus.value = BluetoothStatus.CHECKING

        if (!hasBluetoothPermissions()) {
            _bluetoothStatus.value = BluetoothStatus.PERMISSION_REQUIRED
            _isChecking.value = false
            return
        }

        val adapterState = bluetoothAdapter?.state
        Log.d(TAG, "Checking Bluetooth status. Adapter state: ${getAdapterStateName(adapterState ?: -1)}")
        when {
            bluetoothAdapter == null -> {
                _bluetoothStatus.value = BluetoothStatus.NOT_SUPPORTED
                Log.d(TAG, "Bluetooth not supported on this device.")
            }
            bluetoothAdapter?.isEnabled == true -> {
                _bluetoothStatus.value = BluetoothStatus.ENABLED
                Log.d(TAG, "Bluetooth is enabled.")
            }
            else -> {
                _bluetoothStatus.value = BluetoothStatus.DISABLED
                Log.d(TAG, "Bluetooth is disabled.")
            }
        }
        _isChecking.value = false
    }

    fun requestEnableBluetooth() {
        if (bluetoothAdapter?.isEnabled == false) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            bluetoothEnableLauncher?.launch(enableBtIntent)
            Log.d(TAG, "Requested user to enable Bluetooth.")
        } else {
            Log.d(TAG, "Bluetooth is already enabled, no request needed.")
            onBluetoothEnabled()
        }
    }

    fun requestBluetoothPermissions() {
        permissionLauncher?.launch(getRequiredBluetoothPermissions())
    }

    private fun hasBluetoothPermissions(): Boolean {
        return getRequiredBluetoothPermissions().all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun getRequiredBluetoothPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }


    fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }

    fun isBluetoothSupported(): Boolean {
        return bluetoothAdapter != null
    }

    private fun onBluetoothEnabled() {
        _bluetoothStatus.value = BluetoothStatus.ENABLED
        Log.d(TAG, "onBluetoothEnabled: _bluetoothStatus set to ENABLED")
    }

    private fun onBluetoothDisabled() {
        _bluetoothStatus.value = BluetoothStatus.DISABLED
        Log.d(TAG, "onBluetoothDisabled: _bluetoothStatus set to DISABLED")
    }

    fun getDiagnostics(): String {
        return buildString {
            appendLine("Bluetooth Status Manager Diagnostics:")
            appendLine("Bluetooth Adapter: ${bluetoothAdapter != null}")
            appendLine("Bluetooth Enabled: ${isBluetoothEnabled()}")
            appendLine("Bluetooth Supported: ${isBluetoothSupported()}")
            appendLine("Current Status: ${bluetoothStatus.value}")
            appendLine()
        }
    }

    fun logBluetoothStatus() {
        Log.d(TAG, getDiagnostics())
    }

    fun getStatusMessage(status: BluetoothStatus): String {
        return when (status) {
            BluetoothStatus.UNKNOWN -> "Unknown Bluetooth status."
            BluetoothStatus.CHECKING -> "Checking Bluetooth status..."
            BluetoothStatus.ENABLED -> "Bluetooth is enabled."
            BluetoothStatus.DISABLED -> "Bluetooth is disabled. Please enable it."
            BluetoothStatus.NOT_SUPPORTED -> "Bluetooth is not supported on this device."
            BluetoothStatus.PERMISSION_REQUIRED -> "Bluetooth permissions are required to scan for nearby devices."
        }
    }

    fun getAdapterStateName(state: Int): String {
        return when (state) {
            BluetoothAdapter.STATE_OFF -> "OFF"
            BluetoothAdapter.STATE_TURNING_ON -> "TURNING_ON"
            BluetoothAdapter.STATE_ON -> "ON"
            BluetoothAdapter.STATE_TURNING_OFF -> "TURNING_OFF"
            else -> "UNKNOWN"
        }
    }
}
