package com.example.pronunciation.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SpeechCheck::class], version = 1, exportSchema = false)
abstract class SpeechCheckDatabase : RoomDatabase() {
    abstract fun speechCheckDao(): SpeechCheckDao
    companion object {
        @Volatile private var instance: SpeechCheckDatabase? = null
        fun getInstance(context: Context): SpeechCheckDatabase = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, SpeechCheckDatabase::class.java, "pronunciation.db").build().also { instance = it } }
    }
}
