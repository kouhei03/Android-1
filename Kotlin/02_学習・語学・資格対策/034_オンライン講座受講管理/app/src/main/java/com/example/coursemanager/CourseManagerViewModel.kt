/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.coursemanager
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursemanager.data.Course
import com.example.coursemanager.data.CourseDatabase
import com.example.coursemanager.data.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class CourseManagerViewModel(application:Application):AndroidViewModel(application){
 private val repo=CourseRepository(CourseDatabase.getInstance(application).courseDao())
 private val q=MutableStateFlow("");val query:StateFlow<String> =q.asStateFlow()
 val courses:StateFlow<List<Course>>=repo.courses.combine(q){items,s->if(s.isBlank())items else items.filter{it.title.contains(s)||it.provider.contains(s)}}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 fun setQuery(v:String){q.value=v};fun add(v:Course){viewModelScope.launch{repo.insert(v)}};fun update(v:Course){viewModelScope.launch{repo.update(v)}};fun delete(v:Course){viewModelScope.launch{repo.delete(v)}};fun complete(v:Course){update(v.copy(progress=100))}
}
