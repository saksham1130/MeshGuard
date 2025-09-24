package com.meshguard.android.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.meshguard.android.model.ChatMessage

data class DebugInfo(
    val title: String,
    val value: String,
    val type: DebugType = DebugType.INFO
)

enum class DebugType {
    INFO, WARNING, ERROR, SUCCESS
}

@Composable
fun DeveloperModePanel(
    permanentKey: String,
    activeConnections: Int,
    messageQueue: List<ChatMessage>,
    hopCounts: Map<String, Int>,
    sessionKeys: List<String>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Identity", "Network", "Messages", "Sessions")
    
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    MeshGuardIcons.DeveloperMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Developer Mode",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tabs
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tab content
            when (selectedTab) {
                0 -> IdentityTab(permanentKey)
                1 -> NetworkTab(activeConnections, hopCounts)
                2 -> MessagesTab(messageQueue)
                3 -> SessionsTab(sessionKeys)
            }
        }
    }
}

@Composable
private fun IdentityTab(permanentKey: String) {
    val debugInfo = listOf(
        DebugInfo("Permanent Key", permanentKey.take(16) + "...", DebugType.SUCCESS),
        DebugInfo("Key Length", "${permanentKey.length} chars", DebugType.INFO),
        DebugInfo("Key Type", "Ed25519", DebugType.INFO),
        DebugInfo("Storage", "EncryptedSharedPrefs", DebugType.SUCCESS)
    )
    
    DebugInfoList(debugInfo)
}

@Composable
private fun NetworkTab(activeConnections: Int, hopCounts: Map<String, Int>) {
    val debugInfo = mutableListOf(
        DebugInfo("Active Connections", activeConnections.toString(), 
            if (activeConnections > 0) DebugType.SUCCESS else DebugType.WARNING),
        DebugInfo("Mesh Nodes", hopCounts.size.toString(), DebugType.INFO)
    )
    
    hopCounts.forEach { (nodeId, hops) ->
        debugInfo.add(
            DebugInfo("Node ${nodeId.take(8)}", "$hops hops", DebugType.INFO)
        )
    }
    
    DebugInfoList(debugInfo)
}

@Composable
private fun MessagesTab(messageQueue: List<ChatMessage>) {
    val debugInfo = listOf(
        DebugInfo("Queued Messages", messageQueue.size.toString(), 
            if (messageQueue.isEmpty()) DebugType.SUCCESS else DebugType.WARNING),
        DebugInfo("Encrypted Messages", 
            messageQueue.count { it.isEncrypted }.toString(), DebugType.INFO),
        DebugInfo("Failed Messages", 
            messageQueue.count { it.status == ChatMessage.MessageStatus.FAILED }.toString(),
            if (messageQueue.none { it.status == ChatMessage.MessageStatus.FAILED }) 
                DebugType.SUCCESS else DebugType.ERROR)
    )
    
    DebugInfoList(debugInfo)
}

@Composable
private fun SessionsTab(sessionKeys: List<String>) {
    val debugInfo = sessionKeys.mapIndexed { index, key ->
        DebugInfo("Session $index", key.take(16) + "...", DebugType.INFO)
    }
    
    if (debugInfo.isEmpty()) {
        DebugInfoList(listOf(DebugInfo("No Active Sessions", "0", DebugType.WARNING)))
    } else {
        DebugInfoList(debugInfo)
    }
}

@Composable
private fun DebugInfoList(debugInfo: List<DebugInfo>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.heightIn(max = 200.dp)
    ) {
        items(debugInfo) { info ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = info.value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = when (info.type) {
                        DebugType.SUCCESS -> Color.Green
                        DebugType.WARNING -> Color(0xFFFF9800)
                        DebugType.ERROR -> Color.Red
                        DebugType.INFO -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}
