package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PaymentRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payment_records ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentRecord>>

    @Query("SELECT * FROM payment_records WHERE timestamp >= :startOfDayTimestamp ORDER BY timestamp DESC")
    fun getTodayPayments(startOfDayTimestamp: Long): Flow<List<PaymentRecord>>

    @Query("SELECT COUNT(*) FROM payment_records WHERE timestamp >= :startOfDayTimestamp")
    fun getTodayCount(startOfDayTimestamp: Long): Flow<Int>

    @Query("SELECT SUM(amount) FROM payment_records WHERE timestamp >= :startOfDayTimestamp")
    fun getTodayTotal(startOfDayTimestamp: Long): Flow<Double?>

    @Query("SELECT * FROM payment_records ORDER BY timestamp DESC LIMIT 1")
    fun getLatestPayment(): Flow<PaymentRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(record: PaymentRecord): Long

    @Query("DELETE FROM payment_records WHERE id = :id")
    suspend fun deletePaymentById(id: Long)

    @Query("DELETE FROM payment_records")
    suspend fun clearAllHistory()
}
