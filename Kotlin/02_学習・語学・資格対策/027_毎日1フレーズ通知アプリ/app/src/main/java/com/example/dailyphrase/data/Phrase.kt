package com.example.dailyphrase.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phrases")
data class Phrase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val reading: String,
    val translation: String,
    val shownDate: String,
    val isFavorite: Boolean = false
)
