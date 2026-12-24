/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.coursemanager
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coursemanager.data.Course
import java.text.SimpleDateFormat
import java.util.Locale
// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{CourseTheme{CourseApp()}}}}
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun CourseTheme(content:@Composable()->Unit){MaterialTheme(colorScheme=androidx.compose.material3.lightColorScheme(primary=Color(0xFF7B1FA2),secondary=Color(0xFFAB47BC),tertiary=Color(0xFFFFA726),background=Color(0xFFFDF7FF),surface=Color.White),content=content)}
// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun CourseApp(vm:CourseManagerViewModel= viewModel()){
 val context=LocalContext.current
 val courses by vm.courses.collectAsStateWithLifecycle();val query by vm.query.collectAsStateWithLifecycle()
 var adding by remember{mutableStateOf(false)};var editing by remember{mutableStateOf<Course?>(null)}
 Scaffold(topBar={CenterAlignedTopAppBar(title={Text("講座受講管理",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.background))},containerColor=MaterialTheme.colorScheme.background){p->
     // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
  Column(Modifier.fillMaxSize().padding(p).padding(horizontal=16.dp)){
      // ブロック詳細: Columnは子要素を縦方向に配置します。
   OutlinedTextField(query,{vm.setQuery(it)},label={Text("講座・提供元を検索")},singleLine=true,modifier=Modifier.fillMaxWidth())
       // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
   Spacer(Modifier.height(8.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("講座一覧",style=MaterialTheme.typography.titleMedium);IconButton(onClick={adding=true}){Icon(Icons.Filled.Add,"追加")}}
   LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(courses,key={it.id}){c->var progress by remember(c.id,c.progress){mutableFloatStateOf(c.progress.toFloat())};Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=if(c.progress==100)MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)){Column(Modifier.padding(12.dp)){Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(c.title,fontWeight=FontWeight.Bold);Text(c.provider,style=MaterialTheme.typography.bodySmall)};IconButton(onClick={if(c.url.isNotBlank())context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(c.url)))}){Icon(Icons.Filled.OpenInNew,"開く")};IconButton(onClick={context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,"${c.title}（${c.provider}） ${c.url}")},"講座を共有"))}){Icon(Icons.Filled.Share,"共有")};IconButton(onClick={editing=c}){Icon(Icons.Filled.EditOutlined,"編集")};IconButton(onClick={vm.delete(c)}){Icon(Icons.Filled.DeleteOutline,"削除",tint=MaterialTheme.colorScheme.error)}};Text("進捗 ${progress.toInt()}%",style=MaterialTheme.typography.labelLarge);Slider(value=progress,onValueChange={progress=it},onValueChangeFinished={vm.update(c.copy(progress=progress.toInt()))},valueRange=0f..100f);LinearProgressIndicator(progress=progress/100f,modifier=Modifier.fillMaxWidth());Text("期限："+formatDate(c.deadlineMillis),style=MaterialTheme.typography.bodySmall);if(c.progress<100)TextButton(onClick={vm.complete(c)}){Text("完了にする")}}}};item{Spacer(Modifier.height(16.dp))}}
       // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
  }
 }
 if(adding)CourseDialog(null,{adding=false}){vm.add(it);adding=false}
 editing?.let{c->CourseDialog(c,{editing=null}){vm.update(it);editing=null}}
}
private fun formatDate(millis:Long):String{if(millis==0L)return"未設定";return SimpleDateFormat("yyyy/MM/dd",Locale.JAPAN).format(millis)}
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable private fun CourseDialog(c:Course?,onDismiss:()->Unit,onSave:(Course)->Unit){
 var title by remember(c){mutableStateOf(c?.title?:"")};var provider by remember(c){mutableStateOf(c?.provider?:"")};var progress by remember(c){mutableStateOf(c?.progress?.toString()?:"0")};var dateText by remember(c){mutableStateOf(if((c?.deadlineMillis ?: 0L)>0L)formatDate(c!!.deadlineMillis) else "")};var url by remember(c){mutableStateOf(c?.url?:"")}
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(c==null)"講座を追加" else "講座を編集")},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp)){OutlinedTextField(title,{title=it},label={Text("講座名")});OutlinedTextField(provider,{provider=it},label={Text("提供元")});OutlinedTextField(progress,{progress=it.filter(Char::isDigit)},label={Text("進捗（0～100）")});OutlinedTextField(dateText,{dateText=it},label={Text("期限 yyyy/MM/dd")});OutlinedTextField(url,{url=it},label={Text("講座URL")})}},confirmButton={TextButton(onClick={val millis=parseDate(dateText);onSave(Course(c?.id?:0,title,provider,(progress.toIntOrNull()?:0).coerceIn(0,100),millis,url))},enabled=title.isNotBlank()&&provider.isNotBlank()){Text("保存")}},dismissButton={TextButton(onClick=onDismiss){Text("キャンセル")}})
}
private fun parseDate(value:String):Long{if(value.isBlank())return 0L;return try{SimpleDateFormat("yyyy/MM/dd",Locale.JAPAN).parse(value)?.time?:0L}catch(e:Exception){0L}}
