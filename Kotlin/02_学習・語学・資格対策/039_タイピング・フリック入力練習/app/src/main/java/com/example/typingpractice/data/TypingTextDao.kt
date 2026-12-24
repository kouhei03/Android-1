package com.example.typingpractice.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TypingTextDao {
    @Query("SELECT * FROM typing_texts ORDER BY difficulty ASC, id ASC")
    fun getTexts(): Flow<List<TypingText>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(text: TypingText): Long
    @Update suspend fun update(text: TypingText)
    @Delete suspend fun delete(text: TypingText)
    @Query("SELECT COUNT(*) FROM typing_texts") suspend fun count(): Int
}
