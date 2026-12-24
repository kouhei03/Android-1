package com.example.clipboardhistory.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Account::class, ClipEntry::class], version = 1, exportSchema = false)
abstract class ClipboardHistoryDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun clipEntryDao(): ClipEntryDao

    companion object {
        @Volatile
        private var instance: ClipboardHistoryDatabase? = null

        fun getInstance(context: Context): ClipboardHistoryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClipboardHistoryDatabase::class.java,
                    "clipboard_history.db"
                ).build().also { instance = it }
            }
    }
}
