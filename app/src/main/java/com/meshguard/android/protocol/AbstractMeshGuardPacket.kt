package com.meshguard.android.protocol

import java.util.UUID

abstract class AbstractMeshGuardPacket(
    open val messageId: String,
    open val ttl: Int
) : MeshGuardPacket {
    // Common functionality or properties can be added here if needed
    abstract fun copy(messageId: String = this.messageId, ttl: Int = this.ttl): AbstractMeshGuardPacket
}