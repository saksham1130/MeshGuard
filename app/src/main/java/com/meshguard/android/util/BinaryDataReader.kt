package com.meshguard.android.util

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Date
import java.util.UUID

class BinaryDataReader(private val data: ByteArray) {
    private val buffer = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN)

    fun readUUID(): String? {
        if (buffer.remaining() < 16) return null
        val mostSigBits = buffer.long
        val leastSigBits = buffer.long
        return UUID(mostSigBits, leastSigBits).toString()
    }

    fun readString(): String? {
        if (buffer.remaining() < 4) return null
        val length = buffer.int
        if (buffer.remaining() < length) return null
        val bytes = ByteArray(length)
        buffer.get(bytes)
        return String(bytes, Charsets.UTF_8)
    }

    fun readDate(): Date? {
        if (buffer.remaining() < 8) return null
        val time = buffer.long
        return Date(time)
    }

    fun readUInt8(): UByte? {
        if (buffer.remaining() < 1) return null
        return buffer.get().toUByte()
    }

    fun readBoolean(): Boolean? {
        if (buffer.remaining() < 1) return null
        return buffer.get().toInt() == 1
    }

    fun readByte(): Byte? {
        if (buffer.remaining() < 1) return null
        return buffer.get()
    }

    fun readLong(): Long? {
        if (buffer.remaining() < 8) return null
        return buffer.long
    }

    fun readInt(): Int? {
        if (buffer.remaining() < 4) return null
        return buffer.int
    }

    fun readData(): ByteArray? {
        if (buffer.remaining() < 4) return null
        val length = buffer.int
        if (buffer.remaining() < length) return null
        val bytes = ByteArray(length)
        buffer.get(bytes)
        return bytes
    }
}