package com.meshguard.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.meshguard.android.onboarding.OnboardingCoordinator
import com.meshguard.android.onboarding.PermissionManager
import com.meshguard.android.ui.theme.MeshGuardTheme
import com.meshguard.android.ui.viewmodel.SharedViewModel

class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var mainViewModel: MainViewModel
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var onboardingCoordinator: OnboardingCoordinator
    private lateinit var permissionManager: PermissionManager

    private val requestPermissionLauncher: ActivityResultLauncher<Array<String>> = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        permissions.entries.forEach { entry ->
            Log.d(TAG, "Permission: ${entry.key}, Granted: ${entry.value}")
        }
        // OnboardingCoordinator will handle the logic after permissions are requested
        onboardingCoordinator.handlePermissionResults(permissions)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set hardware acceleration explicitly
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )

        mainViewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        val meshGuardApplication = application as MeshGuardApplication
        
        // Use the shared view model from the application to avoid initialization issues
        sharedViewModel = meshGuardApplication.sharedViewModel
        permissionManager = PermissionManager(this)
        onboardingCoordinator = OnboardingCoordinator(
            this,
            permissionManager,
            mainViewModel,
            onOnboardingComplete = {
                // Onboarding is complete, the app will navigate to the main screen
            },
            onOnboardingFailed = {
                // Handle onboarding failure
            }
        )

        setContent {
            MeshGuardTheme {
                MeshGuardApp(
                    mainViewModel = mainViewModel,
                    sharedViewModel = sharedViewModel,
                    permissionLauncher = requestPermissionLauncher,
                    onboardingCoordinator = onboardingCoordinator,
                    permissionCategories = onboardingCoordinator.getPermissionCategories()
                )
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Ensure window flags are set correctly
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )
    }
}
