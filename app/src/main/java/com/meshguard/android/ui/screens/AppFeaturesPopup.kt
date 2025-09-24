package com.meshguard.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun AppFeaturesPopup(sharedViewModel: SharedViewModel, onDismiss: () -> Unit) {
    val nickname = sharedViewModel.nickname.collectAsState().value

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("MeshGuard Features", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                Text("Your Nickname: $nickname", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Range of Working: Up to 100 meters (Bluetooth Low Energy)", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Public Chat: This is a public chat area. Messages you send here will be broadcast to all nearby MeshGuard users.", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Private Chat: Click the menu icon in the top left to open the 'Private Chat' sidebar and connect with individual users.", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Clear Chat: Triple-click anywhere on the chat screen to clear all messages.", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Change Name: Use the settings icon in the top right to change your nickname.", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        confirmButton = {
            Button(onClick = { onDismiss() }) {
                Text("Got It!")
            }
        }
    )
}
