package com.meshguard.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.meshguard.android.ui.viewmodel.SharedViewModel

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListScreen(navController: NavController, sharedViewModel: SharedViewModel) {
    val nearbyPeers by sharedViewModel.peers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Connected Peers") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            if (nearbyPeers.isEmpty()) {
                Text(
                    text = "No peers connected yet.",
                    modifier = Modifier.padding(32.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
            } else {
                LazyColumn {
                    items(nearbyPeers) { peer ->
                        ListItem(
                            headlineContent = { Text(peer.name) },
                            modifier = Modifier.clickable {
                                navController.navigate("chat/${peer.name}")
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}