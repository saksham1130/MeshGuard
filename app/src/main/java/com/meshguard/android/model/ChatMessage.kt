package com.meshguard.android.model

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.util.BinaryDataBuilder
import com.meshguard.android.util.BinaryDataReader
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    override val messageId: String = UUID.randomUUID().toString(),
    override val ttl: Int = 5,
    val senderId: String,
    val senderPermanentKey: String? = null, // Permanent device key
    val recipientId: String? = null,
    val recipientPermanentKey: String? = null, // Recipient's permanent key
    val content: String,
    val timestamp: Long,
    val status: MessageStatus = MessageStatus.SENDING,
    val isPrivate: Boolean = false,
    val reactions: MutableMap<String, Int> = mutableMapOf(), // emoji -> count
    val isFromMe: Boolean = false,
    val mentions: List<String>? = null,
    val encryptedContent: ByteArray? = null,
    val isEncrypted: Boolean = false,
    val hopCount: Int = 0, // For debugging/developer mode
    
    // Enhanced features
    val replyToMessageId: String? = null,
    val isPinned: Boolean = false,
    val isForwarded: Boolean = false,
    val forwardedFrom: String? = null,
    val mediaType: MediaType? = null,
    val mediaUrl: String? = null,
    val threadId: String? = null
) : AbstractMeshGuardPacket(messageId, ttl) {

    override fun copy(messageId: String, ttl: Int): ChatMessage {
        return copy(messageId = messageId, ttl = ttl, mentions = mentions, encryptedContent = encryptedContent, isEncrypted = isEncrypted)
    }

    enum class MessageStatus {
        SENT,        // ✓
        DELIVERED,   // ✓✓
        READ,        // ✓✓ green
        SENDING,
        FAILED,
        RECEIVED,
        TYPING
    }
    
    enum class MediaType {
        IMAGE, AUDIO, VIDEO, FILE
    }

    override fun toBinaryPayload(): ByteArray? {
        val builder = BinaryDataBuilder()
        builder.appendString(messageId)
        builder.appendUInt8(ttl.toUByte())
        builder.appendString(id)
        builder.appendString(senderId)
        builder.appendBoolean(recipientId != null)
        recipientId?.let { builder.appendString(it) }
        builder.appendString(content)
        builder.appendLong(timestamp)
        builder.appendByte(status.ordinal.toByte())
        builder.appendBoolean(isPrivate)
        
        // Mentions
        val mentionsString = mentions?.joinToString(",") ?: ""
        builder.appendString(mentionsString)
        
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
        fun fromBinaryPayload(data: ByteArray): ChatMessage? {
            val reader = BinaryDataReader(data)
            val messageId = reader.readString() ?: return null
            val ttl = reader.readUInt8()?.toInt() ?: return null
            val id = reader.readString() ?: return null
            val senderId = reader.readString() ?: return null
            val hasRecipient = reader.readBoolean() ?: return null
            val recipientId = if (hasRecipient) reader.readString() else null
            val content = reader.readString() ?: return null
            val timestamp = reader.readLong() ?: return null
            val statusOrdinal = reader.readByte()?.toInt() ?: return null
            val status = MessageStatus.values()[statusOrdinal]
            val isPrivate = reader.readBoolean() ?: return null

            val mentionsString = reader.readString() ?: ""
            val mentions = if (mentionsString.isNotEmpty()) mentionsString.split(",") else null

            val hasEncryptedContent = reader.readUInt8()?.toInt() == 1
            val encryptedContent = if (hasEncryptedContent) reader.readData() else null

            val isEncrypted = reader.readUInt8()?.toInt() == 1

            return ChatMessage(
                id = id,
                messageId = messageId,
                ttl = ttl,
                senderId = senderId,
                recipientId = recipientId,
                content = content,
                timestamp = timestamp,
                status = status,
                isPrivate = isPrivate,
                mentions = mentions,
                encryptedContent = encryptedContent,
                isEncrypted = isEncrypted
            )
        }
    }
}