package com.meshguard.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PasswordInputDialog(peerName: String, onVerifyPassword: (String) -> Unit, onDismiss: () -> Unit) {
    var passwordInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter Password for $peerName") },
        text = {
            Column {
                Text("Please enter the password to access your private chat with $peerName.")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it; showError = false },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = showError,
                    // Material 1 doesn't have supportingText directly, can be implemented with a separate Text composable
                    // supportingText = if (showError) { { Text("Incorrect password") } } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text("Incorrect password", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (passwordInput.isNotBlank()) {
                        onVerifyPassword(passwordInput)
                    } else {
                        showError = true
                    }
                },
                enabled = passwordInput.isNotBlank()
            ) {
                Text("Access Chat")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}