/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pdfannotation

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfannotation.data.PdfDatabase
import com.example.pdfannotation.data.PdfNote
import com.example.pdfannotation.data.PdfRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class PdfViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PdfRepository(PdfDatabase.getInstance(application).pdfNoteDao())
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    val notes: StateFlow<List<PdfNote>> = repository.notes.combine(_query) { items, text ->
        if (text.isBlank()) items else items.filter {
            it.title.contains(text, true) || it.notes.contains(text, true) || it.documentText.contains(text, true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { _query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(title: String, fileUri: String) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch { repository.add(PdfNote(title = title.trim(), fileUri = fileUri)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun save(note: PdfNote, title: String, documentText: String, notes: String, pageNumber: Int) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.update(note.copy(title = title.trim(), documentText = documentText, notes = notes, pageNumber = pageNumber.coerceAtLeast(1), updatedAt = System.currentTimeMillis()))
        }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(note: PdfNote) = viewModelScope.launch { repository.delete(note) }
}
