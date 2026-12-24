package com.example.englishreader.data

import kotlinx.coroutines.flow.Flow

class ReaderRepository(private val dao: ReaderDocumentDao) {
    val documents: Flow<List<ReaderDocument>> = dao.getDocuments()
    suspend fun insert(document: ReaderDocument) = dao.insert(document)
    suspend fun update(document: ReaderDocument) = dao.update(document)
    suspend fun delete(document: ReaderDocument) = dao.delete(document)
}
