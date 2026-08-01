package com.example.smssinpeprocessor.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ProcessedMessageDao {

    @Insert
    suspend fun insert(message: ProcessedMessage)

    @Query("SELECT * FROM processed_messages ORDER BY timestamp DESC")
    suspend fun getAll(): List<ProcessedMessage>
}
