package com.example.stickynotes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StickyNote::class], version = 1, exportSchema = false)
abstract class StickyNoteDatabase : RoomDatabase() {
    abstract fun stickyNoteDao(): StickyNoteDao

    companion object {
        @Volatile
        private var instance: StickyNoteDatabase? = null

        fun getInstance(context: Context): StickyNoteDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StickyNoteDatabase::class.java,
                    "sticky_notes.db"
                ).build().also { instance = it }
            }
    }
}
