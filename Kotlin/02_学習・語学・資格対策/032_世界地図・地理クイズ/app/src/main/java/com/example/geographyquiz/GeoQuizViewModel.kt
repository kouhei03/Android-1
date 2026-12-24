/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.geographyquiz
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.geographyquiz.data.GeoQuestion
import com.example.geographyquiz.data.GeoQuizDatabase
import com.example.geographyquiz.data.GeoQuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class GeoQuizViewModel(application:Application):AndroidViewModel(application){
 private val repo=GeoQuizRepository(GeoQuizDatabase.getInstance(application).geoQuestionDao())
 private val queryFlow=MutableStateFlow("")
 val query:StateFlow<String> =queryFlow.asStateFlow()
 private val regionFlow=MutableStateFlow("すべて")
 val region:StateFlow<String> =regionFlow.asStateFlow()
 val questions:StateFlow<List<GeoQuestion>>=repo.questions.combine(queryFlow){items,q->items to q}.combine(regionFlow){pair,r->pair.first.filter{(r=="すべて"||it.region==r)&&(pair.second.isBlank()||it.country.contains(pair.second)||it.capital.contains(pair.second)||it.code.contains(pair.second.uppercase()))}}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 val all:StateFlow<List<GeoQuestion>>=repo.questions.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 init{viewModelScope.launch{repo.seedIfEmpty()}}
 // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
 fun setQuery(v:String){queryFlow.value=v};fun setRegion(v:String){regionFlow.value=v}
 // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
 fun add(v:GeoQuestion){viewModelScope.launch{repo.insert(v)}};fun update(v:GeoQuestion){viewModelScope.launch{repo.update(v)}};fun delete(v:GeoQuestion){viewModelScope.launch{repo.delete(v)}}
}
