package com.example.phrasebook.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translation_phrases")
data class TranslationPhrase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceText: String,
    val targetText: String,
    val sourceLang: String,
    val targetLang: String,
    val isFavorite: Boolean = false
)
