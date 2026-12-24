package com.example.englishreader.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReaderDocumentDao {
    @Query("SELECT * FROM reader_documents ORDER BY createdAt DESC")
    fun getDocuments(): Flow<List<ReaderDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: ReaderDocument): Long

    @Update
    suspend fun update(document: ReaderDocument)

    @Delete
    suspend fun delete(document: ReaderDocument)
}
