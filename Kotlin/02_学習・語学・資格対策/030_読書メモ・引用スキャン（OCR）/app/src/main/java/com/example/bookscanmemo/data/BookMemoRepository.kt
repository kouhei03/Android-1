/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.bookscanmemo.data

import kotlinx.coroutines.flow.Flow

class BookMemoRepository(private val dao: BookMemoDao) {
    val memos: Flow<List<BookMemo>> = dao.getMemos()
    suspend fun insert(memo: BookMemo) = dao.insert(memo)
    suspend fun update(memo: BookMemo) = dao.update(memo)
    suspend fun delete(memo: BookMemo) = dao.delete(memo)
}
