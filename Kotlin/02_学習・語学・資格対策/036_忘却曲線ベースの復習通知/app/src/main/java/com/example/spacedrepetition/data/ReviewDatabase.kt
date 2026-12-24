package com.example.spacedrepetition.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ReviewCard::class], version = 1, exportSchema = false)
abstract class ReviewDatabase : RoomDatabase() {
    abstract fun reviewCardDao(): ReviewCardDao

    companion object {
        @Volatile private var instance: ReviewDatabase? = null
        fun getInstance(context: Context): ReviewDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReviewDatabase::class.java,
                    "spaced_repetition.db"
                ).build().also { instance = it }
            }
    }
}
