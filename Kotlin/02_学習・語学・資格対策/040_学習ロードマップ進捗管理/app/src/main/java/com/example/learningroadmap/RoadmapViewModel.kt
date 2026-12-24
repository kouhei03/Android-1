/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.learningroadmap

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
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
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun selectRoadmap(id: Long?) { _selectedRoadmapId.value = id }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addRoadmap(title: String, period: String) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch { repository.addRoadmap(title, period) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteRoadmap(roadmap: Roadmap) {
        viewModelScope.launch { repository.deleteRoadmap(roadmap) }
        if (_selectedRoadmapId.value == roadmap.id) _selectedRoadmapId.value = null
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addStep(roadmapId: Long, title: String, description: String, sortOrder: Int) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch { repository.addStep(RoadmapStep(roadmapId = roadmapId, title = title.trim(), description = description.trim(), sortOrder = sortOrder)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateStep(step: RoadmapStep, progress: Int, isDone: Boolean) =
        viewModelScope.launch { repository.updateStep(step.copy(progress = progress.coerceIn(0, 100), isDone = isDone || progress >= 100)) }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteStep(step: RoadmapStep) = viewModelScope.launch { repository.deleteStep(step) }
}
