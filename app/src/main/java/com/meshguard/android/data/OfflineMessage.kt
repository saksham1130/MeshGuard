package com.meshguard.android.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "offline_messages")
data class OfflineMessage(
    @PrimaryKey val messageId: String,
    val recipientPermanentKey: String,
    val messageData: String, // JSON serialized ChatMessage
    val timestamp: Date,
    val retryCount: Int = 0,
    val maxRetries: Int = 5
)
