package com.example.kanbanboard.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KanbanTaskDao {
    @Query("SELECT * FROM kanban_tasks ORDER BY priority DESC, updatedAt DESC")
    fun getTasks(): Flow<List<KanbanTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: KanbanTask): Long

    @Update
    suspend fun update(task: KanbanTask)

    @Delete
    suspend fun delete(task: KanbanTask)
}
