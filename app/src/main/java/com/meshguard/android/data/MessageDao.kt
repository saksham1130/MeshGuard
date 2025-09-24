package com.meshguard.android.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    // Insert a new message into the table
    @Insert
    suspend fun insert(message: Message)

    // Update an existing message
    @Update
    suspend fun update(message: Message)

    // Get a message by its ID
    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: String): Message?

    // Get all messages, ordered by timestamp
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<Message>>

    // Get private messages for a specific peer
    @Query("""
        SELECT * FROM messages
        WHERE (recipientNickname = :peerNickname OR senderPeerId = :peerNickname) AND isPrivate = 1
        ORDER BY timestamp ASC
    """)
    fun getMessagesForPeer(peerNickname: String): Flow<List<Message>>

    // Delete all messages from the table
    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    // Temporarily removed queries that referenced senderPeerId and receiverPeerId
    @Query("""
    SELECT * FROM messages
    WHERE (senderPeerId = :meId AND receiverPeerId = :peerId)
       OR (senderPeerId = :peerId AND receiverPeerId = :meId)
    ORDER BY timestamp ASC
    """)
    fun getConversation(meId: String, peerId: String): Flow<List<Message>>

    @Query("""
    SELECT * FROM messages
    WHERE senderPeerId = :peerId OR receiverPeerId = :peerId
    ORDER BY timestamp ASC
    """)
    fun getMessagesWithPeer(peerId: String): Flow<List<Message>>
}
