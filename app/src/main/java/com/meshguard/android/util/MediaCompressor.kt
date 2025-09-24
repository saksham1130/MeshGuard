package com.meshguard.android.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

object MediaCompressor {
    
    fun compressImageInstant(imageBytes: ByteArray): ByteArray {
        return try {
            // Better quality: 300x300 pixels, 70% quality for visibility
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            val goodSize = Bitmap.createScaledBitmap(bitmap, 300, 300, true)
            val out = ByteArrayOutputStream()
            goodSize.compress(Bitmap.CompressFormat.JPEG, 70, out)
            val result = out.toByteArray()
            bitmap.recycle()
            goodSize.recycle()
            result
        } catch (e: Exception) {
            // Return decent placeholder if compression fails
            ByteArray(500) { 0xFF.toByte() }
        }
    }
    
    fun compressAudioInstant(audioBytes: ByteArray): ByteArray {
        return try {
            // Ultra-fast: Take every 16th byte (94% compression)
            val compressed = ByteArray(audioBytes.size / 16)
            for (i in compressed.indices) {
                compressed[i] = audioBytes[i * 16]
            }
            compressed
        } catch (e: Exception) {
            // Return tiny placeholder if compression fails
            ByteArray(10) { 0x80.toByte() }
        }
    }
    
    fun getImageSizeInfo(originalSize: Int, compressedSize: Int): String {
        val ratio = ((originalSize - compressedSize).toFloat() / originalSize * 100).toInt()
        return "Compressed ${ratio}% (${originalSize} → ${compressedSize} bytes)"
    }
    
    fun getAudioSizeInfo(originalSize: Int, compressedSize: Int): String {
        val ratio = ((originalSize - compressedSize).toFloat() / originalSize * 100).toInt()
        return "Audio compressed ${ratio}% (${originalSize} → ${compressedSize} bytes)"
    }
}
