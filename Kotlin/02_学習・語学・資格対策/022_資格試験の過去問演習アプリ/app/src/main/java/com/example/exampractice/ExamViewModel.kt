/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.exampractice

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.exampractice.data.ExamDatabase
import com.example.exampractice.data.ExamQuestion
import com.example.exampractice.data.ExamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExamRepository(ExamDatabase.getInstance(application).examDao())
    private val _category = MutableStateFlow("すべて")
    val category: StateFlow<String> = _category.asStateFlow()
    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()
    val questions: StateFlow<List<ExamQuestion>> = repository.questions.combine(_category) { items, cat -> if (cat == "すべて") items else items.filter { it.category == cat } }.combine(_search) { items, term -> if (term.isBlank()) items else items.filter { it.text.contains(term) || it.category.contains(term) } }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val categories: StateFlow<List<String>> = repository.questions.combine(_category) { items, _ -> listOf("すべて") + items.map { it.category }.distinct() }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf("すべて"))
    val sessions = repository.sessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfEmpty() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setCategory(value: String) { _category.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setSearch(value: String) { _search.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun saveSession(category: String, correct: Int, total: Int) { viewModelScope.launch { repository.saveSession(category, correct, total) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun reset() { viewModelScope.launch { repository.resetSessions() } }
}
