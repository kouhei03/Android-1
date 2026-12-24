package com.example.publicfacilitymap.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "travel_records")
data class TravelRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
