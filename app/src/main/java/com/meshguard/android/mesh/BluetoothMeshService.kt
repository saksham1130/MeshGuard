package com.meshguard.android.mesh

import android.app.Application
import android.util.Log
import com.meshguard.android.BROADCAST_PEER_ID
import com.meshguard.android.crypto.NoiseEncryptionService
import com.meshguard.android.data.AppDatabase
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.protocol.RoutedPacket
import com.meshguard.android.ui.MeshDelegateHandler
import com.meshguard.android.ui.NotificationManager
import com.meshguard.android.util.DeviceIDManager
import kotlinx.coroutines.CoroutineScope

class BluetoothMeshService(
    application: Application,
    @Suppress("UNUSED_PARAMETER") _notificationManager: NotificationManager,
    private val peerManager: com.meshguard.android.data.PeerManager,
    private val deviceIdManager: DeviceIDManager,
    private val encryptionService: NoiseEncryptionService,
    private val appDatabase: AppDatabase,
    private val coroutineScope: CoroutineScope
) {

    // Properties
    @Suppress("UnnecessaryVariable")
    var myPeerId: String // Changed from lateinit var to var, removed custom setter

    val messageHandler: MessageHandler
    private lateinit var packetProcessor: PacketProcessor

    private val broadcaster: BluetoothPacketBroadcaster = BluetoothPacketBroadcaster(application.applicationContext)
    private lateinit var packetRelayManager: PacketRelayManager

    companion object {
        private const val TAG = "BluetoothMeshService"
    }

    init {
        myPeerId = deviceIdManager.getDeviceID()
        messageHandler = MessageHandler(
            application.applicationContext,
            encryptionService,
            appDatabase.messageDao(),
            appDatabase.peerDao(),
            coroutineScope,
            myPeerId
        )
        packetRelayManager = PacketRelayManager(
            application.applicationContext,
            broadcaster,
            peerManager,
            messageHandler,
            myPeerId,
            packetProcessor // Will be set via setPacketProcessor later
        )

        packetProcessor = PacketProcessor(
            context = application.applicationContext,
            messageDao = appDatabase.messageDao(),
            peerDao = appDatabase.peerDao(),
            noiseSessionManager = com.meshguard.android.MeshGuardApplication.getInstance().noiseSessionManager,
            secureIdentityStateManager = com.meshguard.android.MeshGuardApplication.getInstance().secureIdentityStateManager,
            fragmentManager = com.meshguard.android.MeshGuardApplication.getInstance().fragmentManager,
            messageHandler = messageHandler,
            peerFingerprintManager = com.meshguard.android.MeshGuardApplication.getInstance().peerFingerprintManager,
            packetRelayer = packetRelayManager
        )
        packetRelayManager.setPacketProcessor(packetProcessor)
        messageHandler.packetSender = packetRelayManager
    }

    @Suppress("UNUSED_PARAMETER")
    fun setDelegate(_delegate: MeshDelegateHandler) {
        // Stub
    }

    fun setIdentityVerificationListener(listener: IdentityVerificationListener) {
        messageHandler.identityVerificationListener = listener
    }

    fun start() {
        Log.d(TAG, "Starting BluetoothMeshService")
        packetRelayManager.start() // Start scanning
    }

    fun stop() {
        Log.d(TAG, "Stopping BluetoothMeshService")
        broadcaster.stopScanning()
        broadcaster.stopBroadcasting()
    }

    fun getPeerNicknames(): Map<String, String> {
        return peerManager.getPeerNicknames()
    }

    @Suppress("UNUSED_PARAMETER")
    fun sendPrivateMessage(content: String, peerID: String, _recipientNickname: String, _messageId: String) {
        Log.d(TAG, "Sending private message to $peerID: $content (temporarily disabled)")
        // Temporarily disabled due to encryption issues
    }

    @Suppress("UNUSED_PARAMETER")
    fun sendChannelMessage(payload: Any, _channel: String) {
        // TODO: Implement channel-specific encryption and routing
        Log.w(TAG, "sendChannelMessage not yet fully implemented.")
        sendPublicMessage(payload) // For now, treat channel messages as public
    }

    fun sendPublicMessage(payload: Any) {
        Log.d(TAG, "Sending public message: $payload")
        try {
            // Assuming payload is a ChatMessage for now
            val chatMessage = payload as? ChatMessage ?: run {
                Log.e(TAG, "Public message payload is not a ChatMessage.")
                return
            }
            val meshGuardMessage = MeshGuardMessage(
                id = chatMessage.id,
                sender = chatMessage.senderId,
                content = chatMessage.content,
                timestamp = java.util.Date(chatMessage.timestamp),
                isRelay = false,
                isPrivate = false,
                senderPeerID = chatMessage.senderId
            )
            val routedPacket = RoutedPacket(
                packet = meshGuardMessage,
                sourcePeerID = myPeerId,
                destinationPeerID = null, // Public message
                isPrivate = false
                
            )
            packetRelayManager.sendPacket(routedPacket, BROADCAST_PEER_ID)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending public message: ${e.message}")
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun getPeerRSSI(_peerID: String): Int {
        // Stub: Return a default value for now
        return -60
    }

    fun sendReadReceipt(_messageId: String, _peerID: String, _myNickname: String) {
        // Stub
    }

    fun hasEstablishedSession(_peerID: String): Boolean {
        return false // Temporarily disabled
    }

    fun initiateHandshake(_peerID: String) {
        // This method is called by PrivateChatManager to initiate a handshake.
        // We need to get the recipient's public key to pass to encryptionService.initiateHandshake.
        // For now, we'll use a dummy public key or retrieve it from a known source.
        // In a real scenario, this would come from a NoiseIdentityAnnouncement from the peer.
        // Temporarily disabled due to encryption issues
        Log.w(TAG, "Initiate handshake is temporarily disabled.")
    }

    fun sendIdentityAnnouncement() {
        Log.d(TAG, "Sending Tink Identity Announcement (temporarily disabled).")
        // Temporarily disabled due to encryption issues
    }

    fun shutdown() {
        // Stub
    }
}