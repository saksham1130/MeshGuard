package com.meshguard.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.ai.SmartTextPredictor
import com.meshguard.android.ai.SentimentAnalyzer
import com.meshguard.android.ai.TextSuggestion
import com.meshguard.android.ai.SuggestionType

@Composable
fun SmartChatInput(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    textPredictor: SmartTextPredictor,
    sentimentAnalyzer: SentimentAnalyzer,
    modifier: Modifier = Modifier
) {
    val suggestions by textPredictor.suggestions.collectAsState()
    val sentimentResult = remember(message) {
        if (message.isNotBlank()) sentimentAnalyzer.analyzeSentiment(message) else null
    }
    
    // Update predictions when message changes
    LaunchedEffect(message) {
        textPredictor.predictText(message)
    }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box {
            // Glassmorphism background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .blur(radius = 8.dp)
            )
            
            Column {
                // Suggestions row with glass effect
                if (suggestions.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(suggestions) { suggestion ->
                                SuggestionChip(
                                    suggestion = suggestion,
                                    onClick = {
                                        when (suggestion.type) {
                                            SuggestionType.EMOJI -> {
                                                onMessageChange(message + suggestion.text)
                                            }
                                            SuggestionType.QUICK_REPLY -> {
                                                onMessageChange(suggestion.text)
                                            }
                                            else -> {
                                                onMessageChange(suggestion.text)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                            // Input row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Attachment button
                                IconButton(
                                    onClick = { /* TODO: Handle attachment */ },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.AttachFile,
                                        contentDescription = "Attach file",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                
                                // Text input with sentiment indicator
                                OutlinedTextField(
                                    value = message,
                                    onValueChange = onMessageChange,
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Type a message...") },
                                    shape = RoundedCornerShape(24.dp),
                                    maxLines = 4,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = sentimentResult?.let { 
                                            sentimentAnalyzer.getSentimentColor(it.sentiment) 
                                        } ?: MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    trailingIcon = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // Sentiment indicator
                                            sentimentResult?.let { result ->
                                                if (result.confidence > 0.6f) {
                                                    Text(
                                                        text = sentimentAnalyzer.getSentimentEmoji(result.sentiment),
                                                        modifier = Modifier.padding(end = 4.dp)
                                                    )
                                                }
                                            }
                                            
                                            IconButton(onClick = { /* TODO: Show emoji picker */ }) {
                                                Icon(
                                                    Icons.Filled.EmojiEmotions,
                                                    contentDescription = "Emoji",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                )
                                
                                // Send button
                                FloatingActionButton(
                                    onClick = {
                                        if (message.isNotBlank()) {
                                            textPredictor.learnFromMessage(message)
                                            onSendMessage()
                                        }
                                    },
                                    modifier = Modifier.size(48.dp),
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    elevation = FloatingActionButtonDefaults.elevation(
                                        defaultElevation = 4.dp,
                                        pressedElevation = 8.dp
                                    )
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

@Composable
private fun SuggestionChip(
    suggestion: TextSuggestion,
    onClick: () -> Unit
) {
    val chipColor = when (suggestion.type) {
        SuggestionType.EMOJI -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
        SuggestionType.QUICK_REPLY -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    }
    
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = chipColor,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            chipColor,
                            chipColor.copy(alpha = 0.9f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = suggestion.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // Confidence indicator for non-emoji suggestions
                if (suggestion.type != SuggestionType.EMOJI && suggestion.confidence > 0.8f) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
