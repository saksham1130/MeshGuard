package com.meshguard.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meshguard.android.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatMessageBubble(
    message: ChatMessage, 
    currentNickname: String,
    onReactionClick: (String, String) -> Unit = { _, _ -> },
    onForwardMessage: (ChatMessage) -> Unit = { },
    onDeleteMessage: (String) -> Unit = { }
) {
    var showReactions by remember { mutableStateOf(false) }
    var showActions by remember { mutableStateOf(false) }
    val isSelf = message.senderId == currentNickname
    val bubbleColor = if (isSelf) 
        MaterialTheme.colorScheme.primary 
    else 
        MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isSelf) 
        MaterialTheme.colorScheme.onPrimary 
    else 
        MaterialTheme.colorScheme.onSurfaceVariant
    val alignment = if (isSelf) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp),
        horizontalAlignment = alignment
    ) {
        Box {
            Card(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .combinedClickable(
                        onClick = { showActions = true },
                        onLongClick = { showReactions = true },
                        onDoubleClick = { 
                            // Quick reaction on double tap
                            onReactionClick(message.id, "❤️")
                        }
                    ),
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isSelf) 20.dp else 4.dp,
                    bottomEnd = if (isSelf) 4.dp else 20.dp
                ),
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Sender name for received messages
                if (!isSelf) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        // Simple colored circle avatar
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    getUserColor(message.senderId),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = message.senderId.take(1).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Text(
                            text = message.senderId,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = getUserColor(message.senderId)
                        )
                    }
                }
                
                // Message content with image support
                if (message.content.startsWith("📷 Image")) {
                    // Show image icon and size info
                    Text(
                        text = message.content,
                        color = textColor,
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    Text(
                        text = message.content,
                        color = textColor,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                
                // Timestamp and status row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    
                    if (isSelf) {
                        Spacer(modifier = Modifier.width(4.dp))
                        when (message.status) {
                            ChatMessage.MessageStatus.SENT -> {
                                Icon(
                                    Icons.Default.Check, 
                                    contentDescription = "Sent",
                                    modifier = Modifier.size(16.dp),
                                    tint = textColor.copy(alpha = 0.7f)
                                )
                            }
                            ChatMessage.MessageStatus.DELIVERED -> {
                                Icon(
                                    Icons.Default.DoneAll, 
                                    contentDescription = "Delivered",
                                    modifier = Modifier.size(16.dp),
                                    tint = textColor.copy(alpha = 0.7f)
                                )
                            }
                            ChatMessage.MessageStatus.READ -> {
                                Icon(
                                    Icons.Default.DoneAll, 
                                    contentDescription = "Read",
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFF00C853)
                                )
                            }
                            ChatMessage.MessageStatus.FAILED -> {
                                Icon(
                                    Icons.Default.Close, 
                                    contentDescription = "Failed",
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFFE53935)
                                )
                            }
                            else -> {}
                        }
                    }
                }
            }
            
            // Message actions menu
            if (showActions) {
                SimpleMessageActions(
                    message = message.content,
                    onDismiss = { showActions = false },
                    onForward = { 
                        onForwardMessage(message)
                        showActions = false
                    },
                    onDelete = { 
                        onDeleteMessage(message.id)
                        showActions = false
                    }
                )
            }
            
            // Reactions bar overlay
            if (showReactions) {
                ReactionsBar(
                    onReactionClick = { emoji ->
                        onReactionClick(message.id, emoji)
                        showReactions = false
                    }
                )
            }
        }
        
        // Show existing reactions
        MessageReactions(
            reactions = message.reactions,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
}

@Composable
private fun getUserColor(userId: String): Color {
    val colors = listOf(
        Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFF9800),
        Color(0xFF9C27B0), Color(0xFFF44336), Color(0xFF00BCD4),
        Color(0xFF795548), Color(0xFF607D8B)
    )
    return colors[Math.abs(userId.hashCode()) % colors.size]
}
