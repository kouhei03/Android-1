package com.example.app214.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_records")
data class AppRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
