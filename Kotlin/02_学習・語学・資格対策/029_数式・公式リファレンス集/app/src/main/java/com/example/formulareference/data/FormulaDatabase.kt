package com.example.formulareference.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Formula::class], version = 1, exportSchema = false)
abstract class FormulaDatabase : RoomDatabase() {
    abstract fun formulaDao(): FormulaDao
    companion object {
        @Volatile private var instance: FormulaDatabase? = null
        fun getInstance(context: Context): FormulaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, FormulaDatabase::class.java, "formula_reference.db").build().also { instance = it }
            }
    }
}
