package com.example.kanjipractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanji_cards")
data class KanjiCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val character: String,
    val meaning: String,
    val onReading: String,
    val kunReading: String,
    val level: String,
    val strokeCount: Int,
    val mastery: Int = 0
)
