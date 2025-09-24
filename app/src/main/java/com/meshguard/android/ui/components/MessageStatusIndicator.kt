package com.meshguard.android.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.model.ChatMessage

@Composable
fun MessageStatusIndicator(
    status: ChatMessage.MessageStatus,
    modifier: Modifier = Modifier
) {
    when (status) {
        ChatMessage.MessageStatus.SENDING -> {
            Icon(
                MeshGuardIcons.MessagePending,
                contentDescription = "Sending",
                modifier = modifier.size(16.dp),
                tint = Color.Gray
            )
        }
        ChatMessage.MessageStatus.SENT -> {
            // Single check ✓
            Icon(
                MeshGuardIcons.MessageSent,
                contentDescription = "Sent",
                modifier = modifier.size(16.dp),
                tint = Color.Gray
            )
        }
        ChatMessage.MessageStatus.DELIVERED -> {
            // Double check ✓✓
            Row {
                Icon(
                    MeshGuardIcons.MessageSent,
                    contentDescription = "Delivered",
                    modifier = modifier.size(16.dp),
                    tint = Color.Gray
                )
                Icon(
                    MeshGuardIcons.MessageSent,
                    contentDescription = "Delivered",
                    modifier = modifier.size(16.dp),
                    tint = Color.Gray
                )
            }
        }
        ChatMessage.MessageStatus.READ -> {
            // Green double check ✓✓
            Row {
                Icon(
                    MeshGuardIcons.MessageSent,
                    contentDescription = "Read",
                    modifier = modifier.size(16.dp),
                    tint = Color(0xFF00C853) // WhatsApp green
                )
                Icon(
                    MeshGuardIcons.MessageSent,
                    contentDescription = "Read",
                    modifier = modifier.size(16.dp),
                    tint = Color(0xFF00C853)
                )
            }
        }
        ChatMessage.MessageStatus.FAILED -> {
            Icon(
                MeshGuardIcons.MessageFailed,
                contentDescription = "Failed",
                modifier = modifier.size(16.dp),
                tint = Color.Red
            )
        }
        else -> {
            // No indicator for received messages
        }
    }
}
