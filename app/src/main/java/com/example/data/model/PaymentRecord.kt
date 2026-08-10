package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_records")
data class PaymentRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currency: String = "INR",
    val appName: String,
    val packageName: String,
    val senderName: String? = null,
    val rawText: String,
    val timestamp: Long = System.currentTimeMillis()
)
