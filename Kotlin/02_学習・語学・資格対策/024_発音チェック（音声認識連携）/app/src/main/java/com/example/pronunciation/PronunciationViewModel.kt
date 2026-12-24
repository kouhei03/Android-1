/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pronunciation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pronunciation.data.SpeechCheck
import com.example.pronunciation.data.SpeechCheckDatabase
import com.example.pronunciation.data.SpeechCheckRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PronunciationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SpeechCheckRepository(SpeechCheckDatabase.getInstance(application).speechCheckDao())
    val checks: StateFlow<List<SpeechCheck>> = repository.checks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(target: String, transcript: String, score: Int) { if (target.isBlank() || transcript.isBlank()) return; viewModelScope.launch { repository.save(target, transcript, score) } }

    fun compare(target: String, transcript: String): Int {
        val a = normalize(target); val b = normalize(transcript)
        if (a.isEmpty() || b.isEmpty()) return 0
        val distance = levenshtein(a, b); val max = maxOf(a.length, b.length)
        return ((max - distance).toFloat() / max * 100).toInt().coerceIn(0, 100)
    }
    private fun normalize(value: String): String = value.lowercase().replace(Regex("[^\\p{L}\\p{N}]"), "")
    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) { var prev = dp[0]; dp[0] = i; for (j in 1..b.length) { val old = dp[j]; dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1); prev = old } }
        return dp[b.length]
    }
}
