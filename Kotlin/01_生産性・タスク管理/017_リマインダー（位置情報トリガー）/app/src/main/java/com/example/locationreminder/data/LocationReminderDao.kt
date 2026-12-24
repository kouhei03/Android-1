package com.example.locationreminder.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationReminderDao {
    @Query("SELECT * FROM location_reminders ORDER BY createdAt DESC")
    fun getReminders(): Flow<List<LocationReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: LocationReminder): Long

    @Update
    suspend fun update(reminder: LocationReminder)

    @Delete
    suspend fun delete(reminder: LocationReminder)
}
