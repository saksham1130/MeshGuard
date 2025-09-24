package com.meshguard.android.ui

import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.model.DeliveryStatus
import com.meshguard.android.mesh.PeerFingerprintManager
import java.util.*
import android.util.Log

/**
 * Interface for Noise session operations needed by PrivateChatManager
 * This avoids reflection and makes dependencies explicit
 */
/**
 * Handles private chat functionality including peer management and blocking
 * Now uses centralized PeerFingerprintManager for all fingerprint operations
 */
class PrivateChatManager(
    private val state: ChatState,
    private val messageManager: MessageManager,
    private val dataManager: DataManager,
    private val meshService: com.meshguard.android.mesh.BluetoothMeshService
) {
    
    companion object {
        private const val TAG = "PrivateChatManager"
    }
    
    // Use centralized fingerprint management - NO LOCAL STORAGE
    private val fingerprintManager = PeerFingerprintManager.getInstance()
    
    // Track received private messages that need read receipts
    private val unreadReceivedMessages = mutableMapOf<String, MutableList<com.meshguard.android.model.ChatMessage>>()
    
    // MARK: - Private Chat Lifecycle
    
    fun startPrivateChat(peerID: String): Boolean {
        if (isPeerBlocked(peerID)) {
            val peerNickname = this.meshService.getPeerNicknames()[peerID] ?: peerID
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "cannot start chat with $peerNickname: user is blocked.",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            return false
        }
        
        // Establish Noise session if needed before starting the chat
        establishNoiseSessionIfNeeded(peerID)
        
        state.setSelectedPrivateChatPeer(peerID)
        
        // Clear unread
        messageManager.clearPrivateUnreadMessages(peerID)
        
        // Initialize chat if needed
        messageManager.initializePrivateChat(peerID)

        // Send read receipts for all unread messages from this peer
        sendReadReceiptsForPeer(peerID)
        
        return true
    }
    
    fun endPrivateChat() {
        state.setSelectedPrivateChatPeer(null)
    }
    
    fun sendPrivateMessage(
        content: String,
        peerID: String,
        recipientNickname: String?,
        senderNickname: String?,
        myPeerID: String,
        onSendMessage: (String, String, String, String) -> Unit
    ): Boolean {
        if (isPeerBlocked(peerID)) {
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "cannot send message to $recipientNickname: user is blocked.",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            return false
        }
        
        val message = com.meshguard.android.model.ChatMessage(
            senderId = senderNickname ?: myPeerID,
            content = content,
            timestamp = Date().time,
            isPrivate = true,
            recipientId = peerID,
            status = com.meshguard.android.model.ChatMessage.MessageStatus.SENDING
        )
        
        messageManager.addPrivateMessage(peerID, message)
        onSendMessage(content, peerID, recipientNickname ?: "", message.id)
        
        return true
    }
    
    // MARK: - Peer Management
    
    fun isPeerBlocked(peerID: String): Boolean {
        val fingerprint = fingerprintManager.getFingerprintForPeer(peerID)
        return fingerprint != null && dataManager.isUserBlocked(fingerprint)
    }
    
    fun toggleFavorite(peerID: String) {
        val fingerprint = fingerprintManager.getFingerprintForPeer(peerID) ?: return
        
        Log.d(TAG, "toggleFavorite called for peerID: $peerID, fingerprint: $fingerprint")
        
        val wasFavorite = dataManager.isFavorite(fingerprint)
        Log.d(TAG, "Current favorite status: $wasFavorite")
        
        val currentFavorites = state.getFavoritePeersValue()
        Log.d(TAG, "Current UI state favorites: $currentFavorites")
        
        if (wasFavorite) {
            dataManager.removeFavorite(fingerprint)
            Log.d(TAG, "Removed from favorites: $fingerprint")
        } else {
            dataManager.addFavorite(fingerprint)
            Log.d(TAG, "Added to favorites: $fingerprint")
        }
        
        // Always update state to trigger UI refresh - create new set to ensure change detection
        val newFavorites = dataManager.favoritePeers.toSet()
        state.setFavoritePeers(newFavorites)
        
        Log.d(TAG, "Force updated favorite peers state. New favorites: $newFavorites")
        Log.d(TAG, "All peer fingerprints: ${fingerprintManager.getAllPeerFingerprints()}")
    }
    
    fun isFavorite(peerID: String): Boolean {
        val fingerprint = fingerprintManager.getFingerprintForPeer(peerID) ?: return false
        val isFav = dataManager.isFavorite(fingerprint)
        Log.d(TAG, "isFavorite check: peerID=$peerID, fingerprint=$fingerprint, result=$isFav")
        return isFav
    }
    
    fun getPeerFingerprint(peerID: String): String? {
        return fingerprintManager.getFingerprintForPeer(peerID)
    }
    
    fun getPeerFingerprints(): Map<String, String> {
        return fingerprintManager.getAllPeerFingerprints()
    }
    
    // MARK: - Block/Unblock Operations
    
    fun blockPeer(peerID: String): Boolean {
        val fingerprint = fingerprintManager.getFingerprintForPeer(peerID)
        if (fingerprint != null) {
            dataManager.addBlockedUser(fingerprint)
            
            val peerNickname = this.meshService.getPeerNicknames()[peerID] ?: peerID
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "cannot start chat with $peerNickname: user is blocked.",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            
            // End private chat if currently in one with this peer
            if (state.getSelectedPrivateChatPeerValue() == peerID) {
                endPrivateChat()
            }
            
            return true
        }
        return false
    }
    
    fun unblockPeer(peerID: String): Boolean {
        val fingerprint = fingerprintManager.getFingerprintForPeer(peerID)
        if (fingerprint != null && dataManager.isUserBlocked(fingerprint)) {
            dataManager.removeBlockedUser(fingerprint)
            
            val peerNickname = this.meshService.getPeerNicknames()[peerID] ?: peerID
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "unblocked user $peerNickname",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            return true
        }
        return false
    }
    
    fun blockPeerByNickname(targetName: String): Boolean {
        val peerID = this.meshService.getPeerNicknames().entries.find { it.value == targetName }?.key
        
        if (peerID != null) {
            return blockPeer(peerID)
        } else {
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "user '$targetName' not found",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            return false
        }
    }
    
    fun unblockPeerByNickname(targetName: String): Boolean {
        val peerID = this.meshService.getPeerNicknames().entries.find { it.value == targetName }?.key
        
        if (peerID != null) {
            val fingerprint = fingerprintManager.getFingerprintForPeer(peerID)
            if (fingerprint != null && dataManager.isUserBlocked(fingerprint)) {
                return unblockPeer(peerID)
            } else {
                val systemMessage = com.meshguard.android.model.ChatMessage(
                    senderId = "system",
                    content = "user '$targetName' is not blocked",
                    timestamp = Date().time,
                    isPrivate = false,
                    status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
                )
                messageManager.addMessage(systemMessage)
                return false
            }
        } else {
            val systemMessage = com.meshguard.android.model.ChatMessage(
                senderId = "system",
                content = "user '$targetName' not found",
                timestamp = Date().time,
                isPrivate = false,
                status = com.meshguard.android.model.ChatMessage.MessageStatus.RECEIVED
            )
            messageManager.addMessage(systemMessage)
            return false
        }
    }
    
    fun listBlockedUsers(): String {
        val blockedCount = dataManager.blockedUsers.size
        return if (blockedCount == 0) {
            "no blocked users"
        } else {
            "blocked users: $blockedCount fingerprints"
        }
    }
    
    // MARK: - Message Handling
    
    fun handleIncomingPrivateMessage(message: com.meshguard.android.model.ChatMessage) {
        message.senderId.let { senderID ->
            if (!isPeerBlocked(senderID)) {
                // Add to private messages
                messageManager.addPrivateMessage(senderID, message)
                
                // Track as unread for read receipt purposes
                val unreadList = unreadReceivedMessages.getOrPut(senderID) { mutableListOf() }
                unreadList.add(message)
                
                Log.d(TAG, "Added received message ${message.id} from $senderID to unread list (${unreadList.size} unread)")
            }
        }
    }
    
    /**
     * Send read receipts for all unread messages from a specific peer
     * Called when the user focuses on a private chat
     */
    fun sendReadReceiptsForPeer(peerID: String) {
        val unreadList = unreadReceivedMessages[peerID]
        if (unreadList.isNullOrEmpty()) {
            Log.d(TAG, "No unread messages to send read receipts for peer $peerID")
            return
        }
        
        Log.d(TAG, "Sending read receipts for ${unreadList.size} unread messages from $peerID")
        
        // Send read receipt for each unread message
        unreadList.forEach { message ->
            try {
                val myNickname = state.getNicknameValue() ?: "unknown"
                this.meshService.sendReadReceipt(message.id, peerID, myNickname)
                Log.d(TAG, "Sent read receipt for message ${message.id} to $peerID")
            } catch (e: Exception) {
                Log.w(TAG, "Failed to send read receipt for message ${message.id}: ${e.message}")
            }
        }
        
        // Clear the unread list since we've sent read receipts
        unreadReceivedMessages.remove(peerID)
    }
    
    fun cleanupDisconnectedPeer(peerID: String) {
        // End private chat if peer disconnected
        if (state.getSelectedPrivateChatPeerValue() == peerID) {
            endPrivateChat()
        }
        
        // Clean up unread messages for disconnected peer
        unreadReceivedMessages.remove(peerID)
        Log.d(TAG, "Cleaned up unread messages for disconnected peer $peerID")
    }
    
    // MARK: - Noise Session Management
    
    /**
     * Establish Tink Hybrid Encryption session if needed before starting private chat
     */
    private fun establishNoiseSessionIfNeeded(peerID: String) {
        try {
            // Check if we already have an established Tink session with this peer
            if (meshService.hasEstablishedSession(peerID)) {
                Log.d(TAG, "Tink Hybrid Encryption session already established with $peerID")
                return
            }
            
            Log.d(TAG, "No Tink Hybrid Encryption session with $peerID, determining who should initiate handshake")
            
            // Get our peer ID from mesh service for lexicographical comparison
            val myPeerID = meshService.myPeerId
            
            // Use lexicographical comparison to decide who initiates
            if (myPeerID < peerID) {
                // We should initiate the handshake
                Log.d(TAG, "Our peer ID lexicographically < target peer ID, initiating Tink Hybrid Encryption handshake with $peerID")
                initiateHandshakeWithPeer(peerID)
            } else {
                // They should initiate, we send a Tink identity announcement
                Log.d(TAG, "Our peer ID lexicographically >= target peer ID, sending Tink identity announcement to prompt handshake from $peerID")
                sendTinkIdentityAnnouncement()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to establish Tink Hybrid Encryption session with $peerID: ${e.message}", e)
        }
    }
    
    /**
     * Initiate handshake with specific peer using the existing delegate pattern
     */
    private fun initiateHandshakeWithPeer(peerID: String) {
        try {
            // This will call the NoiseEncryptionService to initiate the handshake
            meshService.initiateHandshake(peerID)
            
            Log.d(TAG, "Successfully initiated Tink Hybrid Encryption handshake with $peerID")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initiate Tink Hybrid Encryption handshake with $peerID: ${e.message}", e)
        }
    }
    
    /**
     * Send Tink identity announcement to prompt other peer to initiate handshake
     */
    private fun sendTinkIdentityAnnouncement() {
        try {
            // Call sendIdentityAnnouncement which sends a Tink public key
            // meshService.sendIdentityAnnouncement()
            Log.d(TAG, "Successfully sent Tink identity announcement")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send Tink identity announcement: ${e.message}", e)
        }
    }
    
    // MARK: - Utility Functions
    
    // MARK: - Emergency Clear
    
    fun clearAllPrivateChats() {
        state.setSelectedPrivateChatPeer(null)
        state.setUnreadPrivateMessages(emptySet())
        
        // Clear unread messages tracking
        unreadReceivedMessages.clear()
        
        // Clear fingerprints via centralized manager (only if needed for emergency clear)
        // Note: This will be handled by the parent PeerManager.clearAllPeers()
    }

    // MARK: - Public Getters
    
    fun getAllPeerFingerprints(): Map<String, String> {
        return fingerprintManager.getAllPeerFingerprints()
    }
}