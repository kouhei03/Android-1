/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.stickynotes.data

import kotlinx.coroutines.flow.Flow

class StickyNoteRepository(private val dao: StickyNoteDao) {
    val notes: Flow<List<StickyNote>> = dao.getNotes()

    suspend fun getWidgetNote(): StickyNote? = dao.getWidgetNote()

    suspend fun add(content: String, colorIndex: Int, isPinned: Boolean) {
        dao.insert(
            StickyNote(
                content = content.trim(),
                colorIndex = colorIndex,
                isPinned = isPinned
            )
        )
    }

    suspend fun update(note: StickyNote) {
        dao.update(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun togglePin(note: StickyNote) {
        dao.update(note.copy(isPinned = !note.isPinned))
    }

    suspend fun delete(note: StickyNote) {
        dao.delete(note)
    }
}
