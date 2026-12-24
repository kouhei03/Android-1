/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.programmingquiz

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.programmingquiz.data.CodingQuestion
import com.example.programmingquiz.data.CodingQuizDatabase
import com.example.programmingquiz.data.CodingQuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class QuizViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CodingQuizRepository(CodingQuizDatabase.getInstance(application).codingQuestionDao())
    val language = MutableStateFlow("すべて")
    val questions: StateFlow<List<CodingQuestion>> = repository.questions.combine(language) { items, lang ->
        if (lang == "すべて") items else items.filter { it.language == lang }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfNeeded() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setLanguage(value: String) { language.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(language: String, title: String, question: String, options: List<String>, answer: Int, explanation: String) {
        viewModelScope.launch { repository.insert(CodingQuestion(language = language, title = title, question = question, optionsJson = options.joinToString("|"), answerIndex = answer.coerceIn(0, options.lastIndex), explanation = explanation)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(item: CodingQuestion, language: String, title: String, question: String, options: List<String>, answer: Int, explanation: String) {
        viewModelScope.launch { repository.update(item.copy(language = language, title = title, question = question, optionsJson = options.joinToString("|"), answerIndex = answer.coerceIn(0, options.lastIndex), explanation = explanation)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(item: CodingQuestion) { viewModelScope.launch { repository.delete(item) } }
}
