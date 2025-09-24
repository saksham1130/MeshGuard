package com.meshguard.android.ai

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.exp
import kotlin.math.pow

data class NetworkNode(
    val id: String,
    val batteryLevel: Float, // 0.0 to 1.0
    val signalStrength: Int, // RSSI value
    val hopCount: Int,
    val lastSeen: Long,
    val messageLoad: Int = 0 // Number of messages being relayed
)

data class RouteScore(
    val nodeId: String,
    val score: Float,
    val estimatedDeliveryTime: Long,
    val batteryImpact: Float
)

class MeshNetworkOptimizer {
    private val _networkNodes = MutableStateFlow<Map<String, NetworkNode>>(emptyMap())
    val networkNodes: StateFlow<Map<String, NetworkNode>> = _networkNodes
    
    private val routingHistory = mutableMapOf<String, MutableList<Long>>() // nodeId -> delivery times
    
    fun updateNode(node: NetworkNode) {
        val currentNodes = _networkNodes.value.toMutableMap()
        currentNodes[node.id] = node
        _networkNodes.value = currentNodes
    }
    
    fun findOptimalRoute(targetNodeId: String, messageSize: Int = 1): List<String> {
        val nodes = _networkNodes.value
        val scores = nodes.values
            .filter { it.id != targetNodeId }
            .map { node -> calculateRouteScore(node, targetNodeId, messageSize) }
            .sortedByDescending { it.score }
        
        return scores.take(3).map { it.nodeId } // Top 3 routes
    }
    
    private fun calculateRouteScore(node: NetworkNode, targetId: String, messageSize: Int): RouteScore {
        // Battery efficiency (higher battery = better score)
        val batteryScore = node.batteryLevel
        
        // Signal strength (stronger signal = better score)
        val signalScore = (node.signalStrength + 100) / 100f // Normalize RSSI
        
        // Load balancing (less loaded nodes = better score)
        val loadScore = 1f / (1f + node.messageLoad * 0.1f)
        
        // Hop count efficiency (fewer hops = better score)
        val hopScore = 1f / (1f + node.hopCount * 0.2f)
        
        // Historical performance
        val historyScore = getHistoricalScore(node.id)
        
        // Combined score with weights
        val totalScore = (batteryScore * 0.3f + 
                         signalScore * 0.25f + 
                         loadScore * 0.2f + 
                         hopScore * 0.15f + 
                         historyScore * 0.1f)
        
        val estimatedTime = estimateDeliveryTime(node)
        val batteryImpact = calculateBatteryImpact(node, messageSize)
        
        return RouteScore(node.id, totalScore, estimatedTime, batteryImpact)
    }
    
    private fun getHistoricalScore(nodeId: String): Float {
        val history = routingHistory[nodeId] ?: return 0.5f
        if (history.isEmpty()) return 0.5f
        
        val avgDeliveryTime = history.average()
        return (1000f / avgDeliveryTime.toFloat()).coerceIn(0f, 1f)
    }
    
    private fun estimateDeliveryTime(node: NetworkNode): Long {
        val baseTime = 100L // Base delivery time in ms
        val signalDelay = (-node.signalStrength * 2).coerceAtLeast(0)
        val hopDelay = node.hopCount * 50L
        val loadDelay = node.messageLoad * 20L
        
        return baseTime + signalDelay + hopDelay + loadDelay
    }
    
    private fun calculateBatteryImpact(node: NetworkNode, messageSize: Int): Float {
        val baseImpact = 0.001f // Base battery impact per message
        val sizeMultiplier = messageSize * 0.0001f
        val signalMultiplier = (-node.signalStrength / 100f) * 0.001f
        
        return baseImpact + sizeMultiplier + signalMultiplier
    }
    
    fun recordDeliveryTime(nodeId: String, deliveryTime: Long) {
        val history = routingHistory.getOrPut(nodeId) { mutableListOf() }
        history.add(deliveryTime)
        
        // Keep only last 10 records
        if (history.size > 10) {
            history.removeAt(0)
        }
    }
    
    fun getNetworkHealth(): Float {
        val nodes = _networkNodes.value.values
        if (nodes.isEmpty()) return 0f
        
        val avgBattery = nodes.map { it.batteryLevel }.average()
        val avgSignal = nodes.map { (it.signalStrength + 100) / 100f }.average()
        val loadBalance = 1f - (nodes.map { it.messageLoad }.maxOrNull() ?: 0) * 0.1f
        
        return ((avgBattery + avgSignal + loadBalance) / 3f).toFloat()
    }
}
