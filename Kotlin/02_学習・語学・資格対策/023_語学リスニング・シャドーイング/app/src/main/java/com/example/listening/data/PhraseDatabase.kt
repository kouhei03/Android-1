package com.example.listening.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Phrase::class], version = 1, exportSchema = false)
abstract class PhraseDatabase : RoomDatabase() {
    abstract fun phraseDao(): PhraseDao
    companion object {
        @Volatile private var instance: PhraseDatabase? = null
        fun getInstance(context: Context): PhraseDatabase = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, PhraseDatabase::class.java, "listening.db").build().also { instance = it } }
    }
}
