/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.subscriptioncalendar

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(
        FinanceDatabase.getInstance(application).financeDao()
    )

    val records: StateFlow<List<FinanceRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(title: String, amount: Double) {
        viewModelScope.launch {
            repository.add(FinanceRecord(title = title, amount = amount))
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(record: FinanceRecord) {
        viewModelScope.launch {
            repository.delete(record)
        }
    }
}
