package com.example.bookscanmemo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookMemoDao {
    @Query("SELECT * FROM book_memos ORDER BY id DESC")
    fun getMemos(): Flow<List<BookMemo>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memo: BookMemo): Long
    @Update
    suspend fun update(memo: BookMemo)
    @Delete
    suspend fun delete(memo: BookMemo)
}
