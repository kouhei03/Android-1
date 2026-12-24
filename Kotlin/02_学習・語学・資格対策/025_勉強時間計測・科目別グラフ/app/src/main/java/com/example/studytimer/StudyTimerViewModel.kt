/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studytimer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studytimer.data.StudyCategory
import com.example.studytimer.data.StudyDatabase
import com.example.studytimer.data.StudyLog
import com.example.studytimer.data.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyTimerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(StudyDatabase.getInstance(application).studyDao())
    val categories: StateFlow<List<StudyCategory>> = repository.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val logs: StateFlow<List<StudyLog>> = repository.logs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfEmpty() } }
    fun addCategory(name: String) { viewModelScope.launch { repository.addCategory(name) } }
    fun stopAndSave(category: StudyCategory, seconds: Int) { if (seconds > 0) viewModelScope.launch { repository.addLog(category, seconds) } }
    fun updateLog(log: StudyLog) { viewModelScope.launch { repository.updateLog(log) } }
    fun deleteLog(log: StudyLog) { viewModelScope.launch { repository.deleteLog(log) } }
}
