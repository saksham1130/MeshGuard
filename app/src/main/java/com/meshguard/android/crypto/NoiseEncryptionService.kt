package com.meshguard.android.crypto

import android.content.Context
import java.util.concurrent.ConcurrentHashMap
import android.util.Log
import com.meshguard.android.util.toHexString
import com.meshguard.android.crypto.noise.NoiseSession

class NoiseEncryptionService(private val context: Context) {

    private val sessions = ConcurrentHashMap<String, NoiseSession>()

    var onPeerAuthenticated: ((String, String) -> Unit)? = null
    var onHandshakeRequired: ((String) -> Unit)? = null

    init {
        Log.d(TAG, "NoiseEncryptionService initialized (dummy).")
    }

    fun getStaticPublicKeyData(): ByteArray {
        return "DUMMY_PUBLIC_KEY".toByteArray(Charsets.UTF_8)
    }

    fun clearPersistentIdentity() {
        sessions.clear()
        Log.d(TAG, "Persistent identity cleared (dummy).")
    }

    fun encrypt(data: ByteArray, peerID: String): ByteArray? {
        Log.d(TAG, "Encrypting data for $peerID (dummy).")
        return data
    }

    fun decrypt(data: ByteArray, peerID: String): ByteArray? {
        Log.d(TAG, "Decrypting data from $peerID (dummy).")
        return data
    }

    fun hasEstablishedSession(peerID: String): Boolean {
        return sessions[peerID]?.state == NoiseSession.NoiseSessionState.STATE_TRANSPORT
    }

    fun getSessionState(peerID: String): NoiseSession.NoiseSessionState {
        return sessions[peerID]?.state ?: NoiseSession.NoiseSessionState.STATE_DISCONNECTED
    }

    fun getPeerFingerprint(peerID: String): ByteArray? {
        return "DUMMY_FINGERPRINT_${peerID}".toByteArray(Charsets.UTF_8)
    }

    @Suppress("UNUSED_PARAMETER")
    fun initiateHandshake(peerID: String, _recipientPublicKey: ByteArray): ByteArray? {
        Log.d(TAG, "Initiating handshake for $peerID (dummy).")
        sessions[peerID] = NoiseSession(peerID, null, null, state = NoiseSession.NoiseSessionState.STATE_TRANSPORT)
        onPeerAuthenticated?.invoke(peerID, getPeerFingerprint(peerID)?.toHexString() ?: "")
        return "DUMMY_HANDSHAKE_DATA".toByteArray(Charsets.UTF_8)
    }

    @Suppress("UNUSED_PARAMETER")
    fun processHandshakeMessage(_data: ByteArray, peerID: String): ByteArray? {
        Log.d(TAG, "Processing handshake message from $peerID (dummy).")
        sessions[peerID] = NoiseSession(peerID, null, null, state = NoiseSession.NoiseSessionState.STATE_TRANSPORT)
        onPeerAuthenticated?.invoke(peerID, getPeerFingerprint(peerID)?.toHexString() ?: "")
        return null
    }

    fun removePeer(peerID: String) {
        sessions.remove(peerID)
        Log.d(TAG, "Removed session for $peerID (dummy).")
    }

    fun updatePeerIDMapping(oldPeerID: String?, newPeerID: String, fingerprint: String) {
        oldPeerID?.let { sessions.remove(it) }
        // Dummy implementation: just update the session with the new peer ID
        val session = sessions.entries.find { it.key == fingerprint }?.value
        if (session != null) {
            sessions.remove(session.peerID)
            sessions[newPeerID] = session.copy(peerID = newPeerID)
        }
        Log.d(TAG, "Updated peer ID mapping for $oldPeerID to $newPeerID (dummy).")
    }

    fun getIdentityFingerprint(): String {
        return "DUMMY_IDENTITY_FINGERPRINT"
    }

    fun shutdown() {
        sessions.clear()
        Log.d(TAG, "NoiseEncryptionService shut down (dummy).")
    }

    @Suppress("UNUSED_PARAMETER")
    fun setChannelPassword(_password: String, _channel: String) {
        Log.w(TAG, "setChannelPassword not yet fully implemented (dummy).")
    }

    @Suppress("UNUSED_PARAMETER")
    fun encryptChannelMessage(_message: String, _channel: String): ByteArray? {
        Log.w(TAG, "encryptChannelMessage not yet fully implemented (dummy).")
        return null
    }

    @Suppress("UNUSED_PARAMETER")
    fun decryptChannelMessage(_encryptedData: ByteArray, _channel: String): String? {
        Log.w(TAG, "decryptChannelMessage not yet fully implemented (dummy).")
        return null
    }

    @Suppress("UNUSED_PARAMETER")
    fun removeChannelPassword(_channel: String) {
        Log.w(TAG, "removeChannelPassword not yet fully implemented (dummy).")
    }

    fun getEstablishedPeers(): List<String> {
        return sessions.keys.toList()
    }

    fun getSessionsNeedingRekey(): List<String> {
        Log.w(TAG, "getSessionsNeedingRekey not yet fully implemented (dummy).")
        return emptyList()
    }

    fun initiateRekey(peerID: String): ByteArray? {
        Log.d(TAG, "Initiating rekey for $peerID (dummy).")
        return null
    }

    companion object {
        private const val TAG = "NoiseEncryptionService"
    }
}