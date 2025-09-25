package com.meshguard.android

import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.mesh.PacketSender

/**
 * A dummy implementation of PacketSender used as a placeholder
 * until the real PacketRelayManager is initialized.
 */
class DummyPacketSender : PacketSender {
    override fun sendPacket(packet: AbstractMeshGuardPacket, destinationPeerID: String) {
        // Do nothing - this is a placeholder implementation
    }
}