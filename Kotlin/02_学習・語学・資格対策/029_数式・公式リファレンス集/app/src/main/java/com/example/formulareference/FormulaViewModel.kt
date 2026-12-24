/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.formulareference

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
    fun setCategory(value: String) { category.value = value }
    fun setQuery(value: String) { query.value = value }
    fun add(category: String, title: String, expression: String, description: String) {
        viewModelScope.launch { repository.insert(Formula(category = category, title = title, expression = expression, description = description)) }
    }
    fun update(formula: Formula, category: String, title: String, expression: String, description: String) {
        viewModelScope.launch { repository.update(formula.copy(category = category, title = title, expression = expression, description = description)) }
    }
    fun toggleFavorite(formula: Formula) { viewModelScope.launch { repository.update(formula.copy(isFavorite = !formula.isFavorite)) } }
    fun delete(formula: Formula) { viewModelScope.launch { repository.delete(formula) } }
}
