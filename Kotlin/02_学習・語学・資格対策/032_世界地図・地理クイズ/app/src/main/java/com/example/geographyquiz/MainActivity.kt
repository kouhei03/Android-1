/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.geographyquiz
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.geographyquiz.data.GeoQuestion
// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{GeoTheme{GeoApp()}}}}
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun GeoTheme(content:@Composable()->Unit){MaterialTheme(colorScheme=androidx.compose.material3.lightColorScheme(primary=Color(0xFF00838F),secondary=Color(0xFF26A69A),tertiary=Color(0xFFFFB300),background=Color(0xFFF2FBFA),surface=Color.White),content=content)}
// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable fun GeoApp(vm:GeoQuizViewModel= viewModel()){
 val all by vm.all.collectAsStateWithLifecycle();val items by vm.questions.collectAsStateWithLifecycle();val query by vm.query.collectAsStateWithLifecycle();val region by vm.region.collectAsStateWithLifecycle()
 var quiz by remember{mutableStateOf<GeoQuestion?>(null)};var score by remember{mutableIntStateOf(0)};var streak by remember{mutableIntStateOf(0)};var editing by remember{mutableStateOf<GeoQuestion?>(null)};var adding by remember{mutableStateOf(false)}
 val regions=listOf("すべて","アジア","ヨーロッパ","アフリカ","北米","南米","オセアニア")
 Scaffold(topBar={CenterAlignedTopAppBar(title={Text("世界地理クイズ",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.background))},containerColor=MaterialTheme.colorScheme.background){p->
     // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
  Column(Modifier.fillMaxSize().padding(p).padding(horizontal=16.dp)){
      // ブロック詳細: Columnは子要素を縦方向に配置します。
   Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("スコア",Modifier.weight(1f));Text("$score",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold);Spacer(Modifier.width(16.dp));Text("連続 $streak")}}
       // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
   Spacer(Modifier.height(8.dp));OutlinedTextField(query,{vm.setQuery(it)},label={Text("国・首都・コード検索")},singleLine=true,modifier=Modifier.fillMaxWidth())
   Spacer(Modifier.height(8.dp));LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){items(regions){r->FilterChip(selected=region==r,onClick={vm.setRegion(r)},label={Text(r)})}}
   Spacer(Modifier.height(8.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("地図チップ",style=MaterialTheme.typography.titleMedium);Row{TextButton(onClick={score=0;streak=0}){Text("リセット")};IconButton(onClick={adding=true}){Icon(Icons.Filled.Add,"追加")};if(all.isNotEmpty())Button(onClick={quiz=items.randomOrNull()?:all.random()}){Text("クイズ")}}}
       // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
   LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(items,key={it.id}){q->Card(Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.secondaryContainer,CircleShape),contentAlignment=Alignment.Center){Text(q.code,fontWeight=FontWeight.Bold)};Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(q.country,fontWeight=FontWeight.Bold);Text("${q.region}・首都 ${q.capital}",style=MaterialTheme.typography.bodyMedium)};IconButton(onClick={editing=q}){Icon(Icons.Filled.EditOutlined,"編集")};IconButton(onClick={vm.delete(q)}){Icon(Icons.Filled.DeleteOutline,"削除",tint=MaterialTheme.colorScheme.error)}}}};item{Spacer(Modifier.height(16.dp))}}
       // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
  }
 }
 quiz?.let{q->val choices=remember(q.id){(all.filter{it.id!=q.id}.shuffled().take(3).map{it.capital}+q.capital).shuffled()};var answer by remember(q.id){mutableStateOf<String?>(null)}
  AlertDialog(onDismissRequest={quiz=null},title={Text("首都はどこ？")},text={Column(horizontalAlignment=Alignment.CenterHorizontally){Text(q.country,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));choices.forEach{c->Button(onClick={if(answer==null){answer=c;if(c==q.correctAnswer){score++;streak++}else streak=0}},modifier=Modifier.fillMaxWidth()){Text(c)};Spacer(Modifier.height(4.dp))};answer?.let{Text(if(it==q.correctAnswer)"正解！" else "正解は ${q.correctAnswer}")}}},confirmButton={TextButton(onClick={quiz=null}){Text("次へ")}})
 }
 if(adding)GeoDialog(null,{adding=false}){vm.add(it);adding=false};editing?.let{q->GeoDialog(q,{editing=null}){vm.update(it);editing=null}}
}
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable private fun GeoDialog(q:GeoQuestion?,onDismiss:()->Unit,onSave:(GeoQuestion)->Unit){
 var country by remember(q){mutableStateOf(q?.country?:"")};var capital by remember(q){mutableStateOf(q?.capital?:"")};var region by remember(q){mutableStateOf(q?.region?:"アジア")};var code by remember(q){mutableStateOf(q?.code?:"")}
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(q==null)"国を追加" else "国を編集")},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp)){OutlinedTextField(country,{country=it},label={Text("国名")});OutlinedTextField(capital,{capital=it},label={Text("首都")});OutlinedTextField(region,{region=it},label={Text("地域")});OutlinedTextField(code,{code=it.uppercase().take(2)},label={Text("国コード")})}},confirmButton={TextButton(onClick={onSave(GeoQuestion(q?.id?:0,country,capital,region,code,"首都",capital))},enabled=country.isNotBlank()&&capital.isNotBlank()){Text("保存")}},dismissButton={TextButton(onClick=onDismiss){Text("キャンセル")}})
}
