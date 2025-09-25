@file:OptIn(ExperimentalStdlibApi::class)
package com.meshguard.android.crypto

import android.content.Context
import android.util.Log
import java.util.concurrent.ConcurrentHashMap

class EncryptionService(private val context: Context) {
    
    companion object {
        private const val TAG = "EncryptionService"
    }
    
    private val noiseService: NoiseEncryptionService = NoiseEncryptionService(context)
    private val establishedSessions = ConcurrentHashMap<String, String>()
    
    var onSessionEstablished: ((String) -> Unit)? = null
    var onSessionLost: ((String) -> Unit)? = null
    var onHandshakeRequired: ((String) -> Unit)? = null
    
    init {
        noiseService.onPeerAuthenticated = { peerID, fingerprint ->
            Log.d(TAG, "✅ Noise session established with $peerID, fingerprint: ${fingerprint.take(16)}...")
            establishedSessions[peerID] = fingerprint
            onSessionEstablished?.invoke(peerID)
        }
        
        noiseService.onHandshakeRequired = { peerID ->
            Log.d(TAG, "🤝 Handshake required for $peerID")
            onHandshakeRequired?.invoke(peerID)
        }
    }
    
    fun getCombinedPublicKeyData(): ByteArray {
        // return noiseService.getStaticPublicKeyData() // Commented out
        return ByteArray(0) // Dummy
    }
    
    fun getStaticPublicKey(): ByteArray? {
        return noiseService.getStaticPublicKeyData()
    }
    
    fun getSigningPublicKey(): ByteArray? {
        return noiseService.getStaticPublicKeyData()
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun signData(_data: ByteArray): ByteArray? {
        return ByteArray(64)
    }
    
    fun addPeerPublicKey(peerID: String, publicKeyData: ByteArray) {
        Log.d(TAG, "Legacy addPeerPublicKey called for $peerID with ${publicKeyData.size} bytes")
        if (!hasEstablishedSession(peerID)) {
            Log.d(TAG, "No Noise session with $peerID, initiating handshake")
            initiateHandshake(peerID)
        }
    }
    
    fun getPeerIdentityKey(peerID: String): ByteArray? {
        return noiseService.getPeerFingerprint(peerID)
    }
    
    fun clearPersistentIdentity() {
        noiseService.clearPersistentIdentity()
        establishedSessions.clear()
    }
    
    fun encrypt(data: ByteArray, peerID: String): ByteArray {
        val encrypted = noiseService.encrypt(data, peerID)
        if (encrypted == null) {
            throw Exception("Failed to encrypt for $peerID")
        }
        return encrypted
    }
    
    fun decrypt(data: ByteArray, peerID: String): ByteArray {
        val decrypted = noiseService.decrypt(data, peerID)
        if (decrypted == null) {
            throw Exception("Failed to decrypt from $peerID")
        }
        return decrypted
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun sign(_data: ByteArray): ByteArray {
        return ByteArray(0)
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun verify(_signature: ByteArray, _data: ByteArray, peerID: String): Boolean {
        return hasEstablishedSession(peerID)
    }
    
    fun hasEstablishedSession(peerID: String): Boolean {
        return noiseService.hasEstablishedSession(peerID)
    }
    
    fun getSessionState(peerID: String): com.meshguard.android.crypto.noise.NoiseSession.NoiseSessionState {
        return noiseService.getSessionState(peerID)
    }
    
    fun shouldShowEncryptionIcon(peerID: String): Boolean {
        return hasEstablishedSession(peerID)
    }
    
    fun getPeerFingerprint(peerID: String): String? {
        return noiseService.getPeerFingerprint(peerID)?.toHexString()
    }
    
    fun getCurrentPeerID(fingerprint: String): String? {
        // return noiseService.getPeerID(fingerprint.toByteArray(Charsets.UTF_8)) // Commented out
        return null // Placeholder
    }
    
    fun initiateHandshake(peerID: String): ByteArray? {
        Log.d(TAG, "🤝 Initiating Noise handshake with $peerID")
        return noiseService.initiateHandshake(peerID, ByteArray(0))
    }
    
    fun processHandshakeMessage(data: ByteArray, peerID: String): ByteArray? {
        Log.d(TAG, "🤝 Processing handshake message from $peerID")
        return noiseService.processHandshakeMessage(data, peerID)
    }
    
    fun removePeer(peerID: String) {
        establishedSessions.remove(peerID)
        noiseService.removePeer(peerID)
        onSessionLost?.invoke(peerID)
        Log.d(TAG, "🗑️ Removed session for $peerID")
    }
    
    @Suppress("UNUSED_PARAMETER")
    fun updatePeerIDMapping(oldPeerID: String?, newPeerID: String, _fingerprint: String) {
        oldPeerID?.let { establishedSessions.remove(it) }
        establishedSessions[newPeerID] = fingerprint
        noiseService.updatePeerIDMapping(oldPeerID, newPeerID, fingerprint)
    }
    
    fun setChannelPassword(password: String, channel: String) {
        noiseService.setChannelPassword(password, channel)
    }
    
    fun encryptChannelMessage(message: String, channel: String): ByteArray? {
        return noiseService.encryptChannelMessage(message, channel)
    }
    
    fun decryptChannelMessage(encryptedData: ByteArray, channel: String): String? {
        return noiseService.decryptChannelMessage(encryptedData, channel)
    }
    
    fun removeChannelPassword(channel: String) {
        noiseService.removeChannelPassword(channel)
    }
    
    fun getEstablishedPeers(): List<String> {
        return establishedSessions.keys.toList()
    }
    
    fun getSessionsNeedingRekey(): List<String> {
        return noiseService.getSessionsNeedingRekey()
    }
    
    fun initiateRekey(peerID: String): ByteArray? {
        Log.d(TAG, "🔄 Initiating rekey for $peerID")
        establishedSessions.remove(peerID)
        return noiseService.initiateRekey(peerID)
    }
    
    fun getIdentityFingerprint(): String {
        return noiseService.getIdentityFingerprint()
    }
    
    fun getDebugInfo(): String = buildString {
        appendLine("=== EncryptionService Debug ===")
        appendLine("Established Sessions: ${establishedSessions.size}")
        appendLine("Our Fingerprint: ${getIdentityFingerprint().take(16)}...")
        
        if (establishedSessions.isNotEmpty()) {
            appendLine("Active Encrypted Sessions:")
            establishedSessions.forEach { (peerID, fingerprint) ->
                appendLine("  $peerID -> ${fingerprint.take(16)}...")
            }
        }
        
        appendLine("")
        // appendLine(noiseService.toString()) // Include NoiseService state // Commented out
        appendLine("NoiseService state (dummy).")
    }
    
    fun shutdown() {
        establishedSessions.clear()
        noiseService.shutdown()
        Log.d(TAG, "🔌 EncryptionService shut down")
    }
}