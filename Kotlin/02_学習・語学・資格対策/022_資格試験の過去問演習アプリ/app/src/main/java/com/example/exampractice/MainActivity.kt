/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.exampractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exampractice.data.ExamQuestion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { ExamTheme { ExamApp() } } }
}

@Composable
fun ExamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(primary = Color(0xFF1565C0), background = Color(0xFFF7FAFF)), content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamApp(vm: ExamViewModel = viewModel()) {
    val questions by vm.questions.collectAsStateWithLifecycle(); val categories by vm.categories.collectAsStateWithLifecycle(); val category by vm.category.collectAsStateWithLifecycle(); val search by vm.search.collectAsStateWithLifecycle(); val sessions by vm.sessions.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<ExamQuestion?>(null) }
    BackHandler(enabled = selected != null) { selected = null }
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("資格試験演習", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        if (selected == null) Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(search, vm::setSearch, label = { Text("問題を検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp)); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { categories.forEach { item -> FilterChip(item == category, { vm.setCategory(item) }, label = { Text(item) }) } }
            Spacer(Modifier.height(8.dp)); Text("スコア履歴 ${sessions.take(3).joinToString(" / ") { "${it.correct}/${it.total}" }}")
            Spacer(Modifier.height(8.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(questions, key = { it.id }) { q -> Card(Modifier.fillMaxWidth(), onClick = { selected = q }) { Column(Modifier.padding(16.dp)) { Text(q.category, style = MaterialTheme.typography.labelMedium); Text(q.text, style = MaterialTheme.typography.titleMedium) } } } }
            if (sessions.isNotEmpty()) TextButton(onClick = vm::reset) { Text("履歴をリセット") }
        } else Practice(q = selected!!, vm = vm, onClose = { selected = null })
    }
}

@Composable
private fun Practice(q: ExamQuestion, vm: ExamViewModel, onClose: () -> Unit) {
    var chosen by remember(q.id) { mutableIntStateOf(-1) }
    var saved by remember(q.id) { mutableStateOf(false) }
    val options = q.options.split("|")
    Column(Modifier.padding(16.dp).fillMaxSize()) {
        TextButton(onClick = onClose) { Text("← 問題一覧") }; Text(q.category, style = MaterialTheme.typography.labelLarge); Spacer(Modifier.height(8.dp)); Text(q.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp)); options.forEachIndexed { i, option -> Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), onClick = { if (chosen == -1) chosen = i }) { Text("${i + 1}. $option", Modifier.padding(16.dp)) } }
        if (chosen >= 0) { Spacer(Modifier.height(12.dp)); val correct = chosen == q.answerIndex; Text(if (correct) "正解！" else "不正解") ; Text(q.explanation); if (!saved) Button(onClick = { vm.saveSession(q.category, if (correct) 1 else 0, 1); saved = true }, Modifier.fillMaxWidth()) { Text("結果を保存") } }
    }
}
