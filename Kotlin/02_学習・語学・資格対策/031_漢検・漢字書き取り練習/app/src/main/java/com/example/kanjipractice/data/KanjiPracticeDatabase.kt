package com.example.kanjipractice.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [KanjiCard::class], version = 1, exportSchema = false)
abstract class KanjiPracticeDatabase : RoomDatabase() {
    abstract fun kanjiCardDao(): KanjiCardDao
    companion object {
        @Volatile private var instance: KanjiPracticeDatabase? = null
        fun getInstance(context: Context): KanjiPracticeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, KanjiPracticeDatabase::class.java, "kanji_practice.db").build().also { instance = it }
            }
    }
}
