package com.meshguard.android.mesh

import com.meshguard.android.protocol.AbstractMeshGuardPacket

/**
 * An interface for sending packets into the mesh network.
 */
interface PacketSender {
    fun sendPacket(packet: AbstractMeshGuardPacket, destinationPeerID: String)
}
