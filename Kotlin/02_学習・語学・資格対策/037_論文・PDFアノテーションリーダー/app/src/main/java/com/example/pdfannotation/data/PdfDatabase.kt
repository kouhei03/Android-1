package com.example.pdfannotation.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PdfNote::class], version = 1, exportSchema = false)
abstract class PdfDatabase : RoomDatabase() {
    abstract fun pdfNoteDao(): PdfNoteDao
    companion object {
        @Volatile private var instance: PdfDatabase? = null
        fun getInstance(context: Context): PdfDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, PdfDatabase::class.java, "pdf_annotation.db").build().also { instance = it }
            }
    }
}
