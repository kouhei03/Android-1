package com.example.programmingquiz.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CodingQuestion::class], version = 1, exportSchema = false)
abstract class CodingQuizDatabase : RoomDatabase() {
    abstract fun codingQuestionDao(): CodingQuestionDao
    companion object {
        @Volatile private var instance: CodingQuizDatabase? = null
        fun getInstance(context: Context): CodingQuizDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, CodingQuizDatabase::class.java, "programming_quiz.db").build().also { instance = it }
            }
    }
}
