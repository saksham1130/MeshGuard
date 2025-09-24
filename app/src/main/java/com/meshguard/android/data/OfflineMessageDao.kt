package com.meshguard.android.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.meshguard.android.data.OfflineMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineMessageDao {
    @Query("SELECT * FROM offline_messages WHERE recipientPermanentKey = :recipientKey")
    suspend fun getMessagesForRecipient(recipientKey: String): List<OfflineMessage>
    
    @Query("SELECT * FROM offline_messages")
    fun getAllOfflineMessages(): Flow<List<OfflineMessage>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: OfflineMessage)
    
    @Delete
    suspend fun deleteMessage(message: OfflineMessage)
    
    @Query("UPDATE offline_messages SET retryCount = retryCount + 1 WHERE messageId = :messageId")
    suspend fun incrementRetryCount(messageId: String)
    
    @Query("DELETE FROM offline_messages WHERE retryCount >= maxRetries")
    suspend fun deleteFailedMessages()
}
