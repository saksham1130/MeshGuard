package com.meshguard.android.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import android.util.Log
import kotlinx.coroutines.delay
import android.os.Build
import androidx.compose.ui.text.withStyle
import android.media.MediaRecorder
import android.media.MediaPlayer
import java.io.File
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog

import com.google.accompanist.permissions.isGranted


import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState

import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop

/**
 * Input components for ChatScreen
 * Extracted from ChatScreen.kt for better organization
 */

/**
 * VisualTransformation that styles slash commands with background and color
 * while preserving cursor positioning and click handling
 */
class SlashCommandVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val slashCommandRegex = Regex("""(/\w+)(?=\s|$)""")
        val annotatedString = buildAnnotatedString {
            var lastIndex = 0
            
            slashCommandRegex.findAll(text.text).forEach { match ->
                // Add text before the match
                if (match.range.first > lastIndex) {
                    append(text.text.substring(lastIndex, match.range.first))
                }
                
                // Add the styled slash command
                withStyle(
                    style = SpanStyle(
                        color = Color(0xFF00FF7F), // Bright green
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        background = Color(0xFF2D2D2D) // Dark gray background
                    )
                ) {
                    append(match.value)
                }
                
                lastIndex = match.range.last + 1
            }
            
            // Add remaining text
            if (lastIndex < text.text.length) {
                append(text.text.substring(lastIndex))
            }
        }
        
        return TransformedText(
            text = annotatedString,
            offsetMapping = OffsetMapping.Identity
        )
    }
}





@Composable
fun MessageInput(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onSend: () -> Unit,
    _selectedPrivatePeer: String?,
    _currentChannel: String?,
    _nickname: String,
    modifier: Modifier = Modifier
) {
    val isFocused = remember { mutableStateOf(false) }
    val hasText = value.text.isNotBlank() // Check if there's text for send button state
    var showAttachmentOptions by remember { mutableStateOf(false) }
    var showVoiceNoteRecorder by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(targetValue = if (showAttachmentOptions) 45f else 0f, animationSpec = tween(durationMillis = 200))

    // Voice Note Recorder Dialog
    if (showVoiceNoteRecorder) {
        VoiceNoteRecorder(
            onDismiss = { showVoiceNoteRecorder = false },
            onSendVoiceNote = { filePath ->
                // TODO: Implement sending voice note via mesh service
                Log.d("MessageInput", "Voice note recorded: $filePath")
                showVoiceNoteRecorder = false
            }
        )
    }

    // Attachment options
    if (showAttachmentOptions) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            TextButton(onClick = { /* TODO: Implement Location */ }) {
                Text("Location")
            }
            TextButton(onClick = { showVoiceNoteRecorder = true; showAttachmentOptions = false }) {
                Text("Voice Note")
            }
            TextButton(onClick = { /* TODO: Implement Gallery */ }) {
                Text("Gallery")
            }
            TextButton(onClick = { /* TODO: Implement Camera */ }) {
                Text("Camera")
            }
        }
    }
    
    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom // Align to bottom for multiline input
    ) {
        // Plus button
        IconButton(
            onClick = { showAttachmentOptions = !showAttachmentOptions },
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer(rotationZ = rotationAngle)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Attach files",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Text input with placeholder
        Surface(
            shape = RoundedCornerShape(24.dp), // Rounded corners for the input field
            color = MaterialTheme.colorScheme.surface, // A subtle background color
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp) // Internal padding for text field
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface, // Use onSurface for text color
                        fontFamily = FontFamily.Monospace
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (hasText) onSend() // Only send if there's text
                    }),
                    visualTransformation = SlashCommandVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            isFocused.value = focusState.isFocused
                        }
                )

                // Show placeholder when there's no text
                if (value.text.isEmpty()) {
                    Text(
                        text = "type a message...",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), // Muted grey
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Send button with enabled/disabled state
        IconButton(
            onClick = { if (hasText) onSend() },
            enabled = hasText,
            modifier = Modifier.size(48.dp) // Larger button
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (!hasText) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f) // Disabled state
                        } else {
                            MaterialTheme.colorScheme.primary // Use primary color for send button
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send, // Use Send icon
                    contentDescription = "Send message",
                    modifier = Modifier.size(24.dp), // Larger icon
                    tint = if (!hasText) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.onPrimary // White icon on primary color
                    }
                )
            }
        }
    }
}

@Composable
fun CommandSuggestionsBox(
    suggestions: List<CommandSuggestion>,
    onSuggestionClick: (CommandSuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .padding(vertical = 8.dp)
    ) {
        suggestions.forEach { suggestion: CommandSuggestion ->
            CommandSuggestionItem(
                suggestion = suggestion,
                onClick = { onSuggestionClick(suggestion) }
            )
        }
    }
}

@Composable
fun CommandSuggestionItem(
    suggestion: CommandSuggestion,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .background(Color.Gray.copy(alpha = 0.1f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Show all aliases together
        val allCommands = if (suggestion.aliases.isNotEmpty()) {
            listOf(suggestion.command) + suggestion.aliases
        } else {
            listOf(suggestion.command)
        }
        
        Text(
            text = allCommands.joinToString(", "),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp
        )
        
        // Show syntax if any
        suggestion.syntax?.let { syntax ->
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = syntax,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                fontSize = 10.sp
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Show description
        Text(
            text = suggestion.description,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceNoteRecorder(
    onDismiss: () -> Unit,
    onSendVoiceNote: (String) -> Unit // Callback with file path
) {
    val context = LocalContext.current
    var mediaRecorder: MediaRecorder? by remember { mutableStateOf(null) }
    var audioFilePath: String? by remember { mutableStateOf(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingTime by remember { mutableStateOf(0L) }

    // Timer for recording duration
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (recordingTime < 16000L) { // 16 seconds limit
                delay(100L)
                recordingTime += 100L
            }
            // Stop recording automatically after 16 seconds
            if (isRecording) {
                mediaRecorder?.stop()
                mediaRecorder?.release()
                mediaRecorder = null
                isRecording = false
                Log.d("VoiceNoteRecorder", "Recording stopped automatically after 16 seconds.")
            }
        }
    }

    // Request RECORD_AUDIO permission
    val recordAudioPermissionState = rememberPermissionState(android.Manifest.permission.RECORD_AUDIO)

    // UI for recorder
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Voice Note",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "${recordingTime / 1000}s / 16s",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (recordingTime >= 15000L) Color.Red else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Record Button
                    IconButton(
                        onClick = {
                            if (isRecording) {
                                // Stop recording
                                mediaRecorder?.stop()
                                mediaRecorder?.release()
                                mediaRecorder = null
                                isRecording = false
                                Log.d("VoiceNoteRecorder", "Recording stopped manually.")
                            } else {
                                // Start recording
                                if (recordAudioPermissionState.status.isGranted) {
                                    try {
                                        val fileName = "voice_note_${System.currentTimeMillis()}.m4a"
                                        audioFilePath = File(context.cacheDir, fileName).absolutePath

                                        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            MediaRecorder(context)
                                        } else {
                                            @Suppress("DEPRECATION")
                                            MediaRecorder()
                                        }
                                        mediaRecorder?.apply {
                                            setAudioSource(MediaRecorder.AudioSource.MIC)
                                            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                            setAudioEncodingBitRate(96000)
                                            setAudioSamplingRate(44100)
                                            setOutputFile(audioFilePath)
                                            prepare()
                                            start()
                                            isRecording = true
                                            recordingTime = 0L
                                            Log.d("VoiceNoteRecorder", "Recording started: $audioFilePath")
                                        }
                                    } catch (e: Exception) {
                                        Log.e("VoiceNoteRecorder", "Failed to start recording: ${e.message}")
                                        isRecording = false
                                        audioFilePath = null
                                    }
                                } else {
                                    recordAudioPermissionState.launchPermissionRequest()
                                }
                            }
                        },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isRecording) "Stop Recording" else "Start Recording",
                            tint = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary
                        )
                    }

                    // Send Button
                    IconButton(
                        onClick = {
                            audioFilePath?.let { path ->
                                onSendVoiceNote(path)
                                onDismiss()
                            }
                        },
                        enabled = !isRecording && audioFilePath != null,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Voice Note",
                            tint = if (!isRecording && audioFilePath != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}