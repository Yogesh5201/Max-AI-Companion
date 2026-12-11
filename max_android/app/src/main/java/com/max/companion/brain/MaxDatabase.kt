package com.max.companion.brain

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ConversationMessage::class], version = 1, exportSchema = false)
abstract class MaxDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao

    companion object {
        @Volatile
        private var INSTANCE: MaxDatabase? = null

        fun getDatabase(context: Context): MaxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaxDatabase::class.java,
                    "max_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
