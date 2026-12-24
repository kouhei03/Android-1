package com.example.publicfacilitymap.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelDao {
    @Query("SELECT * FROM travel_records ORDER BY createdAt DESC")
    fun records(): Flow<List<TravelRecord>>
    @Insert
    suspend fun insert(record: TravelRecord)
    @Delete
    suspend fun delete(record: TravelRecord)
}
