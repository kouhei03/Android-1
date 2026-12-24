/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.englishreader

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.englishreader.data.ReaderDatabase
import com.example.englishreader.data.ReaderDocument
import com.example.englishreader.data.ReaderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReaderRepository(
        ReaderDatabase.getInstance(application).readerDocumentDao()
    )
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    val documents: StateFlow<List<ReaderDocument>> = repository.documents
        .combine(_query) { items, text ->
            if (text.isBlank()) items else items.filter {
                it.title.contains(text, ignoreCase = true) || it.body.contains(text, ignoreCase = true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(text: String) { _query.value = text }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(title: String, body: String) {
        if (title.trim().isEmpty() || body.trim().isEmpty()) return
        viewModelScope.launch { repository.insert(ReaderDocument(title = title.trim(), body = body.trim())) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(document: ReaderDocument, title: String, body: String) {
        if (title.trim().isEmpty() || body.trim().isEmpty()) return
        viewModelScope.launch { repository.update(document.copy(title = title.trim(), body = body.trim())) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateProgress(document: ReaderDocument, progress: Int) {
        viewModelScope.launch { repository.update(document.copy(progress = progress.coerceIn(0, 100))) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(document: ReaderDocument) {
        viewModelScope.launch { repository.delete(document) }
    }
}
