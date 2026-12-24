/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pdfannotation.data

import kotlinx.coroutines.flow.Flow

class PdfRepository(private val dao: PdfNoteDao) {
    val notes: Flow<List<PdfNote>> = dao.getNotes()
    suspend fun add(note: PdfNote) = dao.insert(note)
    suspend fun update(note: PdfNote) = dao.update(note)
    suspend fun delete(note: PdfNote) = dao.delete(note)
}
