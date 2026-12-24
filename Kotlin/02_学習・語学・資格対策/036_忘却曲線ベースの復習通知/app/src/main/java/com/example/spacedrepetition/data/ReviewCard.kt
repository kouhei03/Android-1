package com.example.spacedrepetition.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "review_cards")
data class ReviewCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val front: String,
    val back: String,
    val intervalDays: Int = 1,
    val ease: Float = 2.5f,
    val reviews: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0L
)
