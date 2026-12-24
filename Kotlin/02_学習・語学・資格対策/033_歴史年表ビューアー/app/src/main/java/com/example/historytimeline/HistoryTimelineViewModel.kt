/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.historytimeline
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.historytimeline.data.HistoryEvent
import com.example.historytimeline.data.HistoryTimelineDatabase
import com.example.historytimeline.data.HistoryTimelineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class HistoryTimelineViewModel(application:Application):AndroidViewModel(application){
 private val repo=HistoryTimelineRepository(HistoryTimelineDatabase.getInstance(application).historyEventDao())
 private val qFlow=MutableStateFlow("");val query:StateFlow<String> =qFlow.asStateFlow()
 private val eraFlow=MutableStateFlow("すべて");val era:StateFlow<String> =eraFlow.asStateFlow()
 val events:StateFlow<List<HistoryEvent>>=repo.events.combine(qFlow){items,q->items to q}.combine(eraFlow){pair,e->pair.first.filter{(e=="すべて"||it.era==e)&&(pair.second.isBlank()||it.title.contains(pair.second)||it.description.contains(pair.second)||it.year.toString().contains(pair.second))}}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 val all:StateFlow<List<HistoryEvent>>=repo.events.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 init{viewModelScope.launch{repo.seedIfEmpty()}}
 fun setQuery(v:String){qFlow.value=v};fun setEra(v:String){eraFlow.value=v}
 fun add(v:HistoryEvent){viewModelScope.launch{repo.insert(v)}};fun update(v:HistoryEvent){viewModelScope.launch{repo.update(v)}};fun delete(v:HistoryEvent){viewModelScope.launch{repo.delete(v)}};fun toggleFavorite(v:HistoryEvent){update(v.copy(isFavorite=!v.isFavorite))}
}
