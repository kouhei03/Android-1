package com.example.pdfannotation.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdf_notes")
data class PdfNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val fileUri: String = "",
    val notes: String = "",
    val pageNumber: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val documentText: String = ""
)
