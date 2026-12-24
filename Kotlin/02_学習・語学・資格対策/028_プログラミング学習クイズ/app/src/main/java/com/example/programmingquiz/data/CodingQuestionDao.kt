package com.example.programmingquiz.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CodingQuestionDao {
    @Query("SELECT * FROM coding_questions ORDER BY language, id")
    fun getQuestions(): Flow<List<CodingQuestion>>
    @Query("SELECT COUNT(*) FROM coding_questions")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: CodingQuestion): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<CodingQuestion>)
    @Update
    suspend fun update(question: CodingQuestion)
    @Delete
    suspend fun delete(question: CodingQuestion)
}
