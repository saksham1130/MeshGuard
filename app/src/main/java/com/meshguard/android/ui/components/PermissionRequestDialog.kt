package com.meshguard.android.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.meshguard.android.onboarding.PermissionCategory

@Composable
fun PermissionRequestDialog(
    permissionCategory: PermissionCategory,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Permission Request: ${permissionCategory.nameValue}") },
        text = { Text(text = permissionCategory.description + "\n\n" + (permissionCategory.systemDescription ?: "")) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Grant")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
