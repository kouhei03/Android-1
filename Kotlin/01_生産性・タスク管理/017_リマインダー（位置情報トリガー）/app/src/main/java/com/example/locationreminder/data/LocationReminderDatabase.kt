package com.example.locationreminder.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LocationReminder::class], version = 1, exportSchema = false)
abstract class LocationReminderDatabase : RoomDatabase() {
    abstract fun locationReminderDao(): LocationReminderDao

    companion object {
        @Volatile
        private var instance: LocationReminderDatabase? = null

        fun getInstance(context: Context): LocationReminderDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocationReminderDatabase::class.java,
                    "location_reminder.db"
                ).build().also { instance = it }
            }
    }
}
