package com.example.publicfacilitymap.data

class TravelRepository(private val dao: TravelDao) {
    val records = dao.records()
    suspend fun add(record: TravelRecord) = dao.insert(record)
    suspend fun delete(record: TravelRecord) = dao.delete(record)
}
