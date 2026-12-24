package com.example.kanbanboard.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [KanbanTask::class], version = 1, exportSchema = false)
abstract class KanbanDatabase : RoomDatabase() {
    abstract fun kanbanTaskDao(): KanbanTaskDao

    companion object {
        @Volatile
        private var instance: KanbanDatabase? = null

        fun getInstance(context: Context): KanbanDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KanbanDatabase::class.java,
                    "kanban_board.db"
                ).build().also { instance = it }
            }
    }
}
