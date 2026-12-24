package com.example.learningroadmap.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "roadmap_steps",
    foreignKeys = [ForeignKey(
        entity = Roadmap::class,
        parentColumns = ["id"],
        childColumns = ["roadmapId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("roadmapId")]
)
data class RoadmapStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roadmapId: Long,
    val title: String,
    val description: String = "",
    val progress: Int = 0,
    val isDone: Boolean = false,
    val sortOrder: Int = 0
)
