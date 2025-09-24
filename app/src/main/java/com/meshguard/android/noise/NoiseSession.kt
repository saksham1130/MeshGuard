package com.meshguard.android.noise

import android.util.Log

class NoiseSession(val peerId: String) {

    companion object {
        private const val TAG = "NoiseSession"
    }

    private var isActive = false

    init {
        Log.d(TAG, "NoiseSession for $peerId initialized (placeholder).")
    }

    fun startSession() {
        isActive = true
        Log.d(TAG, "Session started for $peerId (placeholder).")
    }

    fun endSession() {
        isActive = false
        Log.d(TAG, "Session ended for $peerId (placeholder).")
    }

    fun isSessionActive(): Boolean {
        return isActive
    }
}
