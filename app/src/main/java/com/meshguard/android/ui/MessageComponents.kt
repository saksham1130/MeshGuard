package com.meshguard.android.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.DeliveryStatus
import com.meshguard.android.mesh.BluetoothMeshService
import java.text.SimpleDateFormat
import java.util.*

/**
 * Message display components for ChatScreen
 * Extracted from ChatScreen.kt for better organization
 */

@Composable
fun MessagesList(
    messages: List<ChatMessage>,
    currentUserNickname: String,
    meshService: BluetoothMeshService,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    
    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    
    SelectionContainer(modifier = modifier) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(messages) { message ->
                AnimatedVisibility(
                    visible = true, // Always visible once added to the list
                    enter = slideInVertically(
                        initialOffsetY = { it / 2 }, // Start from half height below
                        animationSpec = tween(durationMillis = 300, easing = EaseOutCubic)
                    ) + fadeIn(animationSpec = tween(durationMillis = 300)),
                    exit = shrinkVertically(
                        animationSpec = tween(durationMillis = 200, easing = EaseInCubic)
                    ) + fadeOut(animationSpec = tween(durationMillis = 200))
                ) {
                    MessageItem(
                        message = message,
                        currentUserNickname = currentUserNickname,
                        meshService = meshService
                    )
                }
            }
        }
    }
}

@Composable
fun MessageItem(
    message: ChatMessage,
    currentUserNickname: String,
    meshService: BluetoothMeshService
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    
    val isSentByCurrentUser = message.senderId == currentUserNickname

    val bubbleColor = if (isSentByCurrentUser) {
        Color(0xFF81D4FA) // Light blue for sent messages
    } else {
        Color(0xFFFFFFFF) // White for received messages
    }

    val contentColor = if (isSentByCurrentUser) {
        MaterialTheme.colorScheme.onSurface // Black text on light green
    } else {
        MaterialTheme.colorScheme.onSurface // Black text on white
    }

    val horizontalArrangement = if (isSentByCurrentUser) {
        Arrangement.End
    } else {
        Arrangement.Start
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(8.dp), // Rounded corners for the bubble
            modifier = Modifier
                .widthIn(max = 280.dp) // Max width for the bubble
                .padding(vertical = 2.dp) // Small vertical padding between bubbles
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) { // Internal padding
                Text(
                    text = formatMessageAsAnnotatedString(
                        message = message,
                        currentUserNickname = currentUserNickname,
                        meshService = meshService,
                        colorScheme = MaterialTheme.colorScheme,
                        timeFormatter = timeFormatter
                    ),
                    color = contentColor,
                    fontFamily = FontFamily.Monospace,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                    fontSize = 14.sp // Adjust font size for better fit
                )

                // Delivery status for private messages (aligned to bottom-right of bubble)
                if (message.isPrivate && isSentByCurrentUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        DeliveryStatusIcon(status = message.status)
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryStatusIcon(status: ChatMessage.MessageStatus) {
    when (status) {
        ChatMessage.MessageStatus.SENDING -> {
            Text(
                text = "○",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        }
        ChatMessage.MessageStatus.SENT -> {
            Text(
                text = "✓",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
        }
        ChatMessage.MessageStatus.DELIVERED -> {
            Text(
                text = "✓✓",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        }
        ChatMessage.MessageStatus.READ -> {
            Text(
                text = "●",
                fontSize = 10.sp,
                color = Color(0xFF00C853), // Green dot for read
                fontWeight = FontWeight.Bold
            )
        }
        ChatMessage.MessageStatus.FAILED -> {
            Text(
                text = "⚠",
                fontSize = 10.sp,
                color = Color.Red.copy(alpha = 0.8f)
            )
        }
        ChatMessage.MessageStatus.RECEIVED -> {
            // No specific icon for RECEIVED, as it's an internal state
        }
        ChatMessage.MessageStatus.TYPING -> {
            // No specific icon for TYPING
        }
    }
}