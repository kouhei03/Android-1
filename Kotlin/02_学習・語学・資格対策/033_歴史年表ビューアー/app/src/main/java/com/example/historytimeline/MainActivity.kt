/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.historytimeline
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.historytimeline.data.HistoryEvent
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{HistoryTheme{HistoryApp()}}}}
@Composable fun HistoryTheme(content:@Composable()->Unit){MaterialTheme(colorScheme=androidx.compose.material3.lightColorScheme(primary=Color(0xFF6D4C41),secondary=Color(0xFF8D6E63),tertiary=Color(0xFFBCAAA4),background=Color(0xFFFBF7F4),surface=Color.White),content=content)}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun HistoryApp(vm:HistoryTimelineViewModel= viewModel()){
 val events by vm.events.collectAsStateWithLifecycle();val all by vm.all.collectAsStateWithLifecycle();val query by vm.query.collectAsStateWithLifecycle();val era by vm.era.collectAsStateWithLifecycle()
 var adding by remember{mutableStateOf(false)};var editing by remember{mutableStateOf<HistoryEvent?>(null)}
 val eras=listOf("すべて","飛鳥時代","平安時代","鎌倉時代","室町時代","安土桃山","明治時代","昭和")
 Scaffold(topBar={CenterAlignedTopAppBar(title={Text("歴史年表",fontWeight=FontWeight.Bold)},colors=TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor=MaterialTheme.colorScheme.background))},containerColor=MaterialTheme.colorScheme.background){p->
  Column(Modifier.fillMaxSize().padding(p).padding(horizontal=16.dp)){
   OutlinedTextField(query,{vm.setQuery(it)},label={Text("出来事・年を検索")},singleLine=true,modifier=Modifier.fillMaxWidth())
   Spacer(Modifier.height(8.dp));LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){items(eras){e->FilterChip(selected=era==e,onClick={vm.setEra(e)},label={Text(e)})}}
   Spacer(Modifier.height(8.dp))
   if(events.isNotEmpty()){Text("タイムライン",style=MaterialTheme.typography.titleMedium);LazyRow(Modifier.height(86.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){items(events){e->Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${e.year}",style=MaterialTheme.typography.labelSmall);Canvas(Modifier.width(72.dp).height(52.dp)){drawLine(Color(0xFF8D6E63),Offset(0f,size.height/2),Offset(size.width,size.height/2),3f);drawCircle(Color(0xFF6D4C41),10f,Offset(size.width/2,size.height/2));};Text(e.title,maxLines=1)}}}}
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("出来事 ${all.size}件",style=MaterialTheme.typography.titleMedium);IconButton(onClick={adding=true}){Icon(Icons.Filled.Add,"追加")}}
   LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(events,key={it.id}){e->Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.Top){Text("${e.year}",fontWeight=FontWeight.Bold,modifier=Modifier.width(70.dp));Column(Modifier.weight(1f)){Text(e.title,fontWeight=FontWeight.Bold);Text(e.era,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary);Text(e.description)};IconButton(onClick={vm.toggleFavorite(e)}){Icon(if(e.isFavorite)Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,"お気に入り",tint=if(e.isFavorite)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)};IconButton(onClick={editing=e}){Icon(Icons.Filled.EditOutlined,"編集")};IconButton(onClick={vm.delete(e)}){Icon(Icons.Filled.DeleteOutline,"削除",tint=MaterialTheme.colorScheme.error)}}}};item{Spacer(Modifier.height(16.dp))}}
  }
 }
 if(adding)HistoryDialog(null,{adding=false}){vm.add(it);adding=false};editing?.let{e->HistoryDialog(e,{editing=null}){vm.update(it);editing=null}}
}
@Composable private fun HistoryDialog(e:HistoryEvent?,onDismiss:()->Unit,onSave:(HistoryEvent)->Unit){
 var title by remember(e){mutableStateOf(e?.title?:"")};var year by remember(e){mutableStateOf(e?.year?.toString()?:"")};var era by remember(e){mutableStateOf(e?.era?:"")};var description by remember(e){mutableStateOf(e?.description?:"")}
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(e==null)"出来事を追加" else "出来事を編集")},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp)){OutlinedTextField(title,{title=it},label={Text("出来事")});OutlinedTextField(year,{year=it.filter(Char::isDigit)},label={Text("西暦（年）")});OutlinedTextField(era,{era=it},label={Text("時代")});OutlinedTextField(description,{description=it},label={Text("説明")})}},confirmButton={TextButton(onClick={onSave(HistoryEvent(e?.id?:0,title,year.toIntOrNull()?:0,era,description,e?.isFavorite?:false))},enabled=title.isNotBlank()&&year.toIntOrNull()!=null){Text("保存")}},dismissButton={TextButton(onClick=onDismiss){Text("キャンセル")}})
}
