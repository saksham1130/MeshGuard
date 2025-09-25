package com.meshguard.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.meshguard.android.security.ChatLockManager
import com.meshguard.android.ui.components.PatternLockDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val chatLockManager = remember { ChatLockManager(context) }
    
    var showPatternDialog by remember { mutableStateOf(false) }
    var showChangePatternDialog by remember { mutableStateOf(false) }
    var patternDialogTitle by remember { mutableStateOf("") }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Settings") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Security",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Pattern Lock Setting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pattern Lock",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (chatLockManager.isLockSet) "Pattern is set" else "No pattern set",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            if (chatLockManager.isLockSet) {
                                TextButton(
                                    onClick = {
                                        patternDialogTitle = "Enter Current Pattern"
                                        showChangePatternDialog = true
                                    }
                                ) {
                                    Text("Change")
                                }
                            } else {
                                TextButton(
                                    onClick = {
                                        patternDialogTitle = "Set Pattern Lock"
                                        showPatternDialog = true
                                    }
                                ) {
                                    Text("Set Pattern")
                                }
                            }
                        }
                        
                        if (chatLockManager.isLockSet) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "This pattern will be used to lock/unlock private chats",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Privacy",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chat Lock Info",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Long press any private chat to pin or lock it",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "Info",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Pattern Lock Dialog
    if (showPatternDialog) {
        PatternLockDialog(
            title = patternDialogTitle,
            onDismiss = { showPatternDialog = false },
            onPatternComplete = { pattern ->
                chatLockManager.setLockPattern(pattern)
                showPatternDialog = false
            }
        )
    }
    
    // Change Pattern Dialog
    if (showChangePatternDialog) {
        PatternLockDialog(
            title = "Enter Current Pattern",
            onDismiss = { showChangePatternDialog = false },
            onPatternComplete = { oldPattern ->
                if (chatLockManager.verifyPattern(oldPattern)) {
                    showChangePatternDialog = false
                    patternDialogTitle = "Set New Pattern"
                    showPatternDialog = true
                } else {
                    // Show error - wrong pattern
                    showChangePatternDialog = false
                }
            }
        )
    }
}
