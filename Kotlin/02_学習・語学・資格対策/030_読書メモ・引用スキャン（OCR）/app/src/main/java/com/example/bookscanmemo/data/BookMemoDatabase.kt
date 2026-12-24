package com.example.bookscanmemo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BookMemo::class], version = 1, exportSchema = false)
abstract class BookMemoDatabase : RoomDatabase() {
    abstract fun bookMemoDao(): BookMemoDao
    companion object {
        @Volatile private var instance: BookMemoDatabase? = null
        fun getInstance(context: Context): BookMemoDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, BookMemoDatabase::class.java, "book_scan_memo.db").build().also { instance = it }
            }
    }
}
