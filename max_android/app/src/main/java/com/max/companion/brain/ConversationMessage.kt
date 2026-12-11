package com.max.companion.brain

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_history")
data class ConversationMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user" or "max"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
