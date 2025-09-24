package com.meshguard.android.mesh

import com.meshguard.android.protocol.AbstractMeshGuardPacket

interface PacketRelayer {
    fun relayPacket(packet: AbstractMeshGuardPacket)
}