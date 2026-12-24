package com.example.learningroadmap.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roadmaps")
data class Roadmap(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val period: String
)
