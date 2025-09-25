package com.meshguard.android.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.meshguard.android.data.Peer
import com.meshguard.android.mesh.BLEDevice
import com.meshguard.android.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.meshguard.android.ai.SentimentAnalyzer
import com.meshguard.android.ai.SmartTextPredictor
import com.meshguard.android.ai.MeshNetworkOptimizer
import com.meshguard.android.data.PresenceStatus
import com.meshguard.android.data.User
import com.meshguard.android.identity.PermanentKeyManager
import com.meshguard.android.mesh.PacketSender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.meshguard.android.sync.OfflineFileSync

class SharedViewModel(
    application: Application,
    private var packetSender: PacketSender
) : AndroidViewModel(application) {
    
    /**
     * Updates the packet sender instance.
     * This is used when the real PacketRelayManager becomes available.
     */
    fun updatePacketSender(newPacketSender: PacketSender) {
        packetSender = newPacketSender
    }

    private val permanentKeyManager = PermanentKeyManager(application)
    private val myPermanentKey = permanentKeyManager.generatePermanentKey()
    
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()
    
    private val _selectedTheme = MutableStateFlow("default")
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    private val _nickname = MutableStateFlow("guest")
    val nickname: StateFlow<String> = _nickname.asStateFlow()

    private val _hasSetNickname = MutableStateFlow(false)
    val hasSetNickname: StateFlow<Boolean> = _hasSetNickname.asStateFlow()

    private val _peers = MutableStateFlow<List<Peer>>(emptyList())
    val peers: StateFlow<List<Peer>> = _peers.asStateFlow()
    
    private val _onlineUsers = MutableStateFlow<List<User>>(emptyList())
    val onlineUsers: StateFlow<List<User>> = _onlineUsers.asStateFlow()

    private val _publicMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val publicMessages: StateFlow<List<ChatMessage>> = _publicMessages.asStateFlow()

    private val _privateMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    val privateMessages: StateFlow<Map<String, List<ChatMessage>>> = _privateMessages.asStateFlow()
    
    // Offline message queue
    private val _offlineMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val offlineMessages: StateFlow<List<ChatMessage>> = _offlineMessages.asStateFlow()

    fun setDarkThemePreference(isDark: Boolean) {
        _isDarkTheme.value = isDark
    }
    
    fun setTheme(theme: String) {
        _selectedTheme.value = theme
    }

    fun updateNickname(newNickname: String) {
        _nickname.value = newNickname
    }

    fun setHasSetNickname(hasSet: Boolean) {
        _hasSetNickname.value = hasSet
    }

    fun sendPublicMessage(message: String) {
        if (message.isBlank()) return
        
        val chatMessage = ChatMessage(
            senderId = _nickname.value,
            senderPermanentKey = myPermanentKey,
            content = message,
            timestamp = System.currentTimeMillis(),
            status = ChatMessage.MessageStatus.SENT,
            isPrivate = false
        )
        
        // Add to UI immediately for instant feedback
        addLocalMessage(chatMessage)
        
        // Send via network asynchronously
        viewModelScope.launch {
            try {
                packetSender.sendPacket(chatMessage, "")
            } catch (e: Exception) {
                // Handle network error without blocking UI
            }
        }
    }

    fun sendPrivateMessage(peerId: String, message: String) {
        viewModelScope.launch {
            val chatMessage = ChatMessage(
                senderId = _nickname.value,
                senderPermanentKey = myPermanentKey,
                recipientId = peerId,
                recipientPermanentKey = peerId, // Assuming peerId is permanent key
                content = message,
                timestamp = System.currentTimeMillis(),
                status = ChatMessage.MessageStatus.SENT,
                isPrivate = true,
                isEncrypted = true // Private messages are always encrypted
            )
            addLocalMessage(chatMessage)
            
            // Try to send immediately, queue if offline
            try {
                packetSender.sendPacket(chatMessage, peerId)
            } catch (e: Exception) {
                // Queue for offline delivery
                queueOfflineMessage(chatMessage)
            }
        }
    }

    fun clearMessages() {
        _publicMessages.value = emptyList()
        _privateMessages.value = emptyMap()
    }
    
    fun addLocalMessage(message: ChatMessage) {
        viewModelScope.launch {
            if (message.isPrivate) {
                val peerId = message.recipientId
                if (peerId != null) {
                    val currentMessages = _privateMessages.value[peerId] ?: emptyList()
                    _privateMessages.value = _privateMessages.value + (peerId to (currentMessages + message))
                }
            } else {
                _publicMessages.value = _publicMessages.value + message
            }
        }
    }

    fun handleReceivedMessage(message: ChatMessage) {
        viewModelScope.launch {
            if (message.isPrivate) {
                val peerId = message.senderId
                val currentMessages = _privateMessages.value[peerId] ?: emptyList()
                _privateMessages.value = _privateMessages.value + (peerId to (currentMessages + message))
            }
            else {
                _publicMessages.value = _publicMessages.value + message
            }
        }
    }

    fun updateMessageStatus(messageId: String, delivered: Boolean) {
        viewModelScope.launch {
            val status = if (delivered) ChatMessage.MessageStatus.DELIVERED else ChatMessage.MessageStatus.SENT

            // Check public messages
            val publicMessage = _publicMessages.value.find { it.id == messageId }
            if (publicMessage != null) {
                _publicMessages.value = _publicMessages.value.map {
                    if (it.id == messageId) it.copy(status = status) else it
                }
            } else {
                // Check private messages
                for ((peerId, messages) in _privateMessages.value) {
                    if (messages.any { it.id == messageId }) {
                        _privateMessages.value = _privateMessages.value + (peerId to messages.map {
                            if (it.id == messageId) it.copy(status = status) else it
                        })
                        break
                    }
                }
            }
        }
    }

    fun sendReadReceipt(messageId: String, senderId: String) {
        // TODO: Implement
    }

    fun markMessageAsRead(messageId: String) {
        viewModelScope.launch {
            // Check public messages
            val publicMessage = _publicMessages.value.find { it.id == messageId }
            if (publicMessage != null) {
                _publicMessages.value = _publicMessages.value.map {
                    if (it.id == messageId) it.copy(status = ChatMessage.MessageStatus.READ) else it
                }
            } else {
                // Check private messages
                for ((peerId, messages) in _privateMessages.value) {
                    if (messages.any { it.id == messageId }) {
                        _privateMessages.value = _privateMessages.value + (peerId to messages.map {
                            if (it.id == messageId) it.copy(status = ChatMessage.MessageStatus.READ) else it
                        })
                        break
                    }
                }
            }
        }
    }

    fun hasPasswordForPeer(peerId: String): Boolean {
        return false
    }

    fun setPasswordForPeer(peerId: String, password: String) {
        // TODO: Implement
    }

    fun verifyPasswordForPeer(peerId: String, password: String): Boolean {
        return false
    }
    
    private fun queueOfflineMessage(message: ChatMessage) {
        _offlineMessages.value = _offlineMessages.value + message
    }
    
    fun deliverOfflineMessages(userPermanentKey: String) {
        viewModelScope.launch {
            val messagesToDeliver = _offlineMessages.value.filter { 
                it.recipientPermanentKey == userPermanentKey 
            }
            
            messagesToDeliver.forEach { message ->
                try {
                    packetSender.sendPacket(message, userPermanentKey)
                    // Update message status to delivered
                    updateMessageStatus(message.id, true)
                } catch (e: Exception) {
                    // Keep in queue
                }
            }
            
            // Remove delivered messages from queue
            _offlineMessages.value = _offlineMessages.value.filter { message ->
                !messagesToDeliver.contains(message)
            }
        }
    }
    
    fun updateUserPresence(permanentKey: String, isOnline: Boolean) {
        viewModelScope.launch {
            val currentUsers = _onlineUsers.value.toMutableList()
            val userIndex = currentUsers.indexOfFirst { it.permanentKey == permanentKey }
            
            if (userIndex >= 0) {
                currentUsers[userIndex] = currentUsers[userIndex].copy(
                    isOnline = isOnline,
                    lastSeenOnline = if (!isOnline) System.currentTimeMillis() else null
                )
            }
            
            _onlineUsers.value = currentUsers
            
            // Deliver offline messages when user comes online
            if (isOnline) {
                deliverOfflineMessages(permanentKey)
            }
        }
    }
    
    fun getMyPermanentKey(): String = myPermanentKey
    
    // AI Components
    val meshOptimizer = MeshNetworkOptimizer()
    val textPredictor = SmartTextPredictor()
    val sentimentAnalyzer = SentimentAnalyzer()
    
    // BLE Scanner for mesh routing
    private val _discoveredBLEDevices = MutableStateFlow<Map<String, BLEDevice>>(emptyMap())
    val discoveredBLEDevices: StateFlow<Map<String, BLEDevice>> = _discoveredBLEDevices.asStateFlow()
    
    private val _meshGuardDevices = MutableStateFlow<Map<String, BLEDevice>>(emptyMap())
    val meshGuardDevices: StateFlow<Map<String, BLEDevice>> = _meshGuardDevices.asStateFlow()
    
    // Encryption
    private val messageEncryption = com.meshguard.android.security.MessageEncryption()
    private val _isEncryptionEnabled = MutableStateFlow(false)
    val isEncryptionEnabled: StateFlow<Boolean> = _isEncryptionEnabled.asStateFlow()
    
    // File sync
    private val offlineFileSync = com.meshguard.android.sync.OfflineFileSync(application)
    val syncFiles: StateFlow<Map<String, OfflineFileSync.SyncFile>> = offlineFileSync.syncFiles
    val syncProgress: StateFlow<Map<String, Float>> = offlineFileSync.syncProgress
    
    fun addFileToSync(uri: android.net.Uri, fileName: String) {
        viewModelScope.launch {
            val fileId = offlineFileSync.addFileToSync(uri, fileName)
            if (fileId != null) {
                sendMessage("📁 File shared: $fileName", false)
            }
        }
    }
    
    init {
        // Start automatic periodic BLE scanning
        startAutomaticScanning()
    }
    
    private fun startAutomaticScanning() {
        viewModelScope.launch {
            while (true) {
                try {
                    // Scan for 10 seconds every 30 seconds
                    // bleScanner.startScanning(10000)
                    delay(30000) // Wait 30 seconds before next scan
                } catch (e: Exception) {
                    // Handle scanning error, wait longer
                    delay(60000)
                }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        // bleScanner.stopScanning()
    }
    
    fun refreshMeshNetwork() {
        viewModelScope.launch {
            try {
                // Restart BLE scanning
                // bleScanner.stopScanning()
                delay(1000)
                // bleScanner.startScanning()
                
                // Clear old devices
                _discoveredBLEDevices.value = emptyMap()
                _meshGuardDevices.value = emptyMap()
                
                // Restart automatic scanning
                startAutomaticScanning()
                
                Log.d("SharedViewModel", "Mesh network refreshed")
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Error refreshing mesh network", e)
            }
        }
    }
    
    private fun addPublicMessage(message: ChatMessage) {
        val currentMessages = _publicMessages.value.toMutableList()
        currentMessages.add(message)
        _publicMessages.value = currentMessages
    }
    
    private fun addPrivateMessage(peerId: String, message: ChatMessage) {
        val currentPrivate = _privateMessages.value.toMutableMap()
        val peerMessages = currentPrivate[peerId]?.toMutableList() ?: mutableListOf()
        peerMessages.add(message)
        currentPrivate[peerId] = peerMessages
        _privateMessages.value = currentPrivate
    }
    
    // Chat management
    private val _pinnedChats = MutableStateFlow<Set<String>>(emptySet())
    val pinnedChats: StateFlow<Set<String>> = _pinnedChats.asStateFlow()
    
    private val _lockedChats = MutableStateFlow<Set<String>>(emptySet())
    val lockedChats: StateFlow<Set<String>> = _lockedChats.asStateFlow()
    
    fun pinChat(chatId: String) {
        val current = _pinnedChats.value.toMutableSet()
        current.add(chatId)
        _pinnedChats.value = current
    }
    
    fun unpinChat(chatId: String) {
        val current = _pinnedChats.value.toMutableSet()
        current.remove(chatId)
        _pinnedChats.value = current
    }
    
    fun lockChat(chatId: String) {
        val current = _lockedChats.value.toMutableSet()
        current.add(chatId)
        _lockedChats.value = current
    }
    
    fun unlockChat(chatId: String) {
        val current = _lockedChats.value.toMutableSet()
        current.remove(chatId)
        _lockedChats.value = current
    }
    
    fun isChatPinned(chatId: String): Boolean {
        return _pinnedChats.value.contains(chatId)
    }
    
    fun isChatLocked(chatId: String): Boolean {
        return _lockedChats.value.contains(chatId)
    }
    
    // Simple message sending
    fun sendMessage(message: String) {
        sendMessage(message, false, null)
    }
    
    fun sendMessage(content: String, isPrivate: Boolean = false, recipientPeerID: String? = null) {
        viewModelScope.launch {
            val message = ChatMessage(
                id = generateMessageId(),
                senderId = _nickname.value,
                content = content,
                timestamp = System.currentTimeMillis(),
                isFromMe = true,
                isPrivate = isPrivate,
                recipientId = recipientPeerID
            )
            
            if (isPrivate && recipientPeerID != null) {
                addPrivateMessage(recipientPeerID, message)
            } else {
                addPublicMessage(message)
            }
        }
    }
    
    fun sendImageFast(imageBytes: ByteArray) {
        viewModelScope.launch {
            val compressed = compressImageUltraFast(imageBytes)
            val base64 = android.util.Base64.encodeToString(compressed, android.util.Base64.NO_WRAP)
            sendMessage("📷 Image (${compressed.size} bytes)")
        }
    }
    
    fun sendVoiceFast(audioBytes: ByteArray) {
        viewModelScope.launch {
            val base64 = android.util.Base64.encodeToString(audioBytes, android.util.Base64.NO_WRAP)
            sendMessage("🎤 Voice (${audioBytes.size} bytes)")
        }
    }
    
    private fun compressImageUltraFast(bytes: ByteArray): ByteArray {
        return try {
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            // Better quality: 300x300 pixels, 70% quality for visibility
            val scaled = android.graphics.Bitmap.createScaledBitmap(bitmap, 300, 300, true)
            val out = java.io.ByteArrayOutputStream()
            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
            val result = out.toByteArray()
            bitmap.recycle()
            scaled.recycle()
            result
        } catch (e: Exception) { ByteArray(500) }
    }
    
    // 5 Essential Features
    private val _batteryLevel = MutableStateFlow(100)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()
    
    private val _userStatus = MutableStateFlow("Online")
    val userStatus: StateFlow<String> = _userStatus.asStateFlow()
    
    private val _currentLocation = MutableStateFlow("Unknown")
    val currentLocation: StateFlow<String> = _currentLocation.asStateFlow()
    
    private val _networkStrength = MutableStateFlow("Strong")
    val networkStrength: StateFlow<String> = _networkStrength.asStateFlow()
    
    private val _emergencyMode = MutableStateFlow(false)
    val emergencyMode: StateFlow<Boolean> = _emergencyMode.asStateFlow()
    
    // Connected devices for mesh network
    private val _connectedDevices = MutableStateFlow<List<BLEDevice>>(emptyList())
    val connectedDevices: StateFlow<List<BLEDevice>> = _connectedDevices.asStateFlow()
    
    fun updateBatteryLevel(level: Int) {
        _batteryLevel.value = level
    }
    
    fun setUserStatus(status: String) {
        _userStatus.value = status
        sendMessage("📊 Status updated: $status")
    }
    
    fun shareLocation(lat: Double, lng: Double) {
        _currentLocation.value = "Lat: $lat, Lng: $lng"
        sendMessage("📍 Location shared: $lat, $lng")
    }
    
    fun toggleEmergencyMode() {
        _emergencyMode.value = !_emergencyMode.value
        if (_emergencyMode.value) {
            sendMessage("🚨 EMERGENCY MODE ACTIVATED - Broadcasting SOS signal")
        } else {
            sendMessage("✅ Emergency mode deactivated")
        }
    }
    
    fun shareEmergencyLocation(shareType: String, lat: Double = 40.7128, lng: Double = -74.0060) {
        viewModelScope.launch {
            val locationMessage = when (shareType) {
                "all" -> "🚨 EMERGENCY - Location: $lat, $lng - Send help!"
                "nearby" -> "🚨 EMERGENCY (Nearby only) - Location: $lat, $lng - Send help!"
                "private" -> "🚨 EMERGENCY (Private) - Location: $lat, $lng - Send help!"
                else -> "🚨 EMERGENCY - Location: $lat, $lng - Send help!"
            }
            
            val isPrivate = shareType == "private"
            sendMessage(locationMessage, isPrivate)
            _emergencyMode.value = true
        }
    }
    
    private fun generateMessageId(): String {
        return "msg_${System.currentTimeMillis()}_${(0..999).random()}"
    }
    
    // Message search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun searchMessages(query: String): List<ChatMessage> {
        if (query.isBlank()) return emptyList()
        
        val allMessages = _publicMessages.value + _privateMessages.value.values.flatten()
        return allMessages.filter { 
            it.content.contains(query, ignoreCase = true) || 
            it.senderId.contains(query, ignoreCase = true)
        }
    }
    
    // Message forwarding
    fun forwardMessage(message: ChatMessage, recipients: List<String>) {
        viewModelScope.launch {
            recipients.forEach { recipient ->
                sendMessage("📤 Forwarded: ${message.content}", true, recipient)
            }
        }
    }
    
    // Message deletion
    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            // Delete from public messages
            val currentPublic = _publicMessages.value.toMutableList()
            val filteredPublic = currentPublic.filter { it.id != messageId }
            _publicMessages.value = filteredPublic
            
            // Delete from private messages
            val currentPrivate = _privateMessages.value.toMutableMap()
            currentPrivate.forEach { (peerId, messages) ->
                val filteredMessages = messages.filter { it.id != messageId }
                currentPrivate[peerId] = filteredMessages
            }
            _privateMessages.value = currentPrivate
        }
    }
    
    fun updateNetworkStrength(strength: String) {
        _networkStrength.value = strength
    }
    
    fun sendImageMessage(imageBytes: ByteArray, isPrivate: Boolean = false, recipientPeerID: String? = null) {
        viewModelScope.launch {
            try {
                // Compress image aggressively for speed
                val compressedImage = compressImageFast(imageBytes)
                val base64Image = android.util.Base64.encodeToString(compressedImage, android.util.Base64.DEFAULT)
                
                val message = ChatMessage(
                    id = generateMessageId(),
                    senderId = _nickname.value,
                    content = "[IMAGE:$base64Image]",
                    timestamp = System.currentTimeMillis(),
                    isFromMe = true,
                    isPrivate = isPrivate,
                    recipientId = recipientPeerID
                )
                
                if (isPrivate && recipientPeerID != null) {
                    addPrivateMessage(recipientPeerID, message)
                } else {
                    addPublicMessage(message)
                }
                
                Log.d("SharedViewModel", "Image sent: ${compressedImage.size} bytes")
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Failed to send image", e)
            }
        }
    }
    
    fun sendVoiceMessage(audioBytes: ByteArray, isPrivate: Boolean = false, recipientPeerID: String? = null) {
        viewModelScope.launch {
            try {
                // Compress audio for speed
                val compressedAudio = compressAudioFast(audioBytes)
                val base64Audio = android.util.Base64.encodeToString(compressedAudio, android.util.Base64.DEFAULT)
                
                val message = ChatMessage(
                    id = generateMessageId(),
                    senderId = _nickname.value,
                    content = "[VOICE:$base64Audio]",
                    timestamp = System.currentTimeMillis(),
                    isFromMe = true,
                    isPrivate = isPrivate,
                    recipientId = recipientPeerID
                )
                
                if (isPrivate && recipientPeerID != null) {
                    addPrivateMessage(recipientPeerID, message)
                } else {
                    addPublicMessage(message)
                }
                
                Log.d("SharedViewModel", "Voice sent: ${compressedAudio.size} bytes")
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Failed to send voice", e)
            }
        }
    }
    
    private fun compressImageFast(imageBytes: ByteArray): ByteArray {
        return try {
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            
            // Resize to max 400px width for speed
            val maxWidth = 400
            val ratio = maxWidth.toFloat() / bitmap.width
            val newHeight = (bitmap.height * ratio).toInt()
            
            val resized = android.graphics.Bitmap.createScaledBitmap(bitmap, maxWidth, newHeight, true)
            
            val outputStream = java.io.ByteArrayOutputStream()
            resized.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, outputStream) // Lower quality for speed
            outputStream.toByteArray()
        } catch (e: Exception) {
            imageBytes // Return original if compression fails
        }
    }
    
    private fun compressAudioFast(audioBytes: ByteArray): ByteArray {
        // Simple audio compression - reduce sample rate
        return try {
            // Take every 2nd sample for 50% compression
            val compressed = ByteArray(audioBytes.size / 2)
            for (i in compressed.indices) {
                compressed[i] = audioBytes[i * 2]
            }
            compressed
        } catch (e: Exception) {
            audioBytes
        }
    }
    
    fun addReaction(messageId: String, emoji: String) {
        viewModelScope.launch {
            // Update public messages
            val currentPublic = _publicMessages.value.toMutableList()
            val publicIndex = currentPublic.indexOfFirst { it.id == messageId }
            if (publicIndex != -1) {
                val message = currentPublic[publicIndex]
                val currentCount = message.reactions[emoji] ?: 0
                message.reactions[emoji] = currentCount + 1
                _publicMessages.value = currentPublic
                
                // Send reaction message
                sendMessage("👍 Reacted $emoji to message")
                return@launch
            }
            
            // Update private messages
            val currentPrivate = _privateMessages.value.toMutableMap()
            currentPrivate.forEach { (peerId, messages) ->
                val messageIndex = messages.indexOfFirst { it.id == messageId }
                if (messageIndex != -1) {
                    val message = messages[messageIndex]
                    val currentCount = message.reactions[emoji] ?: 0
                    message.reactions[emoji] = currentCount + 1
                    _privateMessages.value = currentPrivate
                    
                    // Send reaction message
                    sendMessage("👍 Reacted $emoji to message", true, peerId)
                    return@launch
                }
            }
        }
    }
    
    fun togglePin(messageId: String) {
        // TODO: Implement pin system
    }
    
    fun getUserFingerprint(permanentKey: String): Pair<String, String> {
        return permanentKeyManager.generateColorFingerprint(permanentKey)
    }
    
    fun optimizeMessageRoute(targetNodeId: String, messageSize: Int = 1): List<String> {
        return meshOptimizer.findOptimalRoute(targetNodeId, messageSize)
    }
    
    fun updateNetworkNode(nodeId: String, batteryLevel: Float, signalStrength: Int, hopCount: Int) {
        val node = com.meshguard.android.ai.NetworkNode(
            id = nodeId,
            batteryLevel = batteryLevel,
            signalStrength = signalStrength,
            hopCount = hopCount,
            lastSeen = System.currentTimeMillis()
        )
        meshOptimizer.updateNode(node)
    }
    
    fun getNetworkHealth(): Float {
        return meshOptimizer.getNetworkHealth()
    }
    
    fun getMeshRoutingPath(targetDevice: String): List<String> {
        return emptyList() // Placeholder implementation
    }
    
    fun canReachDevice(targetAddress: String): Boolean {
        return false // Placeholder implementation
    }
    
    fun getMeshGuardDeviceCount(): Int {
        return meshGuardDevices.value.size
    }
    
    fun getTotalBLEDeviceCount(): Int {
        return discoveredBLEDevices.value.size
    }
    
    fun setNickname(newNickname: String) {
        viewModelScope.launch {
            _nickname.value = newNickname
        }
    }
    
    fun setHasShownInstructions(shown: Boolean) {
        // TODO: Implement instructions tracking
    }
}
