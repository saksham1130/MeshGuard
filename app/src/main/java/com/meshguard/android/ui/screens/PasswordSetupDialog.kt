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
fun PasswordSetupDialog(peerName: String, onSetPassword: (String) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Password for $peerName") },
        text = {
            Column {
                Text("Enter a password (letters only) to secure your private chat with $peerName.")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        if (it.all { char -> char.isLetter() }) {
                            password = it
                            showError = false
                        } else {
                            showError = true
                        }
                    },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = showError,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text("Password must contain only letters", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = showError || (password.isNotBlank() && password != confirmPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (password.isNotBlank() && password != confirmPassword) {
                    Text("Passwords do not match", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 16.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (password.isNotBlank() && password == confirmPassword && password.all { char -> char.isLetter() }) {
                        onSetPassword(password)
                    } else {
                        showError = true
                    }
                },
                enabled = password.isNotBlank() && password == confirmPassword && password.all { char -> char.isLetter() }
            ) {
                Text("Set Password")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}