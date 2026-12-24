package com.example.englishreader.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reader_documents")
data class ReaderDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val progress: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
