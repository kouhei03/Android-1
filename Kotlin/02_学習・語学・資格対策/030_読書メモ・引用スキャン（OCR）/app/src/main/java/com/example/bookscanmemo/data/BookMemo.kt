package com.example.bookscanmemo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_memos")
data class BookMemo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val quote: String,
    val memo: String,
    val page: Int = 0,
    val isFavorite: Boolean = false
)
