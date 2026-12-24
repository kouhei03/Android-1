package com.example.locationreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_reminders")
data class LocationReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val memo: String = "",
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int = 300,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
