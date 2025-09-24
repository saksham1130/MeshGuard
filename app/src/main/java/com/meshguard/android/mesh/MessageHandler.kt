package com.meshguard.android.mesh

import android.Manifest
import android.content.pm.PackageManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.meshguard.android.R

import android.util.Log
import com.meshguard.android.crypto.NoiseEncryptionService
import com.meshguard.android.data.Message
import com.meshguard.android.data.MessageDao
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.DeliveryAck
import com.meshguard.android.model.DeliveryStatus
import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.model.ReadReceipt
import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.protocol.BinaryProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Date

interface IdentityVerificationListener {
    fun onIdentityConfirmed(peerID: String)
    fun onIdentityMismatch(peerID: String, expectedFingerprint: String?, receivedFingerprint: String?)
}



class MessageHandler(
    private val context: Context,
    private val encryptionService: NoiseEncryptionService,
    private val messageDao: MessageDao,
    private val peerDao: com.meshguard.android.data.PeerDao,
    private val coroutineScope: CoroutineScope,
    var myPeerID: String
) {

    lateinit var packetSender: PacketSender

    var identityVerificationListener: IdentityVerificationListener? = null

    companion object {
        private const val TAG = "MessageHandler"
        private const val CHANNEL_ID = "MESHGUARD_MESSAGES"
    }

    fun handleMessage(packet: AbstractMeshGuardPacket, sourcePeerID: String, isPrivate: Boolean) {
        Log.d(TAG, "Handling incoming packet from $sourcePeerID. Packet type: ${packet::class.simpleName}")

        when (packet) {
            is ChatMessage -> handleChatMessage(packet, sourcePeerID, isPrivate)
            is DeliveryAck -> handleDeliveryAck(packet)
            is ReadReceipt -> handleReadReceipt(packet)
            is MeshGuardMessage -> handleEncryptedMessage(packet, sourcePeerID)
            else -> Log.w(TAG, "Unknown packet type received: ${packet::class.simpleName}")
        }
    }

    private fun handleChatMessage(chatMessage: ChatMessage, sourcePeerID: String, isPrivate: Boolean) {
        Log.d(TAG, "Received public message from ${chatMessage.senderId}: ${chatMessage.content}")
        coroutineScope.launch {
            // 1. Save the message to the database
            val dbMessage = Message(
                id = chatMessage.id,
                text = chatMessage.content,
                timestamp = chatMessage.timestamp,
                senderPeerId = chatMessage.senderId,
                receiverPeerId = myPeerID, // This device is the receiver
                isPrivate = isPrivate,
                deliveryStatus = DeliveryStatus.DELIVERED.name // It's delivered to us
            )
            messageDao.insert(dbMessage)
            Log.d(TAG, "Saved incoming message ${chatMessage.id} to database.")

            // 2. Save the sender as a peer
            val peer = com.meshguard.android.data.Peer(id = sourcePeerID, name = chatMessage.senderId)
            peerDao.insert(peer)
            Log.d(TAG, "Saved peer ${peer.id} (${peer.name}) to database.")

            // 3. Show a notification
            showNotification(chatMessage)

            // 4. Send a DeliveryAck back to the sender
            val ack = DeliveryAck(
                messageId = chatMessage.id,
                originalMessageID = chatMessage.id,
                recipientNickname = myPeerID, // Using peer ID as nickname for now
                timestamp = Date()
            )
            packetSender.sendPacket(ack, sourcePeerID)
            Log.d(TAG, "Sent DeliveryAck for message ${chatMessage.id} to $sourcePeerID")
        }
    }

    private fun showNotification(chatMessage: ChatMessage) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("New Message from ${chatMessage.senderId}")
            .setContentText(chatMessage.content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(context)) {
            // Check for POST_NOTIFICATIONS permission for Android 13 (API 33) and above
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "POST_NOTIFICATIONS permission not granted.")
                return
            }
            notify(chatMessage.id.hashCode(), builder.build())
        }
    }

    private fun handleDeliveryAck(ack: DeliveryAck) {
        Log.d(TAG, "Received DeliveryAck for message ${ack.originalMessageID}")
        coroutineScope.launch {
            val originalMessage = messageDao.getMessageById(ack.originalMessageID)
            if (originalMessage != null) {
                // Update status only if it's not already READ
                if (originalMessage.deliveryStatus != DeliveryStatus.READ.name) {
                    originalMessage.copy(deliveryStatus = DeliveryStatus.DELIVERED.name).also {
                        messageDao.update(it)
                        Log.d(TAG, "Updated message ${ack.originalMessageID} status to DELIVERED")
                    }
                }
            } else {
                Log.w(TAG, "Received DeliveryAck for an unknown message ID: ${ack.originalMessageID}")
            }
        }
    }

    private fun handleReadReceipt(receipt: ReadReceipt) {
        Log.d(TAG, "Received ReadReceipt for message ${receipt.originalMessageID}")
        coroutineScope.launch {
            val originalMessage = messageDao.getMessageById(receipt.originalMessageID)
            if (originalMessage != null) {
                originalMessage.copy(deliveryStatus = DeliveryStatus.READ.name).also {
                    messageDao.update(it)
                    Log.d(TAG, "Updated message ${receipt.originalMessageID} status to READ")
                }
            } else {
                Log.w(TAG, "Received ReadReceipt for an unknown message ID: ${receipt.originalMessageID}")
            }
        }
    }

    private fun handleEncryptedMessage(meshGuardMessage: MeshGuardMessage, sourcePeerID: String) {
        if (meshGuardMessage.isEncrypted && meshGuardMessage.encryptedContent != null) {
            try {
                val decryptedBytes = encryptionService.decrypt(meshGuardMessage.encryptedContent, sourcePeerID)
                if (decryptedBytes != null) {
                    val decryptedPacket = BinaryProtocol.decodeMeshGuardPacket(decryptedBytes) ?: run {
                        Log.e(TAG, "Failed to decode decrypted private message.")
                        return
                    }
                    Log.d(TAG, "Decrypted private message from $sourcePeerID. Type: ${decryptedPacket::class.simpleName}")
                    // After decrypting, handle the inner packet
                    handleMessage(decryptedPacket, sourcePeerID, true)
                } else {
                    Log.e(TAG, "Failed to decrypt private message from $sourcePeerID.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error decrypting private message: ${e.message}")
            }
        } else {
            Log.w(TAG, "Private message from $sourcePeerID is not marked as encrypted or has no encrypted content.")
        }
    }
}
