package com.meshguard.android.protocol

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

    override fun copy(messageId: String, ttl: Int): FragmentedPacket {
        return copy(messageId = messageId, ttl = ttl)
    }

    override fun toBinaryPayload(): ByteArray? {
        val builder = BinaryDataBuilder()
        builder.appendString(messageId)
        builder.appendUInt8(ttl.toUByte())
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
            val messageId = reader.readString() ?: return null
            val ttl = reader.readUInt8()?.toInt() ?: return null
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FragmentedPacket

        if (messageId != other.messageId) return false
        if (ttl != other.ttl) return false
        if (originalMessageId != other.originalMessageId) return false
        if (fragmentId != other.fragmentId) return false
        if (fragmentNumber != other.fragmentNumber) return false
        if (totalFragments != other.totalFragments) return false
        if (!data.contentEquals(other.data)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = messageId.hashCode()
        result = 31 * result + ttl
        result = 31 * result + originalMessageId.hashCode()
        result = 31 * result + fragmentId.hashCode()
        result = 31 * result + fragmentNumber
        result = 31 * result + totalFragments
        result = 31 * result + data.contentHashCode()
        return result
    }
}