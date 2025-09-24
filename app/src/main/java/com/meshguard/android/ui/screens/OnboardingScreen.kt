package com.meshguard.android.ui.screens

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meshguard.android.MainViewModel
import com.meshguard.android.onboarding.OnboardingCoordinator
import com.meshguard.android.onboarding.OnboardingState
import com.meshguard.android.onboarding.PermissionCategory
import com.meshguard.android.onboarding.PermissionType
import com.meshguard.android.ui.components.AnimatedButton

@Composable
fun OnboardingScreen(
    onboardingCoordinator: OnboardingCoordinator,
    mainViewModel: MainViewModel,
    onPermissionsGranted: () -> Unit,
    permissionCategories: List<PermissionCategory>,
    permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    val onboardingState = mainViewModel.onboardingState.collectAsState().value
    val errorMessage = mainViewModel.errorMessage.collectAsState().value

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Current State: $onboardingState", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 16.dp))
            when (onboardingState) {
                OnboardingState.INITIALIZING -> {
                    Text("Initializing...", style = MaterialTheme.typography.headlineSmall)
                }
                OnboardingState.PERMISSION_EXPLANATION -> {
                    PermissionExplanationContent(onboardingCoordinator, mainViewModel, permissionCategories, permissionLauncher)
                }
                OnboardingState.REQUESTING_PERMISSIONS -> {
                    Text("Requesting permissions...", style = MaterialTheme.typography.headlineSmall)
                }
                OnboardingState.CHECKING_STATUS -> {
                    Text("Checking status...", style = MaterialTheme.typography.headlineSmall)
                }
                
                OnboardingState.COMPLETE -> {
                    // This state should ideally trigger navigation away from this screen
                    // but as a fallback, if we somehow land here, we can navigate
                    onPermissionsGranted()
                }
                OnboardingState.FAILED -> {
                    Text("Onboarding Failed!", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.error)
                    errorMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { onboardingCoordinator.startOnboarding() }) {
                        Text("Retry Onboarding")
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionExplanationContent(
    onboardingCoordinator: OnboardingCoordinator,
    mainViewModel: MainViewModel,
    permissionCategories: List<PermissionCategory>,
    permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    Text(
        text = "Permissions Required",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(bottom = 16.dp)
    )
    Text(
        text = "MeshGuard needs the following permissions to function correctly:",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    permissionCategories.forEach { category ->
        PermissionCategoryItem(category = category)
    }

    Spacer(modifier = Modifier.height(24.dp))

    

AnimatedButton(
        onClick = {
            Log.d("OnboardingScreen", "'Grant Permissions' button clicked")
            onboardingCoordinator.requestPermissions(permissionLauncher)
        },
        modifier = Modifier.fillMaxWidth(0.8f),
        text = "Grant Permissions"
    )
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedButton(
        onClick = { onboardingCoordinator.openAppSettings() },
        modifier = Modifier.fillMaxWidth(0.8f),
        text = "Open App Settings"
    )
}

@Composable
fun PermissionCategoryItem(category: PermissionCategory) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = category.nameValue,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = category.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Text(
            text = "Status: ${if (category.isGranted) "Granted" else "Denied"}",
            style = MaterialTheme.typography.labelSmall,
            color = if (category.isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
    }
}