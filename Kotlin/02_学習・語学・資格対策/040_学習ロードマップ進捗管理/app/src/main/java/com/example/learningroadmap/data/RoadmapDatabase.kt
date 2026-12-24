package com.example.learningroadmap.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Roadmap::class, RoadmapStep::class], version = 1, exportSchema = false)
abstract class RoadmapDatabase : RoomDatabase() {
    abstract fun roadmapDao(): RoadmapDao
    companion object {
        @Volatile private var instance: RoadmapDatabase? = null
        fun getInstance(context: Context): RoadmapDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, RoadmapDatabase::class.java, "learning_roadmap.db").build().also { instance = it }
            }
    }
}
