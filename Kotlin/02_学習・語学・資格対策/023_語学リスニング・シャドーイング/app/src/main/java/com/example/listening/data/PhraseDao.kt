package com.example.listening.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhraseDao {
    @Query("SELECT * FROM phrases ORDER BY id") fun getPhrases(): Flow<List<Phrase>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(phrase: Phrase)
    @Update suspend fun update(phrase: Phrase)
    @Query("SELECT COUNT(*) FROM phrases") suspend fun count(): Int
}
