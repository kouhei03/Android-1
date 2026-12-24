package com.example.formulareference.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "formulas")
data class Formula(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val expression: String,
    val description: String,
    val isFavorite: Boolean = false
)
