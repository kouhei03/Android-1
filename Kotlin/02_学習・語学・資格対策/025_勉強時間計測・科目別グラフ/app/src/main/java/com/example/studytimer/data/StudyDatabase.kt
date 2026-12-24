package com.example.studytimer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StudyCategory::class, StudyLog::class], version = 1, exportSchema = false)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao
    companion object {
        @Volatile private var instance: StudyDatabase? = null
        fun getInstance(context: Context): StudyDatabase = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, StudyDatabase::class.java, "study_timer.db").build().also { instance = it } }
    }
}
