package com.meshguard.android.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp


@Composable
fun PermissionExplanationScreen(
    onPermissionsAccepted: () -> Unit,
    onOpenSettings: () -> Unit,
    permissionManager: PermissionManager
) {
    val permissionCategories = permissionManager.getCategorizedPermissions()

    Scaffold(
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onOpenSettings) {
                        Text("Open Settings")
                    }
                    Button(onClick = onPermissionsAccepted) {
                        Text("Continue")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Permissions Required",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "MeshGuard needs a few permissions to function correctly. Please grant them to proceed.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(permissionCategories) {
                    PermissionCategoryCard(category = it)
                }
            }
        }
    }
}

@Composable
fun PermissionCategoryCard(category: PermissionCategory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = getPermissionIcon(category.type),
                contentDescription = category.nameValue,
                tint = getPermissionIconColor(category.isGranted),
                modifier = Modifier.size(40.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.nameValue,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                category.systemDescription?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            if (category.isGranted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Granted",
                    tint = Color.Green
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Denied",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun getPermissionIcon(type: PermissionType): ImageVector {
    return when (type) {
        PermissionType.NEARBY_DEVICES -> Icons.Default.Bluetooth
        PermissionType.PRECISE_LOCATION -> Icons.Default.LocationOn
        PermissionType.NOTIFICATIONS -> Icons.Default.Notifications
        PermissionType.BATTERY_OPTIMIZATION -> Icons.Default.Settings
        PermissionType.NFC -> Icons.Default.Settings
        PermissionType.MEDIA -> Icons.Filled.Settings
        PermissionType.CAMERA -> Icons.Default.PhotoCamera
        PermissionType.MICROPHONE -> Icons.Default.Mic
        PermissionType.OTHER -> Icons.Default.Settings
    }
}

@Composable
fun getPermissionIconColor(isGranted: Boolean): Color {
    return if (isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
}