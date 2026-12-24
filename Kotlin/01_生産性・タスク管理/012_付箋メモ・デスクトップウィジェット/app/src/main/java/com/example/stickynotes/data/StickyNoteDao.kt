package com.example.stickynotes.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StickyNoteDao {
    @Query("SELECT * FROM sticky_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun getNotes(): Flow<List<StickyNote>>

    @Query("SELECT * FROM sticky_notes ORDER BY isPinned DESC, updatedAt DESC LIMIT 1")
    suspend fun getWidgetNote(): StickyNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: StickyNote): Long

    @Update
    suspend fun update(note: StickyNote)

    @Delete
    suspend fun delete(note: StickyNote)
}
