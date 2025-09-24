package com.meshguard.android.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import com.meshguard.android.security.ChatLockManager
import com.meshguard.android.ui.animations.ScaleAnimation
import com.meshguard.android.ui.components.ChatLongPressMenu
import com.meshguard.android.ui.components.PatternLockDialog
import com.meshguard.android.ui.viewmodel.SharedViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PrivateChatScreen(
    sharedViewModel: SharedViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatLockManager = remember { ChatLockManager(context) }
    
    val privateMessages by sharedViewModel.privateMessages.collectAsState()
    val pinnedChats by sharedViewModel.pinnedChats.collectAsState()
    val lockedChats by sharedViewModel.lockedChats.collectAsState()
    
    var selectedChatId by remember { mutableStateOf<String?>(null) }
    var showLongPressMenu by remember { mutableStateOf(false) }
    var showPatternDialog by remember { mutableStateOf(false) }
    var patternAction by remember { mutableStateOf<() -> Unit>({}) }
    
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Private Chats") }
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Pinned chats first
            val pinnedChatsList = privateMessages.filter { pinnedChats.contains(it.key) }
            val regularChatsList = privateMessages.filter { !pinnedChats.contains(it.key) }
            
            if (pinnedChatsList.isNotEmpty()) {
                item {
                    Text(
                        text = "Pinned Chats",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            
            items(pinnedChatsList.toList()) { (chatId, messages) ->
                ChatItem(
                    chatId = chatId,
                    messages = messages,
                    isPinned = true,
                    isLocked = lockedChats.contains(chatId),
                    onChatClick = { 
                        if (lockedChats.contains(chatId)) {
                            selectedChatId = chatId
                            patternAction = {
                                // Navigate to chat
                            }
                            showPatternDialog = true
                        } else {
                            // Navigate to chat directly
                        }
                    },
                    onLongPress = {
                        selectedChatId = chatId
                        showLongPressMenu = true
                    }
                )
            }
            
            if (regularChatsList.isNotEmpty()) {
                item {
                    Text(
                        text = "Chats",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            
            items(regularChatsList.toList()) { (chatId, messages) ->
                ChatItem(
                    chatId = chatId,
                    messages = messages,
                    isPinned = false,
                    isLocked = lockedChats.contains(chatId),
                    onChatClick = { 
                        if (lockedChats.contains(chatId)) {
                            selectedChatId = chatId
                            patternAction = {
                                // Navigate to chat
                            }
                            showPatternDialog = true
                        } else {
                            // Navigate to chat directly
                        }
                    },
                    onLongPress = {
                        selectedChatId = chatId
                        showLongPressMenu = true
                    }
                )
            }
        }
    }
    
    // Long Press Menu
    if (showLongPressMenu && selectedChatId != null) {
        ChatLongPressMenu(
            chatId = selectedChatId!!,
            isPinned = pinnedChats.contains(selectedChatId),
            isLocked = lockedChats.contains(selectedChatId),
            onDismiss = { showLongPressMenu = false },
            onPinChat = { sharedViewModel.pinChat(selectedChatId!!) },
            onUnpinChat = { sharedViewModel.unpinChat(selectedChatId!!) },
            onLockChat = {
                if (chatLockManager.isLockSet) {
                    sharedViewModel.lockChat(selectedChatId!!)
                } else {
                    // Show pattern setup dialog
                    patternAction = {
                        sharedViewModel.lockChat(selectedChatId!!)
                    }
                    showPatternDialog = true
                }
            },
            onUnlockChat = {
                patternAction = {
                    sharedViewModel.unlockChat(selectedChatId!!)
                }
                showPatternDialog = true
            }
        )
    }
    
    // Pattern Dialog
    if (showPatternDialog) {
        PatternLockDialog(
            title = if (chatLockManager.isLockSet) "Enter Pattern" else "Set Pattern Lock",
            onDismiss = { showPatternDialog = false },
            onPatternComplete = { pattern ->
                if (chatLockManager.isLockSet) {
                    if (chatLockManager.verifyPattern(pattern)) {
                        patternAction()
                        showPatternDialog = false
                    }
                } else {
                    chatLockManager.setLockPattern(pattern)
                    patternAction()
                    showPatternDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatItem(
    chatId: String,
    messages: List<com.meshguard.android.model.ChatMessage>,
    isPinned: Boolean,
    isLocked: Boolean,
    onChatClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    ScaleAnimation(targetScale = if (isPressed) 0.98f else 1f) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        isPressed = true
                        onChatClick()
                    },
                    onLongClick = {
                        isPressed = true
                        onLongPress()
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Animated chat name
                        AnimatedContent(
                            targetState = chatId,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(300)) togetherWith
                                        fadeOut(animationSpec = tween(300))
                            },
                            label = "chat_name"
                        ) { name ->
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        // Animated pin icon
                        AnimatedVisibility(
                            visible = isPinned,
                            enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + 
                                   fadeIn(animationSpec = tween(300)),
                            exit = scaleOut(animationSpec = tween(200)) + 
                                  fadeOut(animationSpec = tween(200))
                        ) {
                            Row {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = Color.Blue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        
                        // Animated lock icon
                        AnimatedVisibility(
                            visible = isLocked,
                            enter = slideInHorizontally(tween(300)) + fadeIn(animationSpec = tween(300)),
                            exit = slideOutHorizontally(tween(200)) + fadeOut(animationSpec = tween(200))
                        ) {
                            Row {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.Red,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    
                    // Animated last message
                    if (messages.isNotEmpty()) {
                        AnimatedContent(
                            targetState = messages.last().content,
                            transitionSpec = {
                                slideInVertically { it } + fadeIn() togetherWith
                                        slideOutVertically { -it } + fadeOut()
                            },
                            label = "last_message"
                        ) { content ->
                            Text(
                                text = content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
                
                // Animated message count
                AnimatedContent(
                    targetState = messages.size,
                    transitionSpec = {
                        scaleIn(tween(300)) + fadeIn(tween(300)) togetherWith
                                scaleOut(tween(200)) + fadeOut(tween(200))
                    },
                    label = "message_count"
                ) { count ->
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}
