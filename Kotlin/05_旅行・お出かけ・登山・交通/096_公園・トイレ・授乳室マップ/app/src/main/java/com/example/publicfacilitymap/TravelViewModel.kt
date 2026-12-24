/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.publicfacilitymap

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.publicfacilitymap.data.TravelDatabase
import com.example.publicfacilitymap.data.TravelRecord
import com.example.publicfacilitymap.data.TravelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class TravelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TravelRepository(TravelDatabase.getInstance(application).travelDao())
    val records: StateFlow<List<TravelRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(title: String, note: String) {
        viewModelScope.launch { repository.add(TravelRecord(title = title, note = note)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(record: TravelRecord) {
        viewModelScope.launch { repository.delete(record) }
    }
}
