package com.example.app042.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM app_records ORDER BY createdAt DESC")
    fun records(): Flow<List<AppRecord>>
    @Insert
    suspend fun insert(record: AppRecord)
    @Delete
    suspend fun delete(record: AppRecord)
}
