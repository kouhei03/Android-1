package com.example.deadlinecountdown.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadlineDao {
    @Query("SELECT * FROM deadlines ORDER BY dueAtMillis ASC")
    fun getDeadlines(): Flow<List<Deadline>>

    @Query("SELECT * FROM deadlines WHERE dueAtMillis >= :now ORDER BY dueAtMillis ASC LIMIT 1")
    suspend fun getNextUpcoming(now: Long): Deadline?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deadline: Deadline): Long

    @Update
    suspend fun update(deadline: Deadline)

    @Delete
    suspend fun delete(deadline: Deadline)
}
