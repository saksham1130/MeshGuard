package com.meshguard.android.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meshguard.android.ai.SentimentAnalyzer
import com.meshguard.android.ai.Sentiment
import com.meshguard.android.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SmartMessageBubble(
    message: ChatMessage,
    currentNickname: String,
    sentimentAnalyzer: SentimentAnalyzer,
    modifier: Modifier = Modifier
) {
    val isSelf = message.senderId == currentNickname
    val sentimentResult = remember(message.content) {
        sentimentAnalyzer.analyzeSentiment(message.content)
    }
    
    // Adjust bubble color based on sentiment for received messages
    val bubbleColor = if (isSelf) {
        MaterialTheme.colorScheme.primary
    } else {
        when (sentimentResult.sentiment) {
            Sentiment.VERY_POSITIVE -> MaterialTheme.colorScheme.primaryContainer
            Sentiment.POSITIVE -> MaterialTheme.colorScheme.surfaceVariant
            Sentiment.VERY_NEGATIVE -> MaterialTheme.colorScheme.errorContainer
            Sentiment.NEGATIVE -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surfaceVariant
        }
    }
    
    val textColor = if (isSelf) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        when (sentimentResult.sentiment) {
            Sentiment.VERY_NEGATIVE -> MaterialTheme.colorScheme.onErrorContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    
    val alignment = if (isSelf) Alignment.End else Alignment.Start

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp),
        horizontalAlignment = alignment
    ) {
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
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
                // Sender name for received messages with sentiment indicator
                if (!isSelf) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = message.senderId,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = getUserColor(message.senderId)
                        )
                        
                        // Sentiment indicator for high-confidence results
                        if (sentimentResult.confidence > 0.7f && 
                            sentimentResult.sentiment != Sentiment.NEUTRAL) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sentimentAnalyzer.getSentimentEmoji(sentimentResult.sentiment),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                
                // Message content
                Text(
                    text = message.content,
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
                
                // Sentiment keywords (for debugging/moderation)
                if (sentimentResult.keywords.isNotEmpty() && 
                    (sentimentResult.sentiment == Sentiment.VERY_NEGATIVE || 
                     sentimentResult.sentiment == Sentiment.VERY_POSITIVE) &&
                    sentimentResult.confidence > 0.8f) {
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        sentimentResult.keywords.take(3).forEach { keyword ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = sentimentAnalyzer.getSentimentColor(sentimentResult.sentiment)
                                    .copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = keyword,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = sentimentAnalyzer.getSentimentColor(sentimentResult.sentiment)
                                )
                            }
                        }
                    }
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
        }
        
        // Moderation alert for very negative messages
        if (!isSelf && sentimentResult.sentiment == Sentiment.VERY_NEGATIVE && 
            sentimentResult.confidence > 0.8f) {
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Message may need attention",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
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
