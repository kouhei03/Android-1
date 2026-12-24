package com.example.flashcard.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FlashcardDeck::class, Flashcard::class], version = 1, exportSchema = false)
abstract class FlashcardDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao
    companion object {
        @Volatile private var instance: FlashcardDatabase? = null
        fun getInstance(context: Context): FlashcardDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, FlashcardDatabase::class.java, "flashcard.db").build().also { instance = it }
        }
    }
}
