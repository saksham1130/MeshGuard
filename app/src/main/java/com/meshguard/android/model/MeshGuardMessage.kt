package com.meshguard.android.model

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.util.BinaryDataBuilder
import com.meshguard.android.util.BinaryDataReader
import com.meshguard.android.util.hexEncodedString
import com.meshguard.android.util.readData
import com.meshguard.android.util.readDate
import com.meshguard.android.util.readString
import com.meshguard.android.util.readUInt8
import com.meshguard.android.util.readUUID
import java.util.Date
import java.util.UUID

data class MeshGuardMessage(
    val id: String = UUID.randomUUID().toString(),
    override val messageId: String = UUID.randomUUID().toString(), // Added messageId
    override val ttl: Int = 5, // Added TTL with a default of 5
    val sender: String,
    val content: String,
    val timestamp: Date,
    val isRelay: Boolean,
    val isPrivate: Boolean = false,
    val recipientNickname: String? = null,
    val senderPeerID: String,
    val senderDeviceId: String? = null,
    val recipientDeviceId: String? = null,
    val mentions: List<String>? = null,
    val channel: String? = null,
    val encryptedContent: ByteArray? = null,
    val isEncrypted: Boolean = false
) : AbstractMeshGuardPacket(messageId, ttl), java.io.Serializable {

    override fun copy(messageId: String, ttl: Int): MeshGuardMessage {
        return MeshGuardMessage(
            id = this.id,
            messageId = messageId,
            ttl = ttl,
            sender = this.sender,
            content = this.content,
            timestamp = this.timestamp,
            isRelay = this.isRelay,
            isPrivate = this.isPrivate,
            recipientNickname = this.recipientNickname,
            senderPeerID = this.senderPeerID,
            senderDeviceId = this.senderDeviceId,
            recipientDeviceId = this.recipientDeviceId,
            mentions = this.mentions,
            channel = this.channel,
            encryptedContent = this.encryptedContent,
            isEncrypted = this.isEncrypted
        )
    }
    override fun toBinaryPayload(): ByteArray? {
        val builder = BinaryDataBuilder()
        builder.appendUUID(messageId) // Append messageId
        builder.appendUInt8(ttl.toUByte()) // Append TTL
        builder.appendUUID(id)
        builder.appendString(sender)
        builder.appendString(content)
        builder.appendDate(timestamp)
        builder.appendUInt8(if (isRelay) 1u else 0u)
        builder.appendUInt8(if (isPrivate) 1u else 0u)
        builder.appendString(recipientNickname ?: "")
        builder.appendString(senderPeerID)
        builder.appendString(senderDeviceId ?: "")
        builder.appendString(recipientDeviceId ?: "")
        
        // Mentions
        val mentionsString = mentions?.joinToString(",") ?: ""
        builder.appendString(mentionsString)
        
        builder.appendString(channel ?: "")
        
        // Encrypted Content
        val hasEncryptedContent = encryptedContent != null && encryptedContent.isNotEmpty()
        builder.appendUInt8(if (hasEncryptedContent) 1u else 0u)
        if (hasEncryptedContent) {
            builder.appendData(encryptedContent!!)
        }
        
        builder.appendUInt8(if (isEncrypted) 1u else 0u)

        return builder.toByteArray()
    }

    companion object {
        fun fromBinaryPayload(data: ByteArray): MeshGuardMessage? {
            val reader = BinaryDataReader(data)
            val messageId = reader.readUUID() ?: return null // Read messageId
            val ttl = reader.readUInt8()?.toInt() ?: return null // Read TTL
            val id = reader.readUUID() ?: return null
            val sender = reader.readString() ?: return null
            val content = reader.readString() ?: return null
            val timestamp = reader.readDate() ?: return null
            val isRelay = reader.readUInt8()?.toInt() == 1
            val isPrivate = reader.readUInt8()?.toInt() == 1
            val recipientNickname = reader.readString()
            val senderPeerID = reader.readString() ?: return null
            val senderDeviceId = reader.readString()
            val recipientDeviceId = reader.readString()
            
            val mentionsString = reader.readString() ?: ""
            val mentions = if (mentionsString.isNotEmpty()) mentionsString.split(",") else null
            
            val channel = reader.readString()
            
            val hasEncryptedContent = reader.readUInt8()?.toInt() == 1
            val encryptedContent = if (hasEncryptedContent) reader.readData() else null
            
            val isEncrypted = reader.readUInt8()?.toInt() == 1

            return MeshGuardMessage(
                id = id,
                messageId = messageId, // Pass messageId
                ttl = ttl, // Pass TTL
                sender = sender,
                content = content,
                timestamp = timestamp,
                isRelay = isRelay,
                isPrivate = isPrivate,
                recipientNickname = recipientNickname,
                senderPeerID = senderPeerID,
                senderDeviceId = senderDeviceId,
                recipientDeviceId = recipientDeviceId,
                mentions = mentions,
                channel = channel,
                encryptedContent = encryptedContent,
                isEncrypted = isEncrypted
            )
        }
    }
}