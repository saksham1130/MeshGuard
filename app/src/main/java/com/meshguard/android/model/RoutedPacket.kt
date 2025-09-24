package com.meshguard.android.model

import com.meshguard.android.protocol.MeshGuardPacket

data class RoutedPacket(
    val packet: MeshGuardPacket,
    val sourcePeerID: String,
    val destinationPeerID: String? = null, // Null for public messages
    var hopCount: Int = 0,
    val maxHops: Int = 5, // Default max hops
    val isPrivate: Boolean = false,
    val originalMessageId: String // To track messages across hops
)
