package com.meshguard.android.mesh

import android.util.Log
import android.content.Context
import com.meshguard.android.data.MessageDao
import com.meshguard.android.data.PeerDao
import com.meshguard.android.identity.SecureIdentityStateManager
import com.meshguard.android.noise.NoiseSessionManager
import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.protocol.RoutedPacket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class PacketProcessor(
    private val context: Context,
    private val messageDao: MessageDao,
    private val peerDao: PeerDao,
    private val noiseSessionManager: NoiseSessionManager,
    private val secureIdentityStateManager: SecureIdentityStateManager,
    private val fragmentManager: FragmentManager,
    private val messageHandler: MessageHandler,
    private val peerFingerprintManager: PeerFingerprintManager,
    private val packetRelayer: PacketRelayer,
) {

    private val processedMessageIds = ConcurrentHashMap<String, Long>()
    private val cleanupScheduler = Executors.newSingleThreadScheduledExecutor()



    init {
        // Schedule cleanup of old message IDs every hour
        cleanupScheduler.scheduleAtFixedRate({
            cleanupOldMessageIds()
        }, 1, 1, TimeUnit.HOURS)
    }


    fun processPacket(packet: AbstractMeshGuardPacket) {
        if (isPacketAlreadyProcessed(packet.messageId)) {
            Log.d(TAG, "Discarding already processed packet: ${packet.messageId}")
            return
        }

        if (packet.ttl <= 0) {
            Log.d(TAG, "Discarding packet with TTL <= 0: ${packet.messageId}")
            return
        }

        // Mark packet as processed
        markPacketAsProcessed(packet.messageId)

        // Decrement TTL and relay
        val newTtl = packet.ttl - 1
        Log.d(TAG, "Processing packet ${packet.messageId}, new TTL: $newTtl")

        // Create a new packet with decremented TTL. This assumes packets are immutable data classes.
        // If not, a copy method or direct modification would be needed.
        val packetToRelay = when (packet) {
            is RoutedPacket -> packet.copy(packet = packet.packet.copy(ttl = newTtl))
            else -> packet.copy(ttl = newTtl) // This will require all AbstractMeshGuardPacket implementations to have a copy method with ttl
        }

        // Relay the packet
        packetRelayer.relayPacket(packetToRelay)
    }

    private fun isPacketAlreadyProcessed(messageId: String): Boolean {
        // Consider a packet processed if it's in the map and not too old
        val timestamp = processedMessageIds[messageId]
        return timestamp != null && (System.currentTimeMillis() - timestamp < MESSAGE_ID_RETENTION_TIME_MS)
    }

    private fun markPacketAsProcessed(messageId: String) {
        processedMessageIds[messageId] = System.currentTimeMillis()
    }

    private fun cleanupOldMessageIds() {
        val cutoffTime = System.currentTimeMillis() - MESSAGE_ID_RETENTION_TIME_MS
        processedMessageIds.entries.removeIf { it.value < cutoffTime }
        Log.d(TAG, "Cleaned up old message IDs. Current cache size: ${processedMessageIds.size}")
    }

    fun shutdown() {
        cleanupScheduler.shutdown()
        Log.d(TAG, "PacketProcessor shutdown.")
    }

    companion object {
        private const val TAG = "PacketProcessor"
        private const val MESSAGE_ID_RETENTION_TIME_MS = 10 * 60 * 1000L // 10 minutes
    }
}