package com.meshguard.android.onboarding

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.meshguard.android.MainViewModel

/**
 * Coordinates the complete onboarding flow including permission explanation,
 * permission requests, and initialization of the mesh service
 */
class OnboardingCoordinator(
    private val context: Context,
    private val permissionManager: PermissionManager,
    private val mainViewModel: MainViewModel,
    private val onOnboardingComplete: () -> Unit,
    private val onOnboardingFailed: (String) -> Unit
) {

    fun getPermissionCategories(): List<PermissionCategory> {
        return permissionManager.getCategorizedPermissions()
    }

    companion object {
        private const val TAG = "OnboardingCoordinator"
    }

    /**
     * Handle permission request results
     */
    fun handlePermissionResults(permissions: Map<String, Boolean>) {
        Log.d(TAG, "Received permission results:")
        permissions.forEach { (permission, granted) ->
            Log.d(TAG, "  $permission: ${if (granted) "GRANTED" else "DENIED"}")
        }

        val allGranted = permissions.values.all { it }
        val criticalPermissions = getCriticalPermissions()
        val criticalGranted = criticalPermissions.all { permissions[it] == true }

        when {
            allGranted -> {
                Log.d(TAG, "All permissions granted successfully")
                mainViewModel.updateOnboardingState(OnboardingState.COMPLETE)
                completeOnboarding()
            }
            criticalGranted -> {
                Log.d(TAG, "Critical permissions granted, can proceed with limited functionality")
                mainViewModel.updateOnboardingState(OnboardingState.COMPLETE) // Proceed with limited functionality
                showPartialPermissionWarning(permissions)
            }
            else -> {
                Log.d(TAG, "Critical permissions denied")
                mainViewModel.updateOnboardingState(OnboardingState.FAILED)
                handlePermissionDenial(permissions)
            }
        }
    }

    /**
     * Start the onboarding process
     */
    fun startOnboarding() {
        Log.d(TAG, "Starting onboarding process")
        permissionManager.logPermissionStatus()

        if (permissionManager.areAllPermissionsGranted()) {
            Log.d(TAG, "All permissions already granted, completing onboarding")
            mainViewModel.updateOnboardingState(OnboardingState.COMPLETE)
            completeOnboarding()
        } else {
            Log.d(TAG, "Missing permissions, need to start explanation flow")
            mainViewModel.updateOnboardingState(OnboardingState.PERMISSION_EXPLANATION)
        }
    }

    /**
     * Called when user accepts the permission explanation
     */
    fun requestPermissions(launcher: ActivityResultLauncher<Array<String>>) {
        Log.d(TAG, "User accepted permission explanation, requesting permissions")
        mainViewModel.updateOnboardingState(OnboardingState.REQUESTING_PERMISSIONS)
        
        val missingPermissions = permissionManager.getMissingPermissions()
        if (missingPermissions.isEmpty()) {
            completeOnboarding()
            return
        }

        Log.d(TAG, "Requesting ${missingPermissions.size} permissions")
        launcher.launch(missingPermissions.toTypedArray())
    }

    /**
     * Get the list of critical permissions that are absolutely required
     */
    private fun getCriticalPermissions(): List<String> {
        // For MeshGuard, Bluetooth and location permissions are critical
        // Notifications are nice-to-have but not critical
        return permissionManager.getRequiredPermissions().filter { !it.contains("POST_NOTIFICATIONS") }
    }

    /**
     * Show warning when some permissions are granted but others are denied
     */
    private fun showPartialPermissionWarning(permissions: Map<String, Boolean>) {
        val deniedPermissions = permissions.filter { !it.value }.keys
        val message = buildString {
            append("Some permissions were denied:\n")
            deniedPermissions.forEach { permission ->
                append("- ${getPermissionDisplayName(permission)}\n")
            }
            append("\nMeshGuard may not work properly without all permissions.")
        }
        
        Log.w(TAG, "Partial permissions granted: $message")
        
        // For now, we'll proceed anyway and let the user experience the limitations
        // In a production app, you might want to show a dialog explaining the limitations
        completeOnboarding()
    }

    /**
     * Handle permission denial scenarios
     */
    private fun handlePermissionDenial(permissions: Map<String, Boolean>) {
        val deniedCritical = permissions.filter { !it.value && getCriticalPermissions().contains(it.key) } 
        
        if (deniedCritical.isNotEmpty()) {
            val message = buildString {
                append("Critical permissions were denied. MeshGuard requires these permissions to function:\n")
                deniedCritical.keys.forEach { permission ->
                    append("- ${getPermissionDisplayName(permission)}\n")
                }
                append("\nPlease grant these permissions in Settings to use MeshGuard.")
            }
            
            Log.e(TAG, "Critical permissions denied: $deniedCritical")
            onOnboardingFailed(message)
        } else {
            // Shouldn't happen given our logic above, but handle gracefully
            completeOnboarding()
        }
    }

    /**
     * Complete the onboarding process and initialize the app
     */
    private fun completeOnboarding() {
        Log.d(TAG, "Completing onboarding process")
        
        // Mark onboarding as complete
        permissionManager.markOnboardingComplete()
        mainViewModel.updateOnboardingState(OnboardingState.COMPLETE)
        
        // Log final permission status
        permissionManager.logPermissionStatus()
        
        // Notify completion with a small delay to ensure everything is ready
        (context as? ComponentActivity)?.lifecycleScope?.launch {
            kotlinx.coroutines.delay(100) // Small delay for UI state to settle
            onOnboardingComplete()
        }
    }

    /**
     * Open app settings for manual permission management
     */
    fun openAppSettings() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Log.d(TAG, "Opened app settings for manual permission management")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open app settings", e)
        }
    }

    /**
     * Convert permission string to user-friendly display name
     */
    private fun getPermissionDisplayName(permission: String): String {
        return when {
            permission.contains("BLUETOOTH") -> "Bluetooth/Nearby Devices"
            permission.contains("LOCATION") -> "Location (for Bluetooth scanning)"
            permission.contains("NOTIFICATION") -> "Notifications"
            else -> permission.substringAfterLast(".")
        }
    }

    /**
     * Get diagnostic information for troubleshooting
     */
    fun getDiagnostics(): String {
        return buildString {
            appendLine("Onboarding Coordinator Diagnostics:")
            appendLine("Activity: ${context::class.simpleName}")
            appendLine("Permission launcher: N/A (handled by Composable)")
            appendLine()
            append(permissionManager.getPermissionDiagnostics())
        }
    }
}
