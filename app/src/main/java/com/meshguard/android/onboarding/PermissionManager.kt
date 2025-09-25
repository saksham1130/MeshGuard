package com.meshguard.android.onboarding

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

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
        
        try {
            // Basic permissions needed on all Android versions
            permissions.add(Manifest.permission.CAMERA)
            permissions.add(Manifest.permission.RECORD_AUDIO)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
            permissions.add(Manifest.permission.INTERNET)
            permissions.add(Manifest.permission.ACCESS_NETWORK_STATE)
            permissions.add(Manifest.permission.ACCESS_WIFI_STATE)
            permissions.add(Manifest.permission.CHANGE_WIFI_STATE)
            permissions.add(Manifest.permission.VIBRATE)
            permissions.add(Manifest.permission.WAKE_LOCK)
            permissions.add(Manifest.permission.FOREGROUND_SERVICE)
            permissions.add(Manifest.permission.MODIFY_AUDIO_SETTINGS)
            
            // Bluetooth permissions
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
                permissions.add(Manifest.permission.BLUETOOTH_SCAN)
                permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
                permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            
            // Storage permissions
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
                permissions.add(Manifest.permission.READ_MEDIA_VIDEO)
                permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                permissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+
                permissions.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            }
            
            // Battery optimization
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6+
                permissions.add(Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            }
            
            // Background location
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Android 10+
                permissions.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
            
            // Add other permissions if device has the feature
            if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)) {
                permissions.add(Manifest.permission.NFC)
            }
            
            // Android 11+ foreground service
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                permissions.add("android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting required permissions: ${e.message}")
            // Add basic permissions as fallback
            permissions.add(Manifest.permission.CAMERA)
            permissions.add(Manifest.permission.RECORD_AUDIO)
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        
        return permissions.distinct().toList()
    }

    fun getMissingPermissions(): List<String> {
        val requiredPermissions = getRequiredPermissions()
        val missingPermissions = mutableListOf<String>()
        
        for (permission in requiredPermissions) {
            try {
                if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    missingPermissions.add(permission)
                    Log.d(TAG, "Missing permission: $permission")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error checking permission $permission: ${e.message}")
                // Skip invalid permissions to prevent crashes
            }
        }
        
        Log.d(TAG, "Missing permissions: ${missingPermissions.joinToString()}")
        return missingPermissions
    }

    fun areAllPermissionsGranted(): Boolean {
        val allGranted = getMissingPermissions().isEmpty()
        Log.d(TAG, "Are all permissions granted? $allGranted")
        return allGranted
    }

    fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }
    
    fun requestCameraPermission(onResult: (Boolean) -> Unit) {
        val permissions = arrayOf(Manifest.permission.CAMERA)
        val permissionType = PermissionType.CAMERA
        
        val activity = context as? ComponentActivity
        activity?.let {
            val launcher = it.registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                val allGranted = results.all { result -> result.value }
                onResult(allGranted)
            }
            launcher.launch(permissions)
        } ?: onResult(false)
    }
    
    fun requestMicrophonePermission(onResult: (Boolean) -> Unit) {
        val permissions = arrayOf(Manifest.permission.RECORD_AUDIO)
        val permissionType = PermissionType.MICROPHONE
        
        val activity = context as? ComponentActivity
        activity?.let {
            val launcher = it.registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                val allGranted = results.all { result -> result.value }
                onResult(allGranted)
            }
            launcher.launch(permissions)
        } ?: onResult(false)
    }

    fun getCategorizedPermissions(): List<PermissionCategory> {
        val categories = mutableListOf<PermissionCategory>()

        // Nearby Devices / Bluetooth
        val bluetoothPermissions = mutableListOf<String>()
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> { // Android 12+ (including 14)
                bluetoothPermissions.add(Manifest.permission.BLUETOOTH_SCAN)
                bluetoothPermissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
                bluetoothPermissions.add(Manifest.permission.BLUETOOTH_CONNECT)
                bluetoothPermissions.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
            else -> { // Android 9-11
                bluetoothPermissions.add(Manifest.permission.BLUETOOTH)
                bluetoothPermissions.add(Manifest.permission.BLUETOOTH_ADMIN)
            }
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
        val locationPermissions = mutableListOf<String>()
        locationPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        locationPermissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        // Add background location for Android 10+ (API 29+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            locationPermissions.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        categories.add(
            PermissionCategory(
                type = PermissionType.PRECISE_LOCATION,
                nameValue = "Location",
                description = "Required for Bluetooth scanning on Android.",
                systemDescription = "Even without GPS, Android requires this for Bluetooth discovery.",
                permissions = locationPermissions,
                isGranted = locationPermissions.all { isPermissionGranted(it) }
            )
        )
        
        // Media permissions
        val mediaPermissions = mutableListOf<String>()
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> { // Android 14+
                mediaPermissions.add(Manifest.permission.READ_MEDIA_IMAGES)
                mediaPermissions.add(Manifest.permission.READ_MEDIA_VIDEO)
                mediaPermissions.add(Manifest.permission.READ_MEDIA_AUDIO)
                mediaPermissions.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> { // Android 13
                mediaPermissions.add(Manifest.permission.READ_MEDIA_IMAGES)
                mediaPermissions.add(Manifest.permission.READ_MEDIA_VIDEO)
                mediaPermissions.add(Manifest.permission.READ_MEDIA_AUDIO)
            }
            else -> { // Android 12L and below
                mediaPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) { // Android 10 and below
                    mediaPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }
        
        if (mediaPermissions.isNotEmpty()) {
            categories.add(
                PermissionCategory(
                    type = PermissionType.MEDIA,
                    nameValue = "Media Access",
                    description = "Allows MeshGuard to access media files for sharing in emergency situations.",
                    systemDescription = "Required for sharing photos and media during emergencies.",
                    permissions = mediaPermissions,
                    isGranted = mediaPermissions.all { isPermissionGranted(it) }
                )
            )
        }

        // Camera permissions
        val cameraPermissions = listOf(Manifest.permission.CAMERA)
        categories.add(
            PermissionCategory(
                type = PermissionType.CAMERA,
                nameValue = "Camera",
                description = "Allows MeshGuard to access the camera for emergency situations.",
                systemDescription = "Required for sharing photos and videos during emergencies.",
                permissions = cameraPermissions,
                isGranted = cameraPermissions.all { isPermissionGranted(it) }
            )
        )

        // Microphone permissions
        val microphonePermissions = listOf(Manifest.permission.RECORD_AUDIO)
        categories.add(
            PermissionCategory(
                type = PermissionType.MICROPHONE,
                nameValue = "Microphone",
                description = "Allows MeshGuard to access the microphone for emergency situations.",
                systemDescription = "Required for recording audio messages during emergencies.",
                permissions = microphonePermissions,
                isGranted = microphonePermissions.all { isPermissionGranted(it) }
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

        // NFC (only add if device supports it)
        if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)) {
            val nfcPerms = listOf(Manifest.permission.NFC)
            categories.add(
                PermissionCategory(
                    type = PermissionType.NFC,
                    nameValue = "NFC",
                    description = "Allows MeshGuard to discover and connect with nearby devices using NFC.",
                    systemDescription = "Used for NFC-based peer discovery when available.",
                    permissions = nfcPerms,
                    isGranted = nfcPerms.all { isPermissionGranted(it) }
                )
            )
        }

        // Camera
        val camPermissions = listOf(Manifest.permission.CAMERA)
        categories.add(
            PermissionCategory(
                type = PermissionType.CAMERA,
                nameValue = "Camera",
                description = "Allows MeshGuard to access the camera for emergency situations.",
                systemDescription = "Required for sharing photos and videos during emergencies.",
                permissions = camPermissions,
                isGranted = camPermissions.all { isPermissionGranted(it) }
            )
        )

        // Microphone
        val micPermissions = listOf(Manifest.permission.RECORD_AUDIO)
        categories.add(
            PermissionCategory(
                type = PermissionType.MICROPHONE,
                nameValue = "Microphone",
                description = "Allows MeshGuard to access the microphone for emergency situations.",
                systemDescription = "Required for recording audio messages during emergencies.",
                permissions = micPermissions,
                isGranted = micPermissions.all { isPermissionGranted(it) }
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