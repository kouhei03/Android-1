package com.example.app015.data

class AppRepository(private val dao: AppDao) {
    val records = dao.records()
    suspend fun add(record: AppRecord) = dao.insert(record)
    suspend fun delete(record: AppRecord) = dao.delete(record)
}
