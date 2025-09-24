package com.meshguard.android.onboarding

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import android.os.PowerManager

class PermissionManager(private val context: Context) {

    companion object {
        private const val TAG = "PermissionManager"
        private const val PREFS_NAME = "onboarding_prefs"
        private const val KEY_FIRST_TIME_COMPLETE = "first_time_complete"
    }

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getRequiredPermissions(): List<String> {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else {
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION) // Always needed for scanning
        permissions.add(Manifest.permission.NFC)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            permissions.add(Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
        }
        return permissions.toList()
    }

    fun getMissingPermissions(): List<String> {
        val missing = getRequiredPermissions().filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        Log.d(TAG, "Missing permissions: ${missing.joinToString()}")
        return missing
    }

    fun areAllPermissionsGranted(): Boolean {
        val allGranted = getMissingPermissions().isEmpty()
        Log.d(TAG, "Are all permissions granted? $allGranted")
        return allGranted
    }

    fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun getCategorizedPermissions(): List<PermissionCategory> {
        val categories = mutableListOf<PermissionCategory>()

        // Nearby Devices / Bluetooth
        val bluetoothPermissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bluetoothPermissions.add(Manifest.permission.BLUETOOTH_SCAN)
            bluetoothPermissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            bluetoothPermissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            bluetoothPermissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else {
            bluetoothPermissions.add(Manifest.permission.BLUETOOTH)
        }
        categories.add(
            PermissionCategory(
                type = PermissionType.NEARBY_DEVICES,
                nameValue = "Nearby Devices",
                description = "Allows MeshGuard to discover and connect with other devices.",
                systemDescription = "Required for Bluetooth mesh networking.",
                permissions = bluetoothPermissions,
                isGranted = bluetoothPermissions.all { isPermissionGranted(it) }
            )
        )

        // Location
        val locationPermissions = listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        categories.add(
            PermissionCategory(
                type = PermissionType.PRECISE_LOCATION,
                nameValue = "Precise Location",
                description = "Required for Bluetooth scanning on Android.",
                systemDescription = "Even without GPS, Android requires this for Bluetooth discovery.",
                permissions = locationPermissions,
                isGranted = locationPermissions.all { isPermissionGranted(it) }
            )
        )

        // Notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notificationPermissions = listOf(Manifest.permission.POST_NOTIFICATIONS)
            categories.add(
                PermissionCategory(
                    type = PermissionType.NOTIFICATIONS,
                    nameValue = "Notifications",
                    description = "Allows MeshGuard to send you message notifications.",
                    systemDescription = "Recommended for real-time alerts.",
                    permissions = notificationPermissions,
                    isGranted = notificationPermissions.all { isPermissionGranted(it) }
                )
            )
        }

        // Battery Optimization
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val isIgnoringBatteryOptimizations = pm.isIgnoringBatteryOptimizations(context.packageName)
            categories.add(
                PermissionCategory(
                    type = PermissionType.BATTERY_OPTIMIZATION,
                    nameValue = "Battery Optimization",
                    description = "Allows MeshGuard to run in the background without interruption.",
                    systemDescription = "Required for continuous mesh networking and message delivery.",
                    permissions = listOf(Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS),
                    isGranted = isIgnoringBatteryOptimizations
                )
            )
        }

        // NFC
        val nfcPermissions = listOf(Manifest.permission.NFC)
        categories.add(
            PermissionCategory(
                type = PermissionType.NFC,
                nameValue = "NFC",
                description = "Allows MeshGuard to discover and connect with nearby devices using NFC.",
                systemDescription = "Required for NFC-based peer discovery.",
                permissions = nfcPermissions,
                isGranted = nfcPermissions.all { isPermissionGranted(it) }
            )
        )

        return categories
    }

    fun isFirstTimeLaunch(): Boolean {
        return !sharedPrefs.getBoolean(KEY_FIRST_TIME_COMPLETE, false)
    }

    fun markOnboardingComplete() {
        sharedPrefs.edit().putBoolean(KEY_FIRST_TIME_COMPLETE, true).apply()
        Log.d(TAG, "Onboarding marked as complete.")
    }

    fun getPermissionDiagnostics(): String {
        return buildString {
            appendLine("Permission Manager Diagnostics:")
            appendLine("First time launch: ${isFirstTimeLaunch()}")
            appendLine("All permissions granted: ${areAllPermissionsGranted()}")
            appendLine("Required permissions:")
            getRequiredPermissions().forEach { permission ->
                appendLine("- $permission: ${if (isPermissionGranted(permission)) "GRANTED" else "DENIED"}")
            }
            appendLine()
        }
    }

    fun logPermissionStatus() {
        Log.d(TAG, getPermissionDiagnostics())
    }
}