package com.meshguard.android.ui.screens

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.meshguard.android.ui.components.PermissionRequestDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

    var selectedCategory by remember { mutableStateOf<PermissionCategory?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(300.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = permissionCategories,
            key = { it.type }
        ) { category ->
            PermissionCategoryItem(
                category = category,
                onClick = { selectedCategory = category }
            )
        }
    }

    selectedCategory?.let { category ->
        PermissionRequestDialog(
            permissionCategory = category,
            onDismiss = { selectedCategory = null },
            onConfirm = {
                selectedCategory = null
                onboardingCoordinator.requestPermissions(permissionLauncher)
            }
        )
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
fun PermissionCategoryItem(
    category: PermissionCategory,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.nameValue,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (category.isGranted) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (category.isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (category.isGranted) "Granted" else "Required",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (category.isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}