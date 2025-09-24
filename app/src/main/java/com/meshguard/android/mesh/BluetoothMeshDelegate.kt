package com.meshguard.android.mesh

import com.meshguard.android.model.DeliveryAck
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.ReadReceipt

interface BluetoothMeshDelegate {
    fun didReceiveMessage(message: ChatMessage)
    fun didConnectToPeer(peerID: String)
    fun didDisconnectFromPeer(peerID: String)
    fun didUpdatePeerList(peers: List<String>)
    fun didReceiveChannelLeave(channel: String, fromPeer: String)
    fun didReceiveDeliveryAck(ack: DeliveryAck)
    fun didReceiveReadReceipt(receipt: ReadReceipt)
    fun decryptChannelMessage(encryptedContent: ByteArray, channel: String): String?
    fun getNickname(): String?
    fun isFavorite(peerID: String): Boolean
    fun initiateNoiseHandshake(peerID: String)
}