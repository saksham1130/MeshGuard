package com.meshguard.android.mesh

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.meshguard.android.protocol.RoutedPacket
import com.meshguard.android.protocol.BinaryProtocol
import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.data.PeerManager // Corrected import for PeerManager
import com.meshguard.android.model.MeshGuardMessage

class PacketRelayManager(
    private val context: Context,
    private val broadcaster: BluetoothPacketBroadcaster,
    private val peerManager: PeerManager,
    private val messageHandler: MessageHandler,
    val myPeerID: String,
    private var packetProcessor: PacketProcessor? = null
) : PacketRelayer, PacketSender {

    private val gson = Gson()
    
    // Initialize optimization systems
    private val bleScanner = BLEBeaconScanner(context)
    private val meshHopper = BluetoothMeshHopper(context, bleScanner)
    private val ble5Optimizer = BLE5OptimizationManager(context)
    private val intelligentRouter = IntelligentMeshRouter()
    private val dataOptimizer = DataOptimizer()
    private val cacheManager = SmartCacheManager(context)

    companion object {
        private const val TAG = "PacketRelayManager"
    }
    
    init {
        // Start scanning for all Bluetooth devices as potential hops
        bleScanner.startScanning()
        Log.d(TAG, "Advanced Bluetooth mesh optimization initialized")
    }

    fun setPacketProcessor(processor: PacketProcessor) {
        this.packetProcessor = processor
    }

    fun start() {
        broadcaster.startScanning { packetData ->
            handleIncomingPacket(packetData)
        }
    }

    fun handleIncomingPacket(packetData: ByteArray) {
        try {
            val routedPacket = BinaryProtocol.decodeRoutedPacket(packetData) ?: return

            Log.d(TAG, "Received routed packet: ${routedPacket.packet.messageId} from ${routedPacket.sourcePeerID} to ${routedPacket.destinationPeerID} TTL: ${routedPacket.packet.ttl}")

            // Check if the packet is for this device
            if (routedPacket.destinationPeerID == myPeerID) {
                Log.d(TAG, "Packet is for me. Handling with MessageHandler.")
                // The 'isPrivate' flag would ideally be part of the packet's metadata.
                // For now, we'll infer it based on the packet type.
                val isPrivate = routedPacket.packet is MeshGuardMessage
                messageHandler.handleMessage(routedPacket.packet, routedPacket.sourcePeerID, isPrivate)
            } else {
                // If not for me, pass to PacketProcessor for relaying
                Log.d(TAG, "Packet is not for me. Processing for relay.")
                packetProcessor?.processPacket(routedPacket)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error handling incoming packet: ${e.message}", e)
        }
    }

    override fun relayPacket(packet: AbstractMeshGuardPacket) {
        // This function is called by PacketProcessor after TTL decrement and cache check
        // It should re-encode the packet and broadcast it.
        val routedPacket = when (packet) {
            is RoutedPacket -> packet
            else -> {
                Log.e(TAG, "Attempted to relay a non-routed packet type: ${packet::class.simpleName}")
                return
            }
        }

        Log.d(TAG, "Relaying packet: ${routedPacket.packet.messageId} from ${routedPacket.sourcePeerID} to ${routedPacket.destinationPeerID} with new TTL: ${routedPacket.packet.ttl}")
        val encodedPacket = BinaryProtocol.encodeRoutedPacket(routedPacket)
        if (encodedPacket != null) {
            broadcaster.startBroadcasting(encodedPacket)
        } else {
            Log.e(TAG, "Failed to encode routed packet for relay.")
        }
    }

    override fun sendPacket(packet: AbstractMeshGuardPacket, destinationPeerID: String) {
        if (destinationPeerID == com.meshguard.android.BROADCAST_PEER_ID) {
            Log.d(TAG, "Processing broadcast packet: ${packet.messageId}")
            val allPeers = peerManager.getPeerNicknames().keys
            for (peerId in allPeers) {
                if (peerId != myPeerID) { // Don't send to self
                    val routedPacket = RoutedPacket(
                        sourcePeerID = myPeerID,
                        destinationPeerID = peerId,
                        packet = packet,
                        isPrivate = false
                    )
                    packetProcessor?.processPacket(routedPacket)
                }
            }
        } else {
            val routedPacket = RoutedPacket(
                sourcePeerID = myPeerID,
                destinationPeerID = destinationPeerID,
                packet = packet,
                isPrivate = true
            )
            Log.d(TAG, "Initiating send for routed packet: ${routedPacket.packet.messageId} to ${routedPacket.destinationPeerID}")
            packetProcessor?.processPacket(routedPacket)
        }
    }
    
    fun getAvailableBluetoothHops(): List<BLEDevice> {
        return meshHopper.getAvailableHops()
    }
    
    fun routeViaBluetooth(message: String, targetAddress: String): Boolean {
        return meshHopper.routeMessageThroughHops(message, targetAddress)
    }
    
    fun sendOptimizedMessage(
        message: String,
        destinationPeerID: String,
        dataType: String = "text",
        priority: Int = 5
    ) {
        Log.d(TAG, "Sending optimized message to $destinationPeerID")
        
        // 1. Optimize data based on type
        val optimizedData = when (dataType) {
            "text" -> dataOptimizer.optimizeTextMessage(message)
            "image" -> dataOptimizer.optimizeImageData(message.toByteArray())
            "voice" -> dataOptimizer.optimizeVoiceData(message.toByteArray())
            else -> dataOptimizer.optimizeTextMessage(message)
        }
        
        Log.d(TAG, "Data optimized: ${optimizedData.originalSize} -> ${optimizedData.compressedSize} bytes (${(optimizedData.compressionRatio * 100).toInt()}%)")
        
        // 2. Find optimal route
        val route = intelligentRouter.findOptimalRoute(myPeerID, destinationPeerID, optimizedData.compressedSize)
        
        if (route != null) {
            Log.d(TAG, "Found route with ${route.path.size} hops, reliability: ${route.reliability}")
            
            // 3. Send via optimal route
            sendViaOptimalRoute(optimizedData, route, dataType, priority)
        } else {
            // 4. Cache for later if no route available
            Log.d(TAG, "No route available, caching message")
            cacheManager.cacheMessage(
                messageId = "msg_${System.currentTimeMillis()}",
                destinationId = destinationPeerID,
                data = optimizedData.data,
                dataType = dataType,
                priority = priority
            )
        }
    }
    
    private fun sendViaOptimalRoute(
        optimizedData: DataOptimizer.OptimizedData,
        route: IntelligentMeshRouter.Route,
        dataType: String,
        priority: Int
    ) {
        // Get BLE optimization profile
        val distance = estimateRouteDistance(route)
        val profile = ble5Optimizer.getOptimalProfile(distance, optimizedData.compressedSize, 80) // Assume 80% battery
        
        Log.d(TAG, "Using BLE profile: PHY=${profile.phy}, MTU=${profile.mtu}")
        
        // Send chunks in parallel if multiple routes available
        val parallelRoutes = intelligentRouter.createParallelRoutes(myPeerID, route.path.last(), optimizedData.compressedSize)
        
        if (parallelRoutes.size > 1 && optimizedData.chunks.size > 1) {
            sendChunksInParallel(optimizedData.chunks, parallelRoutes, profile)
        } else {
            sendChunksSequentially(optimizedData.chunks, route, profile)
        }
    }
    
    private fun sendChunksInParallel(
        chunks: List<DataOptimizer.DataChunk>,
        routes: List<IntelligentMeshRouter.Route>,
        profile: BLE5OptimizationManager.OptimizationProfile
    ) {
        Log.d(TAG, "Sending ${chunks.size} chunks via ${routes.size} parallel routes")
        
        chunks.forEachIndexed { index, chunk ->
            val routeIndex = index % routes.size
            val route = routes[routeIndex]
            
            // Send chunk via specific route
            sendChunkViaRoute(chunk, route, profile)
        }
    }
    
    private fun sendChunksSequentially(
        chunks: List<DataOptimizer.DataChunk>,
        route: IntelligentMeshRouter.Route,
        profile: BLE5OptimizationManager.OptimizationProfile
    ) {
        Log.d(TAG, "Sending ${chunks.size} chunks sequentially via route")
        
        chunks.forEach { chunk ->
            sendChunkViaRoute(chunk, route, profile)
        }
    }
    
    private fun sendChunkViaRoute(
        chunk: DataOptimizer.DataChunk,
        route: IntelligentMeshRouter.Route,
        profile: BLE5OptimizationManager.OptimizationProfile
    ) {
        // Create optimized packet for this chunk
        val routedPacket = RoutedPacket(
            packet = MeshGuardMessage(
                messageId = "${chunk.id}_${chunk.index}",
                sender = myPeerID,
                content = String(chunk.data, Charsets.ISO_8859_1), // Binary safe encoding
                timestamp = java.util.Date(),
                isRelay = false,
                senderPeerID = myPeerID
            ),
            sourcePeerID = myPeerID,
            destinationPeerID = route.path.last(),
            isPrivate = true
        )
        
        // Process with optimization settings
        packetProcessor?.processPacket(routedPacket)
    }
    
    private fun estimateRouteDistance(route: IntelligentMeshRouter.Route): Float {
        // Estimate total distance based on hop count and signal strengths
        return route.path.size * 50f // Assume 50m per hop average
    }
    
    fun processRetryableMessages() {
        val retryableMessages = cacheManager.getRetryableMessages()
        
        retryableMessages.forEach { cachedMessage ->
            Log.d(TAG, "Retrying cached message ${cachedMessage.id}")
            
            val route = intelligentRouter.findOptimalRoute(
                myPeerID, 
                cachedMessage.destinationId, 
                cachedMessage.data.size
            )
            
            if (route != null) {
                // Convert cached data back to optimized format for sending
                val chunks = dataOptimizer.createChunks(cachedMessage.data, cachedMessage.id)
                val optimizedData = DataOptimizer.OptimizedData(
                    data = cachedMessage.data,
                    originalSize = cachedMessage.data.size,
                    compressedSize = cachedMessage.data.size,
                    compressionRatio = 1f,
                    chunks = chunks
                )
                
                sendViaOptimalRoute(optimizedData, route, cachedMessage.dataType, cachedMessage.priority)
                cacheManager.markMessageSent(cachedMessage.id)
            } else {
                cacheManager.markMessageFailed(cachedMessage.id)
            }
        }
    }
    
    fun cleanup() {
        bleScanner.stopScanning()
        cacheManager.cleanupCache()
    }
}