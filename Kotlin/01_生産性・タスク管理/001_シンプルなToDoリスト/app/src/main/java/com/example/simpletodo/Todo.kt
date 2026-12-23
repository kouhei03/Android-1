package com.example.simpletodo

data class Todo(
    val id: Long,
    val title: String,
    val completed: Boolean = false
)
