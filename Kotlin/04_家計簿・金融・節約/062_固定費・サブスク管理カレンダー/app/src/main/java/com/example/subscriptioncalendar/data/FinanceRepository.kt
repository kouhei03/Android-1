package com.example.subscriptioncalendar.data

class FinanceRepository(private val dao: FinanceDao) {
    val records = dao.records()

    suspend fun add(record: FinanceRecord) = dao.insert(record)

    suspend fun delete(record: FinanceRecord) = dao.delete(record)
}
