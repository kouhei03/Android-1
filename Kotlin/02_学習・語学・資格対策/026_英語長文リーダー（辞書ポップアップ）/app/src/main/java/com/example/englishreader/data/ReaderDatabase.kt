package com.example.englishreader.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ReaderDocument::class], version = 1, exportSchema = false)
abstract class ReaderDatabase : RoomDatabase() {
    abstract fun readerDocumentDao(): ReaderDocumentDao

    companion object {
        @Volatile private var instance: ReaderDatabase? = null
        fun getInstance(context: Context): ReaderDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReaderDatabase::class.java,
                    "english_reader.db"
                ).build().also { instance = it }
            }
    }
}
