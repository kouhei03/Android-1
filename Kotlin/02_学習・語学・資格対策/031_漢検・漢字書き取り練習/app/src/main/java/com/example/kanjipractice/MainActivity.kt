/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.kanjipractice

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KanjiPracticeTheme { KanjiPracticeApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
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

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun KanjiPracticeApp(viewModel: KanjiPracticeViewModel = viewModel()) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val allCards by viewModel.allCards.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val level by viewModel.level.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<KanjiCard?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var quizCard by remember { mutableStateOf<KanjiCard?>(null) }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = { CenterAlignedTopAppBar(title = { Text("漢字練習", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("漢字・意味を検索") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                listOf("すべて", "N5", "N4").forEach { item ->
                    FilterChip(selected = level == item, onClick = { viewModel.setLevel(item) }, label = { Text(item) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Text("収録 ${allCards.size} 字", style = MaterialTheme.typography.titleMedium)
                Row {
                    if (cards.isNotEmpty()) Button(onClick = { quizCard = cards.random() }) { Text("クイズ") }
                    Spacer(Modifier.size(8.dp))
                    IconButton(onClick = { showAdd = true }) { Icon(Icons.Filled.Add, "追加") }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(cards, key = { it.id }) { card ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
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
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                Text(card.character, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                Text("読み：${if (card.onReading.isNotEmpty()) card.onReading else card.kunReading}")
                Spacer(Modifier.height(8.dp))
                choices.forEach { choice ->
                    Button(onClick = { answered = choice }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(choice) }
                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                    Spacer(Modifier.height(4.dp))
                }
                answered?.let { Text(if (it == card.meaning) "正解！" else "正解は「${card.meaning}」") }
            }
        }, confirmButton = { TextButton(onClick = { if (answered == card.meaning) viewModel.setMastery(card, card.mastery + 1); quizCard = null }) { Text("次へ") } })
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun KanjiRow(card: KanjiCard, onMastery: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Column(Modifier.padding(12.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Text(card.character, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(end = 12.dp))
                Column(Modifier.weight(1f)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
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

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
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

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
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
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(character, { character = it.take(1) }, label = { Text("漢字") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            OutlinedTextField(meaning, { meaning = it }, label = { Text("意味") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            OutlinedTextField(onReading, { onReading = it }, label = { Text("音読み") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            OutlinedTextField(kunReading, { kunReading = it }, label = { Text("訓読み") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            OutlinedTextField(level, { level = it }, label = { Text("級（N5/N4）") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            OutlinedTextField(strokes, { strokes = it.filter(Char::isDigit) }, label = { Text("画数") }, singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        }
    }, confirmButton = { TextButton(onClick = {
        val count = strokes.toIntOrNull() ?: 1
        onConfirm(KanjiCard(card?.id ?: 0, character, meaning, onReading, kunReading, level, count, card?.mastery ?: 0))
    }, enabled = character.isNotBlank() && meaning.isNotBlank()) { Text("保存") } }, dismissButton = { TextButton(onDismiss) { Text("キャンセル") } })
}
