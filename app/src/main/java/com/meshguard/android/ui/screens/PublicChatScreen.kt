package com.meshguard.android.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import com.meshguard.android.R
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.ui.components.ChatMessageBubble
import com.meshguard.android.ui.components.HoldToRecordButton
import com.meshguard.android.ui.components.MeshNetworkVisualizer
import com.meshguard.android.ui.components.SimpleChatInput
import com.meshguard.android.ui.components.SimpleForwardDialog
import com.meshguard.android.ui.components.SimpleMessageSearch
import com.meshguard.android.ui.components.SimpleStatusBar
import com.meshguard.android.ui.components.SimpleTypingIndicator
import com.meshguard.android.ui.components.SimplePresenceIndicator
import com.meshguard.android.ui.viewmodel.SharedViewModel
import com.meshguard.android.data.PresenceStatus
import androidx.compose.foundation.layout.imePadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicChatScreen(navController: NavController, sharedViewModel: SharedViewModel) {
    val messages by sharedViewModel.publicMessages.collectAsState()
    var messageInput by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showForwardDialog by remember { mutableStateOf(false) }
    var messageToForward by remember { mutableStateOf<ChatMessage?>(null) }
    val searchQuery by sharedViewModel.searchQuery.collectAsState()
    val myNickname by sharedViewModel.nickname.collectAsState()
    val listState = rememberLazyListState()
    val isDarkTheme by sharedViewModel.isDarkTheme.collectAsState()
    val onlineUsers by sharedViewModel.onlineUsers.collectAsState()
    val meshGuardDevices by sharedViewModel.meshGuardDevices.collectAsState()
    val discoveredBLEDevices by sharedViewModel.discoveredBLEDevices.collectAsState()
    var showVoiceRecorder by remember { mutableStateOf(false) }
    var showFilePicker by remember { mutableStateOf(false) }

    // Scroll to the bottom when a new message comes in
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Typing indicator logic
    LaunchedEffect(messageInput) {
        isTyping = messageInput.isNotEmpty()
        if (isTyping) {
            delay(2000)
            isTyping = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Custom logo - bigger and more visible
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "MeshGuard Logo",
                            modifier = Modifier.size(36.dp) // Increased from 24dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Public Chat",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (onlineUsers.isNotEmpty()) {
                                Text(
                                    "${onlineUsers.size} online",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Search button
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(
                            if (showSearch) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = if (showSearch) "Close Search" else "Search Messages"
                        )
                    }
                    
                    // Theme selector dropdown with visual feedback
                    var showThemeMenu by remember { mutableStateOf(false) }
                    val selectedTheme by sharedViewModel.selectedTheme.collectAsState()
                    val isDarkTheme by sharedViewModel.isDarkTheme.collectAsState()
                    
                    Box {
                        IconButton(onClick = { showThemeMenu = true }) {
                            Icon(
                                Icons.Filled.Palette,
                                contentDescription = "Theme",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showThemeMenu,
                            onDismissRequest = { showThemeMenu = false }
                        ) {
                            // Light Mode
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (selectedTheme == "default" && !isDarkTheme) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text("Light Mode")
                                    }
                                },
                                onClick = {
                                    sharedViewModel.setTheme("default")
                                    sharedViewModel.setDarkThemePreference(false)
                                    showThemeMenu = false
                                }
                            )
                            
                            // Dark Mode
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (selectedTheme == "default" && isDarkTheme) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text("Dark Mode")
                                    }
                                },
                                onClick = {
                                    sharedViewModel.setTheme("default")
                                    sharedViewModel.setDarkThemePreference(true)
                                    showThemeMenu = false
                                }
                            )
                            
                            // Cyber Theme
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (selectedTheme == "cyber") {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text("Cyber Hacker", color = Color(0xFF00FF41))
                                    }
                                },
                                onClick = {
                                    sharedViewModel.setTheme("cyber")
                                    showThemeMenu = false
                                }
                            )
                        }
                    }
                    
                    // Refresh button
                    IconButton(
                        onClick = { 
                            sharedViewModel.refreshMeshNetwork()
                        }
                    ) {
                        Icon(
                            Icons.Filled.Refresh, 
                            contentDescription = "Refresh Network",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    // Settings button (includes dark/light mode toggle)
                    IconButton(onClick = { navController.navigate("settings_screen") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            HoldToRecordButton(
                onStartRecording = { /* Start recording */ },
                onStopRecording = { 
                    sharedViewModel.sendPublicMessage("🎤 Voice message recorded")
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Message Area
            if (messages.isEmpty()) {
                // Beautiful empty state
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(60.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Hub,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Welcome to MeshGuard!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Start a conversation or wait for nearby devices to connect.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    
                    if (onlineUsers.isEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Text(
                                text = "💡 Tip: Enable Bluetooth and location to discover nearby devices",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Mesh hop explanation
                        com.meshguard.android.ui.components.MeshHopExplainer(
                            meshGuardDevices = meshGuardDevices.size,
                            totalBLEDevices = discoveredBLEDevices.size
                        )
                    }
                }
            } else {
                // Message list with better styling
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages) { message ->
                        ChatMessageBubble(
                            message = message,
                            currentNickname = myNickname,
                            onReactionClick = { messageId, emoji ->
                                sharedViewModel.addReaction(messageId, emoji)
                            },
                            onForwardMessage = { msg ->
                                messageToForward = msg
                                showForwardDialog = true
                            },
                            onDeleteMessage = { messageId ->
                                sharedViewModel.deleteMessage(messageId)
                            }
                        )
                    }
                    
                    // Typing indicator
                    if (isTyping) {
                        item {
                            SimpleTypingIndicator(isTyping = true)
                        }
                    }
                }
            }

            // Search bar
            if (showSearch) {
                SimpleMessageSearch(
                    searchQuery = searchQuery,
                    onSearchChange = { sharedViewModel.updateSearchQuery(it) },
                    onClose = { 
                        showSearch = false
                        sharedViewModel.updateSearchQuery("")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            // Status Bar with 5 essential features
            SimpleStatusBar(
                sharedViewModel = sharedViewModel,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // Mesh Network Visualizer
            MeshNetworkVisualizer(
                sharedViewModel = sharedViewModel,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            // Chat Input with 5 essential features
            SimpleChatInput(
                sharedViewModel = sharedViewModel,
                modifier = Modifier.padding(16.dp)
            )
        }
        
        // Voice recorder dialog
        if (showVoiceRecorder) {
            com.meshguard.android.ui.components.VoiceRecorderDialog(
                onDismiss = { showVoiceRecorder = false },
                onVoiceRecorded = { filePath ->
                    sharedViewModel.sendPublicMessage("🎤 Voice message: $filePath")
                }
            )
        }
        
        // File picker dialog
        if (showFilePicker) {
            com.meshguard.android.ui.components.FilePickerDialog(
                onDismiss = { showFilePicker = false },
                onFileSelected = { uri, type ->
                    showFilePicker = false // Dismiss dialog immediately
                    val fileName = uri.lastPathSegment ?: "file"
                    val message = when (type) {
                        "image" -> "📷 Photo: $fileName"
                        "camera" -> "📸 Camera: $fileName"
                        "document" -> "📄 Document: $fileName"
                        else -> "📎 File: $fileName"
                    }
                    // Send immediately without delay
                    sharedViewModel.sendPublicMessage(message)
                }
            )
        }
    }
    
    // Forward message dialog
    if (showForwardDialog && messageToForward != null) {
        SimpleForwardDialog(
            message = messageToForward!!.content,
            onDismiss = { 
                showForwardDialog = false
                messageToForward = null
            },
            onForward = { recipients ->
                sharedViewModel.forwardMessage(messageToForward!!, recipients)
                showForwardDialog = false
                messageToForward = null
            }
        )
    }
}
