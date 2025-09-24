package com.meshguard.android.ui

import com.meshguard.android.mesh.BluetoothMeshDelegate
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.DeliveryAck
import com.meshguard.android.model.ReadReceipt
import com.meshguard.android.ui.viewmodel.SharedViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MeshDelegateHandler(
    private val sharedViewModel: SharedViewModel,
    private val coroutineScope: CoroutineScope
) : BluetoothMeshDelegate {

    override fun didReceiveMessage(message: ChatMessage) {
        coroutineScope.launch {
            sharedViewModel.handleReceivedMessage(message)
        }
    }

    override fun didConnectToPeer(peerID: String) {
        coroutineScope.launch {
            val message = ChatMessage(
                senderId = "system",
                content = "$peerID connected",
                timestamp = java.util.Date().time
            )
            sharedViewModel.addLocalMessage(message)
        }
    }

    override fun didDisconnectFromPeer(peerID: String) {
        coroutineScope.launch {
            val message = ChatMessage(
                senderId = "system",
                content = "$peerID disconnected",
                timestamp = java.util.Date().time
            )
            sharedViewModel.addLocalMessage(message)
        }
    }

    override fun didUpdatePeerList(peers: List<String>) {
        // This is handled by the SharedViewModel now
    }

    override fun didReceiveChannelLeave(channel: String, fromPeer: String) {
        // Not supported anymore
    }

    override fun didReceiveDeliveryAck(ack: DeliveryAck) {
        coroutineScope.launch {
            sharedViewModel.updateMessageStatus(ack.originalMessageID, true)
        }
    }

    override fun didReceiveReadReceipt(receipt: ReadReceipt) {
        coroutineScope.launch {
            sharedViewModel.markMessageAsRead(receipt.originalMessageID)
        }
    }

    override fun decryptChannelMessage(encryptedContent: ByteArray, channel: String): String? {
        // Not supported anymore
        return null
    }

    override fun getNickname(): String? {
        return sharedViewModel.nickname.value
    }

    override fun isFavorite(peerID: String): Boolean {
        // Not supported anymore
        return false
    }

    override fun initiateNoiseHandshake(peerID: String) {
        // Not needed anymore
    }
}