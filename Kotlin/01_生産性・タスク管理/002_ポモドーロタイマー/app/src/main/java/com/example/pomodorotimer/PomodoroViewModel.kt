/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pomodorotimer

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pomodorotimer.data.PomodoroDatabase
import com.example.pomodorotimer.data.PomodoroRepository
import com.example.pomodorotimer.data.PomodoroSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

// ブロック設定: 列挙型。固定値と表示ラベルを型安全に管理します。
enum class PomodoroPhase(val key: String, val label: String) {
    WORK("WORK", "作業"),
    SHORT_BREAK("SHORT_BREAK", "短い休憩"),
    LONG_BREAK("LONG_BREAK", "長い休憩");

    // ブロック設定: Companionオブジェクト。クラス共通定数と生成メソッドを提供します。
    companion object {
        // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
        fun fromKey(key: String): PomodoroPhase = entries.firstOrNull { it.key == key } ?: WORK
    }
}

// ブロック設定: データモデル。画面、ViewModel、Roomで共有するフィールドを定義します。
data class PomodoroSettings(
    val workMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val pomodorosUntilLongBreak: Int = 4
) {
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun minutesFor(phase: PomodoroPhase): Int = when (phase) {
        PomodoroPhase.WORK -> workMinutes
        PomodoroPhase.SHORT_BREAK -> shortBreakMinutes
        PomodoroPhase.LONG_BREAK -> longBreakMinutes
    }
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalCoroutinesApi::class)
// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class PomodoroViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PomodoroRepository(
        PomodoroDatabase.getInstance(application).pomodoroSessionDao()
    )

    private val _settings = MutableStateFlow(PomodoroSettings())
    val settings: StateFlow<PomodoroSettings> = _settings.asStateFlow()

    private val _currentPhase = MutableStateFlow(PomodoroPhase.WORK)
    val currentPhase: StateFlow<PomodoroPhase> = _currentPhase.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(_settings.value.workMinutes * 60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _taskName = MutableStateFlow("")
    val taskName: StateFlow<String> = _taskName.asStateFlow()

    private val _startOfDay = MutableStateFlow(calculateStartOfDay())

    val todaySessions: StateFlow<List<PomodoroSession>> = _startOfDay
        .flatMapLatest { startOfDay -> repository.sessionsSince(startOfDay) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val completedPomodoros: StateFlow<Int> = todaySessions
        .map { sessions -> sessions.count { it.phase == PomodoroPhase.WORK.key } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private var timerJob: Job? = null
    private var workCountInCycle = 0

    private val totalSeconds: Int
        get() = _settings.value.minutesFor(_currentPhase.value) * 60

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setTaskName(name: String) {
        _taskName.value = name
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun start() {
        if (_isRunning.value) return
        if (_remainingSeconds.value <= 0) {
            _remainingSeconds.value = totalSeconds
        }
        _isRunning.value = true
        timerJob = viewModelScope.launch {
            while (isActive && _remainingSeconds.value > 0) {
                delay(1_000)
                _remainingSeconds.value = (_remainingSeconds.value - 1).coerceAtLeast(0)
            }
            if (_remainingSeconds.value <= 0) {
                completePhase()
            }
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun pause() {
        timerJob?.cancel()
        timerJob = null
        _isRunning.value = false
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun reset() {
        pause()
        _remainingSeconds.value = totalSeconds
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun skip() {
        pause()
        moveToNextPhase(countAsCompleted = false)
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateSettings(settings: PomodoroSettings) {
        _settings.value = settings
        if (!_isRunning.value) {
            _remainingSeconds.value = totalSeconds
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteSession(session: PomodoroSession) {
        viewModelScope.launch {
            repository.delete(session)
        }
    }

    private fun completePhase() {
        _isRunning.value = false
        timerJob = null
        val phase = _currentPhase.value
        val minutes = _settings.value.minutesFor(phase)
        viewModelScope.launch {
            repository.add(_taskName.value, phase.key, minutes)
        }
        _startOfDay.value = calculateStartOfDay()
        moveToNextPhase(countAsCompleted = true)
    }

    private fun moveToNextPhase(countAsCompleted: Boolean) {
        val current = _currentPhase.value
        val next = when (current) {
            PomodoroPhase.WORK -> {
                if (countAsCompleted) workCountInCycle += 1
                val interval = _settings.value.pomodorosUntilLongBreak.coerceAtLeast(1)
                if (countAsCompleted && workCountInCycle % interval == 0) {
                    PomodoroPhase.LONG_BREAK
                } else {
                    PomodoroPhase.SHORT_BREAK
                }
            }
            PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> PomodoroPhase.WORK
        }
        _currentPhase.value = next
        _remainingSeconds.value = _settings.value.minutesFor(next) * 60
    }

    private fun calculateStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
