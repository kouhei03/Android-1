/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanjipractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kanjipractice.data.KanjiCard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KanjiPracticeTheme { KanjiPracticeApp() } }
    }
}

@Composable
fun KanjiPracticeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF1565C0), secondary = Color(0xFF607D8B),
            tertiary = Color(0xFFEF6C00), background = Color(0xFFF5F8FC),
            surface = Color(0xFFFFFFFF)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanjiPracticeApp(viewModel: KanjiPracticeViewModel = viewModel()) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val allCards by viewModel.allCards.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val level by viewModel.level.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<KanjiCard?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var quizCard by remember { mutableStateOf<KanjiCard?>(null) }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("漢字練習", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("漢字・意味を検索") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("すべて", "N5", "N4").forEach { item ->
                    FilterChip(selected = level == item, onClick = { viewModel.setLevel(item) }, label = { Text(item) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("収録 ${allCards.size} 字", style = MaterialTheme.typography.titleMedium)
                Row {
                    if (cards.isNotEmpty()) Button(onClick = { quizCard = cards.random() }) { Text("クイズ") }
                    Spacer(Modifier.size(8.dp))
                    IconButton(onClick = { showAdd = true }) { Icon(Icons.Filled.Add, "追加") }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cards, key = { it.id }) { card ->
                    KanjiRow(card, onMastery = { viewModel.setMastery(card, (card.mastery + 1) % 6) }, onEdit = { editing = card }, onDelete = { viewModel.delete(card) })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
    if (showAdd) CardDialog(null, { showAdd = false }, { viewModel.add(it); showAdd = false })
    editing?.let { card -> CardDialog(card, { editing = null }, { viewModel.update(it); editing = null }) }
    quizCard?.let { card ->
        val choices = remember(card.id) { (allCards.filter { it.id != card.id }.shuffled().take(3).map { it.meaning } + card.meaning).shuffled() }
        var answered by remember(card.id) { mutableStateOf<String?>(null) }
        AlertDialog(onDismissRequest = { quizCard = null }, title = { Text("漢字クイズ") }, text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, Modifier.fillMaxWidth()) {
                Text(card.character, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                Text("読み：${if (card.onReading.isNotEmpty()) card.onReading else card.kunReading}")
                Spacer(Modifier.height(8.dp))
                choices.forEach { choice ->
                    Button(onClick = { answered = choice }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(choice) }
                    Spacer(Modifier.height(4.dp))
                }
                answered?.let { Text(if (it == card.meaning) "正解！" else "正解は「${card.meaning}」") }
            }
        }, confirmButton = { TextButton(onClick = { if (answered == card.meaning) viewModel.setMastery(card, card.mastery + 1); quizCard = null }) { Text("次へ") } })
    }
}

@Composable
private fun KanjiRow(card: KanjiCard, onMastery: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(card.character, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(end = 12.dp))
                Column(Modifier.weight(1f)) {
                    Text(card.meaning, fontWeight = FontWeight.SemiBold)
                    Text("音 ${card.onReading}・訓 ${card.kunReading}", style = MaterialTheme.typography.bodySmall)
                    Text("${card.level}・${card.strokeCount}画", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Filled.EditOutlined, "編集") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) }
            }
            TextButton(onClick = onMastery) { Text("習熟度 ${card.mastery}/5") }
            LinearProgressIndicator(progress = card.mastery / 5f, modifier = Modifier.fillMaxWidth())
            StrokeGrid(card.character)
        }
    }
}

@Composable
private fun StrokeGrid(character: String) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    Canvas(Modifier.fillMaxWidth().height(180.dp).pointerInput(character) {
        detectDragGestures(
            onDragStart = { current = listOf(it) },
            onDrag = { change, _ -> current = current + change.position },
            onDragEnd = { strokes.add(current.toList()); current = emptyList() }
        )
    }) {
        val w = size.width; val h = size.height
        drawLine(Color.LightGray, Offset(w/2,0f), Offset(w/2,h), Stroke(1f))
        drawLine(Color.LightGray, Offset(0f,h/2), Offset(w,h/2), Stroke(1f))
        drawRect(Color(0x22888888), style = Stroke(2f))
        (strokes + listOf(current)).forEach { pathPoints ->
            if (pathPoints.size > 1) for (i in 1 until pathPoints.size) drawLine(Color(0xFF1565C0), pathPoints[i-1], pathPoints[i], Stroke(5f))
        }
    }
}

@Composable
private fun CardDialog(card: KanjiCard?, onDismiss: () -> Unit, onConfirm: (KanjiCard) -> Unit) {
    var character by remember(card) { mutableStateOf(card?.character ?: "") }
    var meaning by remember(card) { mutableStateOf(card?.meaning ?: "") }
    var onReading by remember(card) { mutableStateOf(card?.onReading ?: "") }
    var kunReading by remember(card) { mutableStateOf(card?.kunReading ?: "") }
    var level by remember(card) { mutableStateOf(card?.level ?: "N5") }
    var strokes by remember(card) { mutableStateOf(card?.strokeCount?.toString() ?: "1") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (card == null) "漢字を追加" else "漢字を編集") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(character, { character = it.take(1) }, label = { Text("漢字") }, singleLine = true)
            OutlinedTextField(meaning, { meaning = it }, label = { Text("意味") }, singleLine = true)
            OutlinedTextField(onReading, { onReading = it }, label = { Text("音読み") }, singleLine = true)
            OutlinedTextField(kunReading, { kunReading = it }, label = { Text("訓読み") }, singleLine = true)
            OutlinedTextField(level, { level = it }, label = { Text("級（N5/N4）") }, singleLine = true)
            OutlinedTextField(strokes, { strokes = it.filter(Char::isDigit) }, label = { Text("画数") }, singleLine = true)
        }
    }, confirmButton = { TextButton(onClick = {
        val count = strokes.toIntOrNull() ?: 1
        onConfirm(KanjiCard(card?.id ?: 0, character, meaning, onReading, kunReading, level, count, card?.mastery ?: 0))
    }, enabled = character.isNotBlank() && meaning.isNotBlank()) { Text("保存") } }, dismissButton = { TextButton(onDismiss) { Text("キャンセル") } })
}
