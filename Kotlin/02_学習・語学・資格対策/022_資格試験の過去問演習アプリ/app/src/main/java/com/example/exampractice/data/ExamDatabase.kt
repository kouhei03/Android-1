package com.example.exampractice.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ExamQuestion::class, ExamSession::class], version = 1, exportSchema = false)
abstract class ExamDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao
    companion object {
        @Volatile private var instance: ExamDatabase? = null
        fun getInstance(context: Context): ExamDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ExamDatabase::class.java, "exam_practice.db").build().also { instance = it }
        }
    }
}
