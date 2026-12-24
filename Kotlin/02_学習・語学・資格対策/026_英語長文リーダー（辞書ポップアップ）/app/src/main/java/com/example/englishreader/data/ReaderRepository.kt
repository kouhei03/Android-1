/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.englishreader.data

import kotlinx.coroutines.flow.Flow

class ReaderRepository(private val dao: ReaderDocumentDao) {
    val documents: Flow<List<ReaderDocument>> = dao.getDocuments()
    suspend fun insert(document: ReaderDocument) = dao.insert(document)
    suspend fun update(document: ReaderDocument) = dao.update(document)
    suspend fun delete(document: ReaderDocument) = dao.delete(document)
}
