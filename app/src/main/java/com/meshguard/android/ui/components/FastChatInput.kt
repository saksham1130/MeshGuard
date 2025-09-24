package com.meshguard.android.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel

@Composable
fun FastChatInput(
    sharedViewModel: SharedViewModel,
    isPrivate: Boolean = false,
    recipientPeerID: String? = null,
    modifier: Modifier = Modifier
) {
    var message by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isEncryptionEnabled by sharedViewModel.isEncryptionEnabled.collectAsState()
    
    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val imageBytes = inputStream?.readBytes()
            inputStream?.close()
            
            if (imageBytes != null) {
                sharedViewModel.sendImageMessage(imageBytes, isPrivate, recipientPeerID)
            }
        }
    }
    
    Column {
        // Encryption toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isEncryptionEnabled) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = "Encryption",
                modifier = Modifier.size(16.dp),
                tint = if (isEncryptionEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(4.dp))
            Switch(
                checked = isEncryptionEnabled,
                onCheckedChange = { /* Toggle encryption */ },
                modifier = Modifier.height(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                if (isEncryptionEnabled) "Encrypted" else "Plain",
                style = MaterialTheme.typography.labelSmall,
                color = if (isEncryptionEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // File sync button
            IconButton(
                onClick = { 
                    // Trigger file picker for sync
                    imagePickerLauncher.launch("*/*") // Accept all file types
                }
            ) {
                Icon(
                    Icons.Filled.Sync,
                    contentDescription = "Sync File",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            
            // Image attachment button
            IconButton(
                onClick = { imagePickerLauncher.launch("image/*") }
            ) {
                Icon(
                    Icons.Filled.Image,
                    contentDescription = "Image",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            // Text input
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Voice/Send button
            if (message.isBlank()) {
                // Voice recording button
                IconButton(
                    onClick = {
                        if (!isRecording) {
                            isRecording = true
                            // Simulate voice recording - in real app, use MediaRecorder
                            // For now, send a voice placeholder
                            sharedViewModel.sendMessage("🎤 Voice message", isPrivate, recipientPeerID)
                            isRecording = false
                        }
                    }
                ) {
                    Icon(
                        if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (isRecording) "Stop Recording" else "Voice Message",
                        tint = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                // Send button
                IconButton(
                    onClick = {
                        if (message.isNotBlank()) {
                            sharedViewModel.sendMessage(message, isPrivate, recipientPeerID)
                            message = ""
                        }
                    }
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
}
