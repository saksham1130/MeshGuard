package com.meshguard.android.mesh

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class SmartCacheManager(private val context: Context) {
    
    companion object {
        private const val TAG = "SmartCacheManager"
        private const val CACHE_DIR = "mesh_cache"
        private const val MAX_CACHE_SIZE = 50 * 1024 * 1024 // 50MB
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val RETRY_DELAY_MS = 5000L
    }
    
    data class CachedMessage(
        val id: String,
        val destinationId: String,
        val data: ByteArray,
        val dataType: String,
        val priority: Int,
        val timestamp: Long,
        val retryCount: Int = 0,
        val lastAttempt: Long = 0L
    )
    
    data class NodePrediction(
        val nodeId: String,
        val predictedInRange: Long, // Timestamp when node likely to be in range
        val confidence: Float // 0.0 to 1.0
    )
    
    private val _cachedMessages = MutableStateFlow<Map<String, CachedMessage>>(emptyMap())
    val cachedMessages: StateFlow<Map<String, CachedMessage>> = _cachedMessages
    
    private val _nodePredictions = MutableStateFlow<Map<String, NodePrediction>>(emptyMap())
    val nodePredictions: StateFlow<Map<String, NodePrediction>> = _nodePredictions
    
    private val messageQueue = ConcurrentHashMap<String, CachedMessage>()
    private val cacheDir = File(context.cacheDir, CACHE_DIR)
    
    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        loadCachedMessages()
    }
    
    fun cacheMessage(
        messageId: String,
        destinationId: String,
        data: ByteArray,
        dataType: String,
        priority: Int = 5
    ) {
        val cachedMessage = CachedMessage(
            id = messageId,
            destinationId = destinationId,
            data = data,
            dataType = dataType,
            priority = priority,
            timestamp = System.currentTimeMillis()
        )
        
        // Store in memory
        messageQueue[messageId] = cachedMessage
        
        // Persist to disk for important messages
        if (priority >= 7 || dataType == "image") {
            persistMessage(cachedMessage)
        }
        
        updateCachedMessages()
        Log.d(TAG, "Cached message $messageId for destination $destinationId")
    }
    
    fun getMessagesForDestination(destinationId: String): List<CachedMessage> {
        return messageQueue.values.filter { it.destinationId == destinationId }
            .sortedByDescending { it.priority }
    }
    
    fun removeMessage(messageId: String) {
        messageQueue.remove(messageId)
        File(cacheDir, "$messageId.cache").delete()
        updateCachedMessages()
    }
    
    fun markMessageSent(messageId: String) {
        removeMessage(messageId)
        Log.d(TAG, "Message $messageId sent successfully")
    }
    
    fun markMessageFailed(messageId: String) {
        val message = messageQueue[messageId] ?: return
        
        if (message.retryCount < MAX_RETRY_ATTEMPTS) {
            val updatedMessage = message.copy(
                retryCount = message.retryCount + 1,
                lastAttempt = System.currentTimeMillis()
            )
            messageQueue[messageId] = updatedMessage
            updateCachedMessages()
            Log.d(TAG, "Message $messageId failed, retry ${updatedMessage.retryCount}/$MAX_RETRY_ATTEMPTS")
        } else {
            Log.w(TAG, "Message $messageId exceeded retry limit, removing")
            removeMessage(messageId)
        }
    }
    
    fun getRetryableMessages(): List<CachedMessage> {
        val now = System.currentTimeMillis()
        return messageQueue.values.filter { message ->
            message.retryCount > 0 && 
            message.retryCount < MAX_RETRY_ATTEMPTS &&
            (now - message.lastAttempt) > RETRY_DELAY_MS
        }.sortedByDescending { it.priority }
    }
    
    fun predictNodeAvailability(nodeId: String, historicalData: List<Long>) {
        if (historicalData.size < 3) return
        
        // Simple pattern recognition for node availability
        val intervals = historicalData.zipWithNext { a, b -> b - a }
        val avgInterval = intervals.average()
        val lastSeen = historicalData.last()
        
        val predictedNext = lastSeen + avgInterval.toLong()
        val confidence = calculatePredictionConfidence(intervals)
        
        val prediction = NodePrediction(
            nodeId = nodeId,
            predictedInRange = predictedNext,
            confidence = confidence
        )
        
        val current = _nodePredictions.value.toMutableMap()
        current[nodeId] = prediction
        _nodePredictions.value = current
        
        Log.d(TAG, "Predicted node $nodeId available at ${predictedNext}, confidence: $confidence")
    }
    
    private fun calculatePredictionConfidence(intervals: List<Long>): Float {
        if (intervals.isEmpty()) return 0f
        
        val mean = intervals.average()
        val variance = intervals.map { (it - mean) * (it - mean) }.average()
        val stdDev = kotlin.math.sqrt(variance)
        
        // Lower standard deviation = higher confidence
        return kotlin.math.max(0f, kotlin.math.min(1f, 1f - (stdDev / mean).toFloat()))
    }
    
    fun getQueuedMessagesForPredictedNode(nodeId: String): List<CachedMessage> {
        val prediction = _nodePredictions.value[nodeId] ?: return emptyList()
        val now = System.currentTimeMillis()
        
        // If node is predicted to be available soon and confidence is high
        if (prediction.predictedInRange - now < 300000 && prediction.confidence > 0.7f) { // 5 minutes
            return getMessagesForDestination(nodeId)
        }
        
        return emptyList()
    }
    
    private fun persistMessage(message: CachedMessage) {
        try {
            val file = File(cacheDir, "${message.id}.cache")
            file.writeBytes(message.data)
            Log.d(TAG, "Persisted message ${message.id} to disk")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist message ${message.id}", e)
        }
    }
    
    private fun loadCachedMessages() {
        try {
            cacheDir.listFiles()?.forEach { file ->
                if (file.extension == "cache") {
                    val messageId = file.nameWithoutExtension
                    // Load basic message info (in real implementation, store metadata separately)
                    Log.d(TAG, "Found cached message: $messageId")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load cached messages", e)
        }
    }
    
    private fun updateCachedMessages() {
        _cachedMessages.value = messageQueue.toMap()
    }
    
    fun cleanupCache() {
        val now = System.currentTimeMillis()
        val expiredMessages = messageQueue.values.filter { message ->
            (now - message.timestamp) > 24 * 60 * 60 * 1000 // 24 hours
        }
        
        expiredMessages.forEach { message ->
            removeMessage(message.id)
        }
        
        // Check cache size and remove oldest if needed
        val cacheSize = cacheDir.listFiles()?.sumOf { it.length() } ?: 0
        if (cacheSize > MAX_CACHE_SIZE) {
            val files = cacheDir.listFiles()?.sortedBy { it.lastModified() } ?: emptyList()
            var currentSize = cacheSize
            
            for (file in files) {
                if (currentSize <= MAX_CACHE_SIZE * 0.8) break // Keep 80% of max size
                file.delete()
                currentSize -= file.length()
            }
        }
        
        Log.d(TAG, "Cache cleanup completed")
    }
    
    fun getCacheStatistics(): Map<String, Any> {
        val cacheSize = cacheDir.listFiles()?.sumOf { it.length() } ?: 0
        return mapOf(
            "totalMessages" to messageQueue.size,
            "cacheSize" to cacheSize,
            "retryableMessages" to getRetryableMessages().size,
            "predictions" to _nodePredictions.value.size
        )
    }
}
