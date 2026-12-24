/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.learningroadmap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.learningroadmap.data.Roadmap
import com.example.learningroadmap.data.RoadmapDatabase
import com.example.learningroadmap.data.RoadmapRepository
import com.example.learningroadmap.data.RoadmapStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoadmapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoadmapRepository(RoadmapDatabase.getInstance(application).roadmapDao())
    val roadmaps: StateFlow<List<Roadmap>> =
        repository.roadmaps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _selectedRoadmapId = MutableStateFlow<Long?>(null)
    val selectedRoadmapId: StateFlow<Long?> = _selectedRoadmapId
    val steps: StateFlow<List<RoadmapStep>> = _selectedRoadmapId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.steps(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seed() } }
    fun selectRoadmap(id: Long?) { _selectedRoadmapId.value = id }
    fun addRoadmap(title: String, period: String) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch { repository.addRoadmap(title, period) }
    }
    fun deleteRoadmap(roadmap: Roadmap) {
        viewModelScope.launch { repository.deleteRoadmap(roadmap) }
        if (_selectedRoadmapId.value == roadmap.id) _selectedRoadmapId.value = null
    }
    fun addStep(roadmapId: Long, title: String, description: String, sortOrder: Int) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch { repository.addStep(RoadmapStep(roadmapId = roadmapId, title = title.trim(), description = description.trim(), sortOrder = sortOrder)) }
    }
    fun updateStep(step: RoadmapStep, progress: Int, isDone: Boolean) =
        viewModelScope.launch { repository.updateStep(step.copy(progress = progress.coerceIn(0, 100), isDone = isDone || progress >= 100)) }
    fun deleteStep(step: RoadmapStep) = viewModelScope.launch { repository.deleteStep(step) }
}
