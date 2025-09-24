package com.meshguard.android.data

import android.util.Log
import java.util.concurrent.ConcurrentHashMap

class PeerManager {

    private val peerNicknames = ConcurrentHashMap<String, String>()
    private val peerPublicKeys = ConcurrentHashMap<String, ByteArray>() // peerID to public key

    companion object {
        private const val TAG = "PeerManager"
    }

    fun addPeer(peerID: String, nickname: String, publicKey: ByteArray? = null) {
        peerNicknames[peerID] = nickname
        publicKey?.let { peerPublicKeys[peerID] = it }
        Log.d(TAG, "Added peer: $peerID ($nickname)")
    }

    fun removePeer(peerID: String) {
        peerNicknames.remove(peerID)
        peerPublicKeys.remove(peerID)
        Log.d(TAG, "Removed peer: $peerID")
    }

    fun getPeerNickname(peerID: String): String? {
        return peerNicknames[peerID]
    }

    fun getPeerNicknames(): Map<String, String> {
        return peerNicknames
    }

    fun getPeerPublicKey(peerID: String): ByteArray? {
        return peerPublicKeys[peerID]
    }

    fun updatePeerPublicKey(peerID: String, publicKey: ByteArray) {
        peerPublicKeys[peerID] = publicKey
        Log.d(TAG, "Updated public key for peer: $peerID")
    }

    fun clearAllPeers() {
        peerNicknames.clear()
        peerPublicKeys.clear()
        Log.d(TAG, "Cleared all peer data.")
    }
}