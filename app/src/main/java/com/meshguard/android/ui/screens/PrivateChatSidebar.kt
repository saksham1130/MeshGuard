package com.meshguard.android.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.meshguard.android.data.Peer
import com.meshguard.android.ui.viewmodel.SharedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateChatSidebar(navController: NavController, sharedViewModel: SharedViewModel, onCloseDrawer: () -> Unit) {
    val nearbyPeers by sharedViewModel.peers.collectAsState(emptyList<Peer>())
    val context = LocalContext.current

    var showPasswordSetupDialog by remember { mutableStateOf(false) }
    var showPasswordInputDialog by remember { mutableStateOf(false) }
    var selectedPeerForPassword by remember { mutableStateOf<Peer?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Private Chat", color = MaterialTheme.colorScheme.onSurface) },
            navigationIcon = {
                IconButton(onClick = onCloseDrawer) {
                    Icon(Icons.Default.Close, contentDescription = "Close Private Chat")
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (nearbyPeers.isEmpty()) {
            Text("No nearby devices found for private chat.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurface)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(nearbyPeers) { peer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(peer.id) {
                                detectTapGestures(
                                    onLongPress = {
                                        selectedPeerForPassword = peer
                                        if (sharedViewModel.hasPasswordForPeer(peer.id)) {
                                            showPasswordInputDialog = true
                                        } else {
                                            showPasswordSetupDialog = true
                                        }
                                    },
                                    onTap = {
                                        // Regular tap navigates directly if no password is set
                                        if (!sharedViewModel.hasPasswordForPeer(peer.id)) {
                                            navController.navigate("chat/${peer.id}")
                                            onCloseDrawer()
                                        } else {
                                            // If password is set, a tap does nothing, long press is required
                                            Toast.makeText(context, "Long press to open private chat with password", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                                                    Text(text = peer.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = peer.id, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }

    selectedPeerForPassword?.let { peer ->
        if (showPasswordSetupDialog) {
            PasswordSetupDialog(peerName = peer.name,
                onSetPassword = { newPassword ->
                    sharedViewModel.setPasswordForPeer(peer.id, newPassword)
                    showPasswordSetupDialog = false
                    navController.navigate("chat/${peer.id}")
                    onCloseDrawer()
                },
                onDismiss = { showPasswordSetupDialog = false })
        }

        if (showPasswordInputDialog) {
            PasswordInputDialog(peerName = peer.name,
                onVerifyPassword = { enteredPassword ->
                    if (sharedViewModel.verifyPasswordForPeer(peer.id, enteredPassword)) {
                        showPasswordInputDialog = false
                        navController.navigate("chat/${peer.id}")
                        onCloseDrawer()
                    } else {
                        Toast.makeText(context, "Incorrect password", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { showPasswordInputDialog = false })
        }
    }
}
