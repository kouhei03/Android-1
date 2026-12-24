package com.example.dailyphrase.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhraseDao {
    @Query("SELECT * FROM phrases ORDER BY shownDate DESC")
    fun getPhrases(): Flow<List<Phrase>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(phrase: Phrase): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(phrases: List<Phrase>)
    @Query("SELECT COUNT(*) FROM phrases")
    suspend fun count(): Int
    @Update
    suspend fun update(phrase: Phrase)
    @Delete
    suspend fun delete(phrase: Phrase)
}
