package com.example.phrasebook.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationPhraseDao {
    @Query("SELECT * FROM translation_phrases ORDER BY isFavorite DESC, id DESC")
    fun getPhrases(): Flow<List<TranslationPhrase>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(phrase: TranslationPhrase): Long
    @Update suspend fun update(phrase: TranslationPhrase)
    @Delete suspend fun delete(phrase: TranslationPhrase)
    @Query("SELECT COUNT(*) FROM translation_phrases") suspend fun count(): Int
}
