package com.meshguard.android.mesh

import android.util.Log
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages the mapping between peer IDs and their cryptographic fingerprints.
 * This is a centralized manager to ensure consistency across the app.
 */
class PeerFingerprintManager private constructor() {

    private val peerIDToFingerprint = ConcurrentHashMap<String, String>()
    private val fingerprintToPeerID = ConcurrentHashMap<String, String>()

    companion object {
        private const val TAG = "PeerFingerprintManager"

        @Volatile
        private var INSTANCE: PeerFingerprintManager? = null

        fun getInstance(): PeerFingerprintManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PeerFingerprintManager().also { INSTANCE = it }
            }
        }
    }

    fun addPeerFingerprint(peerID: String, fingerprint: String) {
        peerIDToFingerprint[peerID] = fingerprint
        fingerprintToPeerID[fingerprint] = peerID
        Log.d(TAG, "Added peer fingerprint: $peerID -> $fingerprint")
    }

    fun removePeerFingerprint(peerID: String) {
        val fingerprint = peerIDToFingerprint.remove(peerID)
        if (fingerprint != null) {
            fingerprintToPeerID.remove(fingerprint)
            Log.d(TAG, "Removed peer fingerprint: $peerID -> $fingerprint")
        }
    }

    fun getFingerprintForPeer(peerID: String): String? {
        return peerIDToFingerprint[peerID]
    }

    fun getPeerIDForFingerprint(fingerprint: String): String? {
        return fingerprintToPeerID[fingerprint]
    }

    fun getAllPeerFingerprints(): Map<String, String> {
        return peerIDToFingerprint
    }

    fun clearAllFingerprints() {
        peerIDToFingerprint.clear()
        fingerprintToPeerID.clear()
        Log.d(TAG, "Cleared all peer fingerprints.")
    }
}