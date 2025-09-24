package com.meshguard.android.model

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.util.BinaryDataBuilder
import com.meshguard.android.util.BinaryDataReader
import java.util.UUID

data class FragmentedPacket(
    override val messageId: String = UUID.randomUUID().toString(),
    override val ttl: Int = 5,
    val originalMessageId: String,
    val fragmentId: String = UUID.randomUUID().toString(),
    val fragmentNumber: Int,
    val totalFragments: Int,
    val data: ByteArray
) : AbstractMeshGuardPacket(messageId, ttl) {

    override fun copy(messageId: String, ttl: Int): AbstractMeshGuardPacket {
        return this.copy(messageId = messageId, ttl = ttl)
    }
    override fun toBinaryPayload(): ByteArray? {
        val builder = BinaryDataBuilder()
        builder.appendUUID(messageId) // Append messageId
        builder.appendUInt8(ttl.toUByte()) // Append TTL
        builder.appendString(originalMessageId)
        builder.appendString(fragmentId)
        builder.appendInt(fragmentNumber)
        builder.appendInt(totalFragments)
        builder.appendData(data)
        return builder.toByteArray()
    }

    companion object {
        fun fromBinaryPayload(data: ByteArray): FragmentedPacket? {
            val reader = BinaryDataReader(data)
            val messageId = reader.readUUID() ?: return null // Read messageId
            val ttl = reader.readUInt8()?.toInt() ?: return null // Read TTL
            val originalMessageId = reader.readString() ?: return null
            val fragmentId = reader.readString() ?: return null
            val fragmentNumber = reader.readInt() ?: return null
            val totalFragments = reader.readInt() ?: return null
            val fragmentData = reader.readData() ?: return null

            return FragmentedPacket(
                messageId = messageId,
                ttl = ttl,
                originalMessageId = originalMessageId,
                fragmentId = fragmentId,
                fragmentNumber = fragmentNumber,
                totalFragments = totalFragments,
                data = fragmentData
            )
        }
    }
}