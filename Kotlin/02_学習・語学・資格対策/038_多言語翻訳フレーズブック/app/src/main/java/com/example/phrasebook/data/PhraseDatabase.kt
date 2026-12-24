package com.example.phrasebook.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TranslationPhrase::class], version = 1, exportSchema = false)
abstract class PhraseDatabase : RoomDatabase() {
    abstract fun phraseDao(): TranslationPhraseDao
    companion object {
        @Volatile private var instance: PhraseDatabase? = null
        fun getInstance(context: Context): PhraseDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, PhraseDatabase::class.java, "phrase_book.db").build().also { instance = it }
            }
    }
}
