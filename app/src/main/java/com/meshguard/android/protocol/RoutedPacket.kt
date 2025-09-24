package com.meshguard.android.protocol

import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.util.BinaryDataBuilder
import com.meshguard.android.util.BinaryDataReader
import com.meshguard.android.util.readData
import com.meshguard.android.util.readString
import com.meshguard.android.util.readUInt8
import com.meshguard.android.util.readUUID
import com.meshguard.android.util.toHexString
import android.util.Log
import java.util.UUID

data class RoutedPacket(
    val packet: AbstractMeshGuardPacket, // Now wraps an AbstractMeshGuardPacket
    val sourcePeerID: String,
    val destinationPeerID: String?,
    val isPrivate: Boolean
) : AbstractMeshGuardPacket(packet.messageId, packet.ttl) {

    override fun copy(messageId: String, ttl: Int): RoutedPacket {
        val newInnerPacket = when (this.packet) {
            is MeshGuardMessage -> this.packet.copy(messageId = messageId, ttl = ttl)
            is FragmentedPacket -> this.packet.copy(messageId = messageId, ttl = ttl)
            else -> throw IllegalArgumentException("Unsupported packet type for copying: ${this.packet::class.simpleName}")
        }
        return RoutedPacket(
            packet = newInnerPacket,
            sourcePeerID = this.sourcePeerID,
            destinationPeerID = this.destinationPeerID,
            isPrivate = this.isPrivate
        )
    }

    override fun toBinaryPayload(): ByteArray? {
        val builder = BinaryDataBuilder()
        
        // Packet Type (0 for MeshGuardMessage, others for future)
        when (packet) {
            is MeshGuardMessage -> builder.appendUInt8(0u)
            is FragmentedPacket -> builder.appendUInt8(1u) // Assuming 1 for FragmentedPacket
            else -> {
                Log.e("RoutedPacket", "Unsupported packet type for serialization")
                return null
            }
        }
        
        builder.appendString(sourcePeerID)
        builder.appendString(destinationPeerID ?: "")
        builder.appendUInt8(if (isPrivate) 1u else 0u)
        
        // Append the actual packet payload (which includes messageId and ttl)
        packet.toBinaryPayload()?.let { builder.appendData(it) }
        
        return builder.toByteArray()
    }

    companion object {
        private const val TAG = "RoutedPacket"

        fun fromBinaryPayload(data: ByteArray): RoutedPacket? {
            val reader = BinaryDataReader(data)
            
            val packetType = reader.readUInt8()?.toInt() ?: return null
            
            val sourcePeerID = reader.readString() ?: return null
            val destinationPeerID = reader.readString()
            val isPrivate = reader.readUInt8()?.toInt() == 1
            
            val innerPacketData = reader.readData() ?: return null
            
            val innerPacket: AbstractMeshGuardPacket? = when (packetType) {
                0 -> MeshGuardMessage.fromBinaryPayload(innerPacketData)
                1 -> FragmentedPacket.fromBinaryPayload(innerPacketData) // Assuming 1 for FragmentedPacket
                else -> {
                    Log.e(TAG, "Unknown packet type: $packetType")
                    return null
                }
            }
            
            if (innerPacket != null) {
                return RoutedPacket(
                    packet = innerPacket,
                    sourcePeerID = sourcePeerID,
                    destinationPeerID = destinationPeerID,
                    isPrivate = isPrivate
                )
            }
            return null
        }
    }
}