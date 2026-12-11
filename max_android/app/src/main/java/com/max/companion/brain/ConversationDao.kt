package com.max.companion.brain

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ConversationDao {
    @Insert
    suspend fun insert(message: ConversationMessage)

    @Query("SELECT * FROM conversation_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(limit: Int): List<ConversationMessage>
    
    @Query("DELETE FROM conversation_history")
    suspend fun clearHistory()
}
