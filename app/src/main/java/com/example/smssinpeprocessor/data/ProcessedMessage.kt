package com.example.smssinpeprocessor.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "processed_messages")
data class ProcessedMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: String,
    val amount: String,
    val reference: String,
    val success: Boolean,
    val resultMessage: String,
    val timestamp: Long
)
