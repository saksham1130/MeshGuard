package com.meshguard.android.crypto.noise

data class NoiseSession(
    val peerID: String,
    var aeadEncrypt: Any? = null,
    var aeadDecrypt: Any? = null,
    var state: NoiseSessionState
) {
    enum class NoiseSessionState {
        STATE_DISCONNECTED,
        STATE_HANDSHAKE,
        STATE_TRANSPORT
    }
}