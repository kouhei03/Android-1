/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.subscriptioncalendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.subscriptioncalendar.data.FinanceDatabase
import com.example.subscriptioncalendar.data.FinanceRecord
import com.example.subscriptioncalendar.data.FinanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(
        FinanceDatabase.getInstance(application).financeDao()
    )

    val records: StateFlow<List<FinanceRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, amount: Double) {
        viewModelScope.launch {
            repository.add(FinanceRecord(title = title, amount = amount))
        }
    }

    fun delete(record: FinanceRecord) {
        viewModelScope.launch {
            repository.delete(record)
        }
    }
}
