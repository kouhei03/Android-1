package com.example.subscriptioncalendar.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records ORDER BY createdAt DESC")
    fun records(): Flow<List<FinanceRecord>>

    @Insert
    suspend fun insert(record: FinanceRecord)

    @Delete
    suspend fun delete(record: FinanceRecord)
}
