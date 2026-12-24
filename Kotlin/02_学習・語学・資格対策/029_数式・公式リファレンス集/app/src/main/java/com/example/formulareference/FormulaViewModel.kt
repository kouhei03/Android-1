/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.formulareference

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.formulareference.data.Formula
import com.example.formulareference.data.FormulaDatabase
import com.example.formulareference.data.FormulaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class FormulaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FormulaRepository(FormulaDatabase.getInstance(application).formulaDao())
    private val category = MutableStateFlow("すべて")
    private val query = MutableStateFlow("")
    val selectedCategory: StateFlow<String> = category.asStateFlow()
    val formulas: StateFlow<List<Formula>> = repository.formulas.combine(category) { items, cat ->
        items.filter { cat == "すべて" || it.category == cat }
    }.combine(query) { items, text ->
        if (text.isBlank()) items else items.filter {
            it.title.contains(text, true) || it.expression.contains(text, true) || it.description.contains(text, true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allCategories = repository.formulas.combine(category) { items, _ ->
        listOf("すべて") + items.map(Formula::category).distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf("すべて"))
    init { viewModelScope.launch { repository.seedIfNeeded() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setCategory(value: String) { category.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(category: String, title: String, expression: String, description: String) {
        viewModelScope.launch { repository.insert(Formula(category = category, title = title, expression = expression, description = description)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(formula: Formula, category: String, title: String, expression: String, description: String) {
        viewModelScope.launch { repository.update(formula.copy(category = category, title = title, expression = expression, description = description)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun toggleFavorite(formula: Formula) { viewModelScope.launch { repository.update(formula.copy(isFavorite = !formula.isFavorite)) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(formula: Formula) { viewModelScope.launch { repository.delete(formula) } }
}
