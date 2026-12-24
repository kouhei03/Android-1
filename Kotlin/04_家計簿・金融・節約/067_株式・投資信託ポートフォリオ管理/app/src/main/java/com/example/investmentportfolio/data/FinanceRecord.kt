package com.example.investmentportfolio.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "finance_records")
data class FinanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)
