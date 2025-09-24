package com.meshguard.android.protocol

import com.google.gson.Gson
import com.meshguard.android.model.ChatMessage
import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.model.DeliveryAck
import com.meshguard.android.model.ReadReceipt
import com.meshguard.android.model.DeliveryStatus
import com.meshguard.android.model.FragmentedPacket as ModelFragmentedPacket // Alias to avoid conflict
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.Date
import java.util.UUID
import android.util.Log

object BinaryProtocol {

    val gson = Gson()

    enum class PacketType(val id: Byte) {
        CHAT_MESSAGE(0),
        MESH_GUARD_MESSAGE(1),
        FRAGMENTED_PACKET(2),
        ROUTED_PACKET(3),
        DELIVERY_ACK(4),
        READ_RECEIPT(5)
    }

    fun encodeDeliveryAck(ack: DeliveryAck): ByteArray? {
        return gson.toJson(ack).toByteArray()
    }

    fun encodeReadReceipt(receipt: ReadReceipt): ByteArray? {
        return gson.toJson(receipt).toByteArray()
    }

    fun encodeMeshGuardPacket(packet: AbstractMeshGuardPacket): ByteArray? {
        return ByteArrayOutputStream().use { baos ->
            DataOutputStream(baos).use { dos ->
                when (packet) {
                    is ChatMessage -> dos.writeByte(PacketType.CHAT_MESSAGE.id.toInt())
                    is MeshGuardMessage -> dos.writeByte(PacketType.MESH_GUARD_MESSAGE.id.toInt())
                    is ModelFragmentedPacket -> dos.writeByte(PacketType.FRAGMENTED_PACKET.id.toInt())
                    is DeliveryAck -> dos.writeByte(PacketType.DELIVERY_ACK.id.toInt())
                    is ReadReceipt -> dos.writeByte(PacketType.READ_RECEIPT.id.toInt())
                    else -> {
                        Log.e("BinaryProtocol", "Unsupported packet type for encoding: ${packet::class.simpleName}")
                        return null
                    }
                }
                packet.toBinaryPayload()?.let { dos.write(it) }
            }
            baos.toByteArray()
        }
    }

    fun decodeMeshGuardPacket(data: ByteArray): AbstractMeshGuardPacket? {
        ByteArrayInputStream(data).use { bais ->
            DataInputStream(bais).use { dis ->
                val packetType = dis.readByte()
                val payload = ByteArray(dis.available())
                dis.readFully(payload)

                return when (packetType) {
                    PacketType.CHAT_MESSAGE.id -> ChatMessage.fromBinaryPayload(payload)
                    PacketType.MESH_GUARD_MESSAGE.id -> MeshGuardMessage.fromBinaryPayload(payload)
                    PacketType.FRAGMENTED_PACKET.id -> ModelFragmentedPacket.fromBinaryPayload(payload)
                    PacketType.DELIVERY_ACK.id -> DeliveryAck.fromBinaryPayload(payload)
                    PacketType.READ_RECEIPT.id -> ReadReceipt.fromBinaryPayload(payload)
                    else -> {
                        Log.e("BinaryProtocol", "Unknown packet type: $packetType")
                        null
                    }
                }
            }
        }
    }

    fun encodeRoutedPacket(routedPacket: RoutedPacket): ByteArray? {
        return ByteArrayOutputStream().use { baos ->
            DataOutputStream(baos).use { dos ->
                dos.writeByte(PacketType.ROUTED_PACKET.id.toInt())
                routedPacket.toBinaryPayload()?.let { dos.write(it) }
            }
            baos.toByteArray()
        }
    }

    fun decodeRoutedPacket(data: ByteArray): RoutedPacket? {
        ByteArrayInputStream(data).use { bais ->
            DataInputStream(bais).use { dis ->
                val packetType = dis.readByte()
                if (packetType != PacketType.ROUTED_PACKET.id) {
                    Log.e("BinaryProtocol", "Expected ROUTED_PACKET, but got $packetType")
                    return null
                }
                val payload = ByteArray(dis.available())
                dis.readFully(payload)
                return RoutedPacket.fromBinaryPayload(payload)
            }
        }
    }
}