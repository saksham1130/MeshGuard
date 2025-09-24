package com.meshguard.android.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String,
    val text: String,
    val timestamp: Long,
    val senderPeerId: String? = null,
    val receiverPeerId: String? = null,
    val recipientNickname: String? = null,
    val deliveryStatus: String? = null,
    val isPrivate: Boolean = false
)