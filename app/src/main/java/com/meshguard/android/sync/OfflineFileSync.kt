package com.meshguard.android.sync

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

class OfflineFileSync(private val context: Context) {
    
    companion object {
        private const val TAG = "OfflineFileSync"
        private const val SYNC_DIR = "mesh_sync"
        private const val CHUNK_SIZE = 1024 * 8 // 8KB chunks
    }
    
    data class SyncFile(
        val id: String,
        val name: String,
        val size: Long,
        val hash: String,
        val chunks: Int,
        val receivedChunks: MutableSet<Int> = mutableSetOf(),
        val isComplete: Boolean = false,
        val lastUpdated: Long = System.currentTimeMillis()
    )
    
    data class FileChunk(
        val fileId: String,
        val chunkIndex: Int,
        val totalChunks: Int,
        val data: ByteArray,
        val checksum: String
    )
    
    private val _syncFiles = MutableStateFlow<Map<String, SyncFile>>(emptyMap())
    val syncFiles: StateFlow<Map<String, SyncFile>> = _syncFiles
    
    private val _syncProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val syncProgress: StateFlow<Map<String, Float>> = _syncProgress
    
    private val syncDir = File(context.filesDir, SYNC_DIR)
    
    init {
        if (!syncDir.exists()) {
            syncDir.mkdirs()
        }
        loadExistingSyncFiles()
    }
    
    fun addFileToSync(uri: Uri, fileName: String): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileBytes = inputStream?.readBytes()
            inputStream?.close()
            
            if (fileBytes != null) {
                val fileId = generateFileId(fileName, fileBytes)
                val hash = calculateHash(fileBytes)
                val totalChunks = (fileBytes.size + CHUNK_SIZE - 1) / CHUNK_SIZE
                
                val syncFile = SyncFile(
                    id = fileId,
                    name = fileName,
                    size = fileBytes.size.toLong(),
                    hash = hash,
                    chunks = totalChunks
                )
                
                // Save file locally
                val localFile = File(syncDir, "$fileId.data")
                FileOutputStream(localFile).use { it.write(fileBytes) }
                
                // Update sync files
                val current = _syncFiles.value.toMutableMap()
                current[fileId] = syncFile.copy(isComplete = true, receivedChunks = (0 until totalChunks).toMutableSet())
                _syncFiles.value = current
                
                updateProgress(fileId, 1.0f)
                
                Log.d(TAG, "Added file to sync: $fileName ($fileId)")
                fileId
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "Failed to add file to sync", e)
            null
        }
    }
    
    fun getFileChunks(fileId: String): List<FileChunk> {
        val syncFile = _syncFiles.value[fileId] ?: return emptyList()
        val localFile = File(syncDir, "$fileId.data")
        
        if (!localFile.exists()) return emptyList()
        
        val chunks = mutableListOf<FileChunk>()
        
        try {
            FileInputStream(localFile).use { inputStream ->
                val buffer = ByteArray(CHUNK_SIZE)
                var chunkIndex = 0
                
                while (true) {
                    val bytesRead = inputStream.read(buffer)
                    if (bytesRead == -1) break
                    
                    val chunkData = if (bytesRead == CHUNK_SIZE) {
                        buffer.copyOf()
                    } else {
                        buffer.copyOf(bytesRead)
                    }
                    
                    chunks.add(FileChunk(
                        fileId = fileId,
                        chunkIndex = chunkIndex,
                        totalChunks = syncFile.chunks,
                        data = chunkData,
                        checksum = calculateHash(chunkData)
                    ))
                    
                    chunkIndex++
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read file chunks", e)
        }
        
        return chunks
    }
    
    fun receiveFileChunk(chunk: FileChunk): Boolean {
        return try {
            val current = _syncFiles.value.toMutableMap()
            val syncFile = current[chunk.fileId] ?: run {
                // Create new sync file entry
                val newSyncFile = SyncFile(
                    id = chunk.fileId,
                    name = "received_${chunk.fileId}",
                    size = 0L, // Will be calculated when complete
                    hash = "",
                    chunks = chunk.totalChunks
                )
                current[chunk.fileId] = newSyncFile
                newSyncFile
            }
            
            // Verify chunk checksum
            val calculatedChecksum = calculateHash(chunk.data)
            if (calculatedChecksum != chunk.checksum) {
                Log.w(TAG, "Chunk checksum mismatch for ${chunk.fileId}:${chunk.chunkIndex}")
                return false
            }
            
            // Save chunk to temporary file
            val chunkFile = File(syncDir, "${chunk.fileId}.chunk.${chunk.chunkIndex}")
            FileOutputStream(chunkFile).use { it.write(chunk.data) }
            
            // Update received chunks
            syncFile.receivedChunks.add(chunk.chunkIndex)
            
            // Check if file is complete
            val isComplete = syncFile.receivedChunks.size == chunk.totalChunks
            val updatedSyncFile = syncFile.copy(
                isComplete = isComplete,
                lastUpdated = System.currentTimeMillis()
            )
            
            current[chunk.fileId] = updatedSyncFile
            _syncFiles.value = current
            
            // Update progress
            val progress = syncFile.receivedChunks.size.toFloat() / chunk.totalChunks
            updateProgress(chunk.fileId, progress)
            
            // Assemble complete file
            if (isComplete) {
                assembleCompleteFile(chunk.fileId)
            }
            
            Log.d(TAG, "Received chunk ${chunk.chunkIndex}/${chunk.totalChunks} for ${chunk.fileId}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to receive file chunk", e)
            false
        }
    }
    
    private fun assembleCompleteFile(fileId: String) {
        try {
            val syncFile = _syncFiles.value[fileId] ?: return
            val completeFile = File(syncDir, "$fileId.data")
            
            FileOutputStream(completeFile).use { outputStream ->
                for (i in 0 until syncFile.chunks) {
                    val chunkFile = File(syncDir, "$fileId.chunk.$i")
                    if (chunkFile.exists()) {
                        FileInputStream(chunkFile).use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                        chunkFile.delete() // Clean up chunk file
                    }
                }
            }
            
            Log.d(TAG, "Assembled complete file: $fileId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to assemble complete file", e)
        }
    }
    
    fun getCompletedFiles(): List<SyncFile> {
        return _syncFiles.value.values.filter { it.isComplete }
    }
    
    fun getIncompleteFiles(): List<SyncFile> {
        return _syncFiles.value.values.filter { !it.isComplete }
    }
    
    fun getFileUri(fileId: String): Uri? {
        val file = File(syncDir, "$fileId.data")
        return if (file.exists()) {
            Uri.fromFile(file)
        } else null
    }
    
    private fun loadExistingSyncFiles() {
        // Load existing sync files from storage
        // Implementation would scan sync directory and rebuild sync state
    }
    
    private fun updateProgress(fileId: String, progress: Float) {
        val current = _syncProgress.value.toMutableMap()
        current[fileId] = progress
        _syncProgress.value = current
    }
    
    private fun generateFileId(fileName: String, data: ByteArray): String {
        val hash = calculateHash(data)
        return "${fileName.hashCode()}_${hash.take(8)}"
    }
    
    private fun calculateHash(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(data)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
    
    fun cleanupOldFiles(maxAgeMs: Long = 24 * 60 * 60 * 1000) { // 24 hours
        val now = System.currentTimeMillis()
        val current = _syncFiles.value.toMutableMap()
        
        current.values.filter { now - it.lastUpdated > maxAgeMs }.forEach { syncFile ->
            // Remove old files
            File(syncDir, "${syncFile.id}.data").delete()
            current.remove(syncFile.id)
        }
        
        _syncFiles.value = current
    }
}
