/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.studyroom
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyroom.data.StudyRoomSession
import java.text.SimpleDateFormat
import java.util.Locale
// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{StudyTheme{StudyApp()}}}}
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun StudyTheme(content:@Composable()->Unit){MaterialTheme(colorScheme=androidx.compose.material3.lightColorScheme(primary=Color(0xFF2E7D32),secondary=Color(0xFF66BB6A),tertiary=Color(0xFFFFB74D),background=Color(0xFFF5FBF5),surface=Color.White),content=content)}
// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun StudyApp(vm:StudyRoomViewModel= viewModel()){
 val sessions by vm.sessions.collectAsStateWithLifecycle();val title by vm.title.collectAsStateWithLifecycle();val mode by vm.mode.collectAsStateWithLifecycle();val participants by vm.participants.collectAsStateWithLifecycle();val remaining by vm.remaining.collectAsStateWithLifecycle();val running by vm.running.collectAsStateWithLifecycle()
 val duration by vm.duration.collectAsStateWithLifecycle()
 val completed=sessions.count{it.isCompleted};val totalMinutes=sessions.sumOf{it.minutes}
 Scaffold(topBar={CenterAlignedTopAppBar(title={Text("もくもく会",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.background))},containerColor=MaterialTheme.colorScheme.background){p->
     // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
  Column(Modifier.fillMaxSize().padding(p).padding(horizontal=16.dp)){
      // ブロック詳細: Columnは子要素を縦方向に配置します。
   Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)){Row(Modifier.padding(16.dp)){Column(Modifier.weight(1f)){Text("完了セッション",style=MaterialTheme.typography.labelLarge);Text("$completed 回",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)};Column(horizontalAlignment=Alignment.End){Text("累計時間",style=MaterialTheme.typography.labelLarge);Text("$totalMinutes 分",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}}}
       // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
   Spacer(Modifier.height(8.dp));OutlinedTextField(title,{vm.setTitle(it)},label={Text("セッション名")},singleLine=true,modifier=Modifier.fillMaxWidth())
   Spacer(Modifier.height(8.dp));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("ラウンド","ソロ").forEach{m->FilterChip(selected=mode==m,onClick={vm.setMode(m)},label={Text(m)})}}
   Spacer(Modifier.height(8.dp));Text("参加人数",style=MaterialTheme.typography.labelLarge);LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){items(listOf(1,2,3,5,10)){n->FilterChip(selected=participants==n,onClick={vm.setParticipants(n)},label={Text("${n}人")})}}
   Spacer(Modifier.height(8.dp));Text("集中時間",style=MaterialTheme.typography.labelLarge);LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){items(listOf(25,45,60)){n->FilterChip(selected=false,onClick={vm.setMinutes(n)},label={Text("${n}分")})}}
   Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.padding(16.dp).fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){Text(formatTime(remaining),style=MaterialTheme.typography.displayMedium,fontWeight=FontWeight.Bold);LinearProgressIndicator(progress=(remaining.toFloat()/duration.toFloat()).coerceIn(0f,1f),modifier=Modifier.fillMaxWidth().padding(vertical=8.dp));Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){if(!running)Button(onClick={vm.start()},enabled=remaining>0){Icon(Icons.Filled.PlayArrow,"開始");Spacer(Modifier.size(4.dp));Text("開始")}else Button(onClick={vm.pause}){Icon(Icons.Filled.Pause,"一時停止");Spacer(Modifier.size(4.dp));Text("一時停止")};Button(onClick={vm.end}){Icon(Icons.Filled.Stop,"終了");Spacer(Modifier.size(4.dp));Text("終了")}}}}
       // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
   Spacer(Modifier.height(8.dp));Text("セッション履歴",style=MaterialTheme.typography.titleMedium)
   LazyColumn(verticalArrangement=Arrangement.spacedBy(6.dp)){items(sessions,key={it.id}){s->Card(Modifier.fillMaxWidth()){Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(s.title,fontWeight=FontWeight.Bold);Text("${formatDate(s.startedAt)}・${s.minutes}分・${s.participants}人",style=MaterialTheme.typography.bodySmall)};Text(if(s.isCompleted)"完了" else "途中終了",color=if(s.isCompleted)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error);IconButton(onClick={vm.delete(s)}){Icon(Icons.Filled.DeleteOutline,"削除",tint=MaterialTheme.colorScheme.error)}}}};item{Spacer(Modifier.height(16.dp))}}
       // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
  }
 }
}
private fun formatTime(seconds:Int):String{val m=seconds/60;val s=seconds%60;return "${m.toString().padStart(2,'0')}:${s.toString().padStart(2,'0')}"}
private fun formatDate(millis:Long):String=SimpleDateFormat("MM/dd HH:mm",Locale.JAPAN).format(millis)
