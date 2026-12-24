package com.example.pdfannotation.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PdfNoteDao {
    @Query("SELECT * FROM pdf_notes ORDER BY updatedAt DESC")
    fun getNotes(): Flow<List<PdfNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PdfNote): Long
    @Update suspend fun update(note: PdfNote)
    @Delete suspend fun delete(note: PdfNote)
}
