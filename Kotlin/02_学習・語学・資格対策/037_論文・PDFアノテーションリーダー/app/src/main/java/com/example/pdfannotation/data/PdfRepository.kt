package com.example.pdfannotation.data

import kotlinx.coroutines.flow.Flow

class PdfRepository(private val dao: PdfNoteDao) {
    val notes: Flow<List<PdfNote>> = dao.getNotes()
    suspend fun add(note: PdfNote) = dao.insert(note)
    suspend fun update(note: PdfNote) = dao.update(note)
    suspend fun delete(note: PdfNote) = dao.delete(note)
}
