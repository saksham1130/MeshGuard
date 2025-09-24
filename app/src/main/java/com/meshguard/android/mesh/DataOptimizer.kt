package com.meshguard.android.mesh

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.math.ceil

class DataOptimizer {
    
    companion object {
        private const val TAG = "DataOptimizer"
        private const val CHUNK_SIZE = 512 // Bytes per chunk for BLE
        private const val MAX_TEXT_SIZE = 1024 // Compress text above this size
        private const val IMAGE_QUALITY = 75 // JPEG quality for images
    }
    
    data class OptimizedData(
        val data: ByteArray,
        val originalSize: Int,
        val compressedSize: Int,
        val compressionRatio: Float,
        val chunks: List<DataChunk>
    )
    
    data class DataChunk(
        val id: String,
        val index: Int,
        val totalChunks: Int,
        val data: ByteArray,
        val checksum: String
    )
    
    fun optimizeTextMessage(text: String): OptimizedData {
        val originalBytes = text.toByteArray(Charsets.UTF_8)
        
        val compressedBytes = if (originalBytes.size > MAX_TEXT_SIZE) {
            compressData(originalBytes)
        } else {
            originalBytes
        }
        
        val chunks = createChunks(compressedBytes, "text_${System.currentTimeMillis()}")
        
        return OptimizedData(
            data = compressedBytes,
            originalSize = originalBytes.size,
            compressedSize = compressedBytes.size,
            compressionRatio = compressedBytes.size.toFloat() / originalBytes.size,
            chunks = chunks
        )
    }
    
    fun optimizeImageData(imageBytes: ByteArray): OptimizedData {
        // Compress image using JPEG with quality reduction
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        val outputStream = ByteArrayOutputStream()
        
        bitmap?.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, outputStream)
        val compressedBytes = outputStream.toByteArray()
        
        val chunks = createChunks(compressedBytes, "image_${System.currentTimeMillis()}")
        
        Log.d(TAG, "Image compressed: ${imageBytes.size} -> ${compressedBytes.size} bytes")
        
        return OptimizedData(
            data = compressedBytes,
            originalSize = imageBytes.size,
            compressedSize = compressedBytes.size,
            compressionRatio = compressedBytes.size.toFloat() / imageBytes.size,
            chunks = chunks
        )
    }
    
    fun optimizeVoiceData(audioBytes: ByteArray): OptimizedData {
        // For voice, we'll use simple compression since audio codecs are complex
        val compressedBytes = compressData(audioBytes)
        val chunks = createChunks(compressedBytes, "voice_${System.currentTimeMillis()}")
        
        return OptimizedData(
            data = compressedBytes,
            originalSize = audioBytes.size,
            compressedSize = compressedBytes.size,
            compressionRatio = compressedBytes.size.toFloat() / audioBytes.size,
            chunks = chunks
        )
    }
    
    private fun compressData(data: ByteArray): ByteArray {
        return try {
            val outputStream = ByteArrayOutputStream()
            val gzipStream = GZIPOutputStream(outputStream)
            gzipStream.write(data)
            gzipStream.close()
            outputStream.toByteArray()
        } catch (e: Exception) {
            Log.e(TAG, "Compression failed", e)
            data // Return original if compression fails
        }
    }
    
    fun decompressData(compressedData: ByteArray): ByteArray {
        return try {
            val inputStream = GZIPInputStream(compressedData.inputStream())
            inputStream.readBytes()
        } catch (e: Exception) {
            Log.e(TAG, "Decompression failed", e)
            compressedData // Return as-is if decompression fails
        }
    }
    
    fun createChunks(data: ByteArray, messageId: String): List<DataChunk> {
        val totalChunks = ceil(data.size.toDouble() / CHUNK_SIZE).toInt()
        val chunks = mutableListOf<DataChunk>()
        
        for (i in 0 until totalChunks) {
            val start = i * CHUNK_SIZE
            val end = minOf(start + CHUNK_SIZE, data.size)
            val chunkData = data.sliceArray(start until end)
            
            chunks.add(DataChunk(
                id = messageId,
                index = i,
                totalChunks = totalChunks,
                data = chunkData,
                checksum = calculateChecksum(chunkData)
            ))
        }
        
        Log.d(TAG, "Created ${chunks.size} chunks for message $messageId")
        return chunks
    }
    
    fun reassembleChunks(chunks: List<DataChunk>): ByteArray? {
        if (chunks.isEmpty()) return null
        
        // Sort chunks by index
        val sortedChunks = chunks.sortedBy { it.index }
        
        // Verify all chunks are present
        val expectedChunks = sortedChunks.first().totalChunks
        if (sortedChunks.size != expectedChunks) {
            Log.w(TAG, "Missing chunks: expected $expectedChunks, got ${sortedChunks.size}")
            return null
        }
        
        // Verify checksums
        for (chunk in sortedChunks) {
            if (calculateChecksum(chunk.data) != chunk.checksum) {
                Log.w(TAG, "Checksum mismatch for chunk ${chunk.index}")
                return null
            }
        }
        
        // Reassemble data
        val outputStream = ByteArrayOutputStream()
        sortedChunks.forEach { chunk ->
            outputStream.write(chunk.data)
        }
        
        return outputStream.toByteArray()
    }
    
    private fun calculateChecksum(data: ByteArray): String {
        // Simple CRC32-like checksum
        var checksum = 0
        for (byte in data) {
            checksum = checksum xor byte.toInt()
            checksum = (checksum shl 1) or (checksum ushr 31)
        }
        return checksum.toString(16)
    }
    
    fun getOptimalChunkSize(mtu: Int, dataType: String): Int {
        // Adjust chunk size based on MTU and data type
        val overhead = 20 // BLE header overhead
        val usableSize = mtu - overhead
        
        return when (dataType) {
            "text" -> minOf(usableSize, 256)
            "image" -> minOf(usableSize, 512)
            "voice" -> minOf(usableSize, 128) // Smaller chunks for real-time
            else -> minOf(usableSize, CHUNK_SIZE)
        }
    }
    
    fun estimateTransferTime(dataSize: Int, throughput: Int, reliability: Float): Long {
        // Estimate transfer time considering retransmissions
        val baseTime = (dataSize * 8) / throughput // Convert to bits and divide by bps
        val retransmissionFactor = 1f / reliability // More retransmissions for lower reliability
        return (baseTime * retransmissionFactor * 1000).toLong() // Convert to milliseconds
    }
}
