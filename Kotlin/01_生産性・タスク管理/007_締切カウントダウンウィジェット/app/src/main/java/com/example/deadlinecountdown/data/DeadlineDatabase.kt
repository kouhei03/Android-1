package com.example.deadlinecountdown.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Deadline::class], version = 1, exportSchema = false)
abstract class DeadlineDatabase : RoomDatabase() {
    abstract fun deadlineDao(): DeadlineDao

    companion object {
        @Volatile
        private var instance: DeadlineDatabase? = null

        fun getInstance(context: Context): DeadlineDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeadlineDatabase::class.java,
                    "deadline_countdown.db"
                ).build().also { instance = it }
            }
    }
}
