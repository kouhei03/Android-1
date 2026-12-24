package com.example.bookscanmemo.data

import kotlinx.coroutines.flow.Flow

class BookMemoRepository(private val dao: BookMemoDao) {
    val memos: Flow<List<BookMemo>> = dao.getMemos()
    suspend fun insert(memo: BookMemo) = dao.insert(memo)
    suspend fun update(memo: BookMemo) = dao.update(memo)
    suspend fun delete(memo: BookMemo) = dao.delete(memo)
}
