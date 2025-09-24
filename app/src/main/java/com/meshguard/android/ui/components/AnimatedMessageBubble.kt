package com.meshguard.android.ui.components

import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meshguard.android.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnimatedMessageBubble(
    message: ChatMessage,
    isFromMe: Boolean,
    onReactionClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(message.id) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(animationSpec = tween(300))
    ) {
        MessageBubbleContent(
            message = message,
            isFromMe = isFromMe,
            onReactionClick = onReactionClick,
            modifier = modifier
        )
    }
}

@Composable
private fun MessageBubbleContent(
    message: ChatMessage,
    isFromMe: Boolean,
    onReactionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bubbleGradient = if (isFromMe) {
        Brush.horizontalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
            )
        )
    }
    
    val textColor = if (isFromMe) 
        MaterialTheme.colorScheme.onPrimary 
    else 
        MaterialTheme.colorScheme.onSurfaceVariant
        
    val alignment = if (isFromMe) Alignment.End else Alignment.Start

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        // Pinned message glow effect
        if (message.isPinned) {
            PinnedMessageGlow {
                MessageBubble(
                    message = message,
                    isFromMe = isFromMe,
                    bubbleGradient = bubbleGradient,
                    textColor = textColor,
                    onReactionClick = onReactionClick
                )
            }
        } else {
            MessageBubble(
                message = message,
                isFromMe = isFromMe,
                bubbleGradient = bubbleGradient,
                textColor = textColor,
                onReactionClick = onReactionClick
            )
        }
    }
}

@Composable
private fun PinnedMessageGlow(
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    
    Box(
        modifier = Modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha)
            )
    ) {
        content()
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    isFromMe: Boolean,
    bubbleGradient: Brush,
    textColor: Color,
    onReactionClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .background(bubbleGradient, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .widthIn(max = 280.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp))
    ) {
        Column {
            // Sender name with color
            if (!isFromMe) {
                Text(
                    text = message.senderId,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = getUserColor(message.senderPermanentKey ?: message.senderId)
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            
            // Message content
            Text(
                text = message.content,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge
            )
            
            // Animated reactions
            if (message.reactions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedReactions(
                    reactions = message.reactions,
                    onReactionClick = { emoji -> 
                        // Handle reaction click
                    }
                )
            }
            
            // Timestamp and animated status
            Row(
                modifier = Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                if (isFromMe) {
                    AnimatedMessageStatus(status = message.status)
                }
            }
        }
    }
}

@Composable
private fun AnimatedReactions(
    reactions: Map<String, Int>,
    onReactionClick: (String) -> Unit
) {
    MessageReactions(
        reactions = reactions,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun getUserColor(userId: String): Color {
    val colors = listOf(
        Color(0xFFE57373), Color(0xFF81C784), Color(0xFF64B5F6),
        Color(0xFFFFB74D), Color(0xFFBA68C8), Color(0xFF4DB6AC),
        Color(0xFFF06292), Color(0xFF90A4AE)
    )
    return colors[Math.abs(userId.hashCode()) % colors.size]
}
