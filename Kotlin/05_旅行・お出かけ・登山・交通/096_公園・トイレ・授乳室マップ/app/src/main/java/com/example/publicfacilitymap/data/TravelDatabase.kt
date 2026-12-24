package com.example.publicfacilitymap.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TravelRecord::class], version = 1)
abstract class TravelDatabase : RoomDatabase() {
    abstract fun travelDao(): TravelDao
    companion object {
        @Volatile private var INSTANCE: TravelDatabase? = null
        fun getInstance(context: Context): TravelDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TravelDatabase::class.java,
                    "travel_database"
                ).build().also { INSTANCE = it }
            }
    }
}
