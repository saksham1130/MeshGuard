package com.meshguard.android.mesh

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.*

class IntelligentMeshRouter {
    
    companion object {
        private const val TAG = "IntelligentMeshRouter"
        private const val MAX_HOPS = 5
        private const val MIN_BATTERY_THRESHOLD = 15
        private const val MIN_SIGNAL_THRESHOLD = -85
    }
    
    data class NodeMetrics(
        val address: String,
        val signalStrength: Int,
        val batteryLevel: Int,
        val reliability: Float, // 0.0 to 1.0
        val latency: Long,
        val lastSeen: Long
    )
    
    data class Route(
        val path: List<String>,
        val totalCost: Float,
        val estimatedLatency: Long,
        val reliability: Float
    )
    
    private val _nodeMetrics = MutableStateFlow<Map<String, NodeMetrics>>(emptyMap())
    val nodeMetrics: StateFlow<Map<String, NodeMetrics>> = _nodeMetrics
    
    private val _activeRoutes = MutableStateFlow<Map<String, Route>>(emptyMap())
    val activeRoutes: StateFlow<Map<String, Route>> = _activeRoutes
    
    fun updateNodeMetrics(address: String, metrics: NodeMetrics) {
        val current = _nodeMetrics.value.toMutableMap()
        current[address] = metrics
        _nodeMetrics.value = current
    }
    
    fun findOptimalRoute(source: String, destination: String, dataSize: Int): Route? {
        val nodes = _nodeMetrics.value
        
        // Filter viable nodes
        val viableNodes = nodes.filter { (_, metrics) ->
            metrics.batteryLevel > MIN_BATTERY_THRESHOLD &&
            metrics.signalStrength > MIN_SIGNAL_THRESHOLD &&
            System.currentTimeMillis() - metrics.lastSeen < 60000 // Seen within 1 minute
        }
        
        if (viableNodes.isEmpty()) return null
        
        // Use Dijkstra's algorithm with custom cost function
        return dijkstraRoute(source, destination, viableNodes, dataSize)
    }
    
    private fun dijkstraRoute(
        source: String, 
        destination: String, 
        nodes: Map<String, NodeMetrics>,
        dataSize: Int
    ): Route? {
        val distances = mutableMapOf<String, Float>()
        val previous = mutableMapOf<String, String?>()
        val unvisited = nodes.keys.toMutableSet()
        
        // Initialize distances
        nodes.keys.forEach { node ->
            distances[node] = if (node == source) 0f else Float.MAX_VALUE
        }
        
        while (unvisited.isNotEmpty()) {
            val current = unvisited.minByOrNull { distances[it] ?: Float.MAX_VALUE } ?: break
            unvisited.remove(current)
            
            if (current == destination) break
            
            // Check neighbors (all other nodes in range)
            nodes.keys.forEach { neighbor ->
                if (neighbor != current && neighbor in unvisited) {
                    val cost = calculateRouteCost(
                        nodes[current]!!,
                        nodes[neighbor]!!,
                        dataSize
                    )
                    
                    val altDistance = (distances[current] ?: Float.MAX_VALUE) + cost
                    if (altDistance < (distances[neighbor] ?: Float.MAX_VALUE)) {
                        distances[neighbor] = altDistance
                        previous[neighbor] = current
                    }
                }
            }
        }
        
        // Reconstruct path
        val path = mutableListOf<String>()
        var current: String? = destination
        
        while (current != null) {
            path.add(0, current)
            current = previous[current]
        }
        
        if (path.isEmpty() || path[0] != source) return null
        
        return Route(
            path = path,
            totalCost = distances[destination] ?: Float.MAX_VALUE,
            estimatedLatency = calculateTotalLatency(path, nodes),
            reliability = calculateRouteReliability(path, nodes)
        )
    }
    
    private fun calculateRouteCost(
        _currentNode: NodeMetrics,
        nextNode: NodeMetrics,
        dataSize: Int
    ): Float {
        // Multi-factor cost calculation
        val signalCost = (100 + nextNode.signalStrength) / 100f // Lower is better
        val batteryCost = (100 - nextNode.batteryLevel) / 100f // Higher battery is better
        val reliabilityCost = 1f - nextNode.reliability // Higher reliability is better
        val latencyCost = nextNode.latency / 1000f // Lower latency is better
        
        // Data size factor - larger data prefers more reliable nodes
        val dataSizeFactor = if (dataSize > 1024) reliabilityCost * 2 else reliabilityCost
        
        return signalCost + batteryCost + dataSizeFactor + latencyCost
    }
    
    private fun calculateTotalLatency(path: List<String>, nodes: Map<String, NodeMetrics>): Long {
        return path.sumOf { address ->
            nodes[address]?.latency ?: 1000L
        }
    }
    
    private fun calculateRouteReliability(path: List<String>, nodes: Map<String, NodeMetrics>): Float {
        if (path.isEmpty()) return 0f
        
        return path.map { address ->
            nodes[address]?.reliability ?: 0.5f
        }.reduce { acc, reliability -> acc * reliability }
    }
    
    fun createParallelRoutes(source: String, destination: String, dataSize: Int): List<Route> {
        val routes = mutableListOf<Route>()
        val usedNodes = mutableSetOf<String>()
        
        // Find up to 3 parallel routes
        repeat(3) {
            val availableNodes = _nodeMetrics.value.filter { (address, _) ->
                address !in usedNodes
            }
            
            if (availableNodes.size < 2) return@repeat
            
            val route = dijkstraRoute(source, destination, availableNodes, dataSize)
            if (route != null) {
                routes.add(route)
                usedNodes.addAll(route.path)
            }
        }
        
        return routes
    }
    
    fun selectBestRouteForData(routes: List<Route>, dataType: String): Route? {
        return when (dataType) {
            "text" -> routes.minByOrNull { it.estimatedLatency } // Fastest for text
            "image", "file" -> routes.maxByOrNull { it.reliability } // Most reliable for files
            "voice" -> routes.minByOrNull { it.totalCost } // Best overall for voice
            else -> routes.minByOrNull { it.totalCost }
        }
    }
    
    fun updateRouteMetrics(routeId: String, success: Boolean, actualLatency: Long) {
        // Update node reliability based on routing success
        val route = _activeRoutes.value[routeId] ?: return
        
        route.path.forEach { nodeAddress ->
            val currentMetrics = _nodeMetrics.value[nodeAddress] ?: return@forEach
            val newReliability = if (success) {
                min(1.0f, currentMetrics.reliability + 0.1f)
            } else {
                max(0.0f, currentMetrics.reliability - 0.2f)
            }
            
            updateNodeMetrics(nodeAddress, currentMetrics.copy(
                reliability = newReliability,
                latency = if (success) actualLatency else currentMetrics.latency + 500
            ))
        }
        
        Log.d(TAG, "Updated route metrics: success=$success, latency=${actualLatency}ms")
    }
}
