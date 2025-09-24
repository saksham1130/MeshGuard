package com.meshguard.android.util

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Date
import java.util.UUID

class BinaryDataBuilder {
    private val outputStream = ByteArrayOutputStream()
    private val dataOutputStream = DataOutputStream(outputStream)

    fun appendUUID(uuid: String) {
        val uuidObj = UUID.fromString(uuid)
        dataOutputStream.writeLong(uuidObj.mostSignificantBits)
        dataOutputStream.writeLong(uuidObj.leastSignificantBits)
    }

    fun appendString(value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        dataOutputStream.writeInt(bytes.size)
        dataOutputStream.write(bytes)
    }

    fun appendDate(date: Date) {
        dataOutputStream.writeLong(date.time)
    }

    fun appendUInt8(value: UByte) {
        dataOutputStream.writeByte(value.toInt())
    }

    fun appendBoolean(value: Boolean) {
        dataOutputStream.writeByte(if (value) 1 else 0)
    }

    fun appendByte(value: Byte) {
        dataOutputStream.writeByte(value.toInt())
    }

    fun appendInt(value: Int) {
        dataOutputStream.writeInt(value)
    }

    fun appendLong(value: Long) {
        dataOutputStream.writeLong(value)
    }

    fun appendData(data: ByteArray) {
        dataOutputStream.writeInt(data.size)
        dataOutputStream.write(data)
    }

    fun toByteArray(): ByteArray {
        dataOutputStream.flush()
        return outputStream.toByteArray()
    }
}