package com.meshguard.android.model

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.protocol.BinaryProtocol
import java.util.Date
import android.util.Log

data class DeliveryAck(
    override val messageId: String,
    val originalMessageID: String,
    val recipientNickname: String,
    override val ttl: Int = 3,
    val timestamp: Date
) : AbstractMeshGuardPacket(messageId, ttl) {
    override fun copy(messageId: String, ttl: Int): AbstractMeshGuardPacket {
        return DeliveryAck(messageId, originalMessageID, recipientNickname, ttl, timestamp)
    }

    override fun toBinaryPayload(): ByteArray? {
        return BinaryProtocol.encodeDeliveryAck(this)
    }

    companion object {
        fun fromBinaryPayload(payload: ByteArray): DeliveryAck? {
            return try {
                BinaryProtocol.gson.fromJson(String(payload), DeliveryAck::class.java)
            } catch (e: Exception) {
                Log.e("DeliveryAck", "Error decoding DeliveryAck from binary payload: ${e.message}")
                null
            }
        }
    }
}