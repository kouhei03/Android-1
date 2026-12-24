/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.coursemanager
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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
// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class CourseManagerViewModel(application:Application):AndroidViewModel(application){
 private val repo=CourseRepository(CourseDatabase.getInstance(application).courseDao())
 private val q=MutableStateFlow("");val query:StateFlow<String> =q.asStateFlow()
 val courses:StateFlow<List<Course>>=repo.courses.combine(q){items,s->if(s.isBlank())items else items.filter{it.title.contains(s)||it.provider.contains(s)}}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
 fun setQuery(v:String){q.value=v};fun add(v:Course){viewModelScope.launch{repo.insert(v)}};fun update(v:Course){viewModelScope.launch{repo.update(v)}};fun delete(v:Course){viewModelScope.launch{repo.delete(v)}};fun complete(v:Course){update(v.copy(progress=100))}
}
