package com.meshguard.android.protocol

interface MeshGuardPacket {
    fun toBinaryPayload(): ByteArray?
}