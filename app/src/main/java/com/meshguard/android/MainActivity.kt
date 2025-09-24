package com.meshguard.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import com.meshguard.android.onboarding.OnboardingCoordinator
import com.meshguard.android.onboarding.PermissionManager
import com.meshguard.android.ui.theme.MeshGuardTheme
import com.meshguard.android.ui.viewmodel.SharedViewModel

class MainActivity : ComponentActivity() {

    private lateinit var mainViewModel: MainViewModel
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var onboardingCoordinator: OnboardingCoordinator
    private lateinit var permissionManager: PermissionManager

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            onboardingCoordinator.handlePermissionResults(permissions)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mainViewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        val meshGuardApplication = application as MeshGuardApplication
        val packetSender = meshGuardApplication.packetRelayManager
        val sharedViewModelFactory = SharedViewModelFactory(application, packetSender)
        sharedViewModel = ViewModelProvider(this, sharedViewModelFactory).get(SharedViewModel::class.java)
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
}
