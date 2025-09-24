package com.meshguard.android.model

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.protocol.BinaryProtocol
import java.util.Date
import android.util.Log

data class ReadReceipt(
    override val messageId: String,
    val originalMessageID: String,
    val readerNickname: String,
    override val ttl: Int = 3,
    val timestamp: Date
) : AbstractMeshGuardPacket(messageId, ttl) {
    override fun copy(messageId: String, ttl: Int): AbstractMeshGuardPacket {
        return ReadReceipt(messageId, originalMessageID, readerNickname, ttl, timestamp)
    }

    override fun toBinaryPayload(): ByteArray? {
        return BinaryProtocol.encodeReadReceipt(this)
    }

    companion object {
        fun fromBinaryPayload(payload: ByteArray): ReadReceipt? {
            return try {
                BinaryProtocol.gson.fromJson(String(payload), ReadReceipt::class.java)
            } catch (e: Exception) {
                Log.e("ReadReceipt", "Error decoding ReadReceipt from binary payload: ${e.message}")
                null
            }
        }
    }
}