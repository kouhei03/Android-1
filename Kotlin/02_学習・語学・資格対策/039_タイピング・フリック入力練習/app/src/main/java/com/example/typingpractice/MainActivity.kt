/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.typingpractice

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.typingpractice.data.TypingText
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TypingTheme { TypingApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun TypingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF356A38),
            background = androidx.compose.ui.graphics.Color(0xFFF7FBF4),
            surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
        ),
        content = content
    )
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun TypingApp(viewModel: TypingViewModel = viewModel()) {
    val texts by viewModel.texts.collectAsStateWithLifecycle()
    val allTexts by viewModel.allTexts.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val difficulty by viewModel.difficulty.collectAsStateWithLifecycle()
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TypingText?>(null) }
    val selected = texts.find { it.id == selectedId } ?: allTexts.find { it.id == selectedId }
    BackHandler(enabled = selectedId != null) { selectedId = null }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text(if (selected != null) "タイピングレース" else "タイピング練習", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (selected != null) {
            RaceScreen(selected, onBack = { selectedId = null }, onFinish = { wpm, accuracy -> viewModel.finish(selected, wpm, accuracy) })
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                val languages = listOf("すべて") + allTexts.map { it.language }.distinct()
                val difficulties = listOf("すべて") + allTexts.map { it.difficulty }.distinct()
                Text("言語", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languages) { item -> FilterChip(selected = language == item, onClick = { viewModel.setLanguage(item) }, label = { Text(item) }) }
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                }
                Text("難易度", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(difficulties) { item -> FilterChip(selected = difficulty == item, onClick = { viewModel.setDifficulty(item) }, label = { Text(item) }) }
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                }
                Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text("練習文を追加") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    items(texts, key = { it.id }) { item ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        Card(modifier = Modifier.fillMaxWidth()) {
                            // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                // ブロック詳細: Columnは子要素を縦方向に配置します。
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text("${item.language}・${item.difficulty}", style = MaterialTheme.typography.labelMedium)
                                Text(item.text, maxLines = 2)
                                Text("最高 ${item.bestWpm.toInt()} WPM・正確率 ${item.bestAccuracy.toInt()}%", style = MaterialTheme.typography.labelMedium)
                                Row {
                                    Button(onClick = { selectedId = item.id }) { Text("スタート") }
                                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                                    IconButton(onClick = { editing = item }) { Icon(Icons.Filled.EditOutlined, "編集") }
                                    IconButton(onClick = { viewModel.delete(item) }) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
                Text("履歴", style = MaterialTheme.typography.titleMedium)
                LazyColumn(modifier = Modifier.height(120.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    items(history) { run ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        val date = SimpleDateFormat("MM/dd HH:mm", Locale.JAPAN).format(Date(run.at))
                        Text("$date  ${run.title}：${run.wpm.toInt()} WPM・${run.accuracy.toInt()}%", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (adding) {
        TypingDialog(null, { adding = false }) { title, languageValue, text, difficultyValue ->
            viewModel.add(title, languageValue, text, difficultyValue); adding = false
        }
    }
    editing?.let { item ->
        TypingDialog(item, { editing = null }) { title, languageValue, text, difficultyValue ->
            viewModel.update(item, title, languageValue, text, difficultyValue); editing = null
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun RaceScreen(item: TypingText, onBack: () -> Unit, onFinish: (Float, Float) -> Unit) {
    var input by remember(item.id) { mutableStateOf("") }
    var elapsedSeconds by remember(item.id) { mutableStateOf(0L) }
    var running by remember(item.id) { mutableStateOf(false) }
    var finished by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(running) {
        if (running && !finished) {
            while (running && !finished) {
                delay(1000)
                elapsedSeconds++
                if (input.length >= item.text.length) {
                    running = false
                    finished = true
                }
            }
        }
    }
    val accuracy = if (input.isEmpty()) 100f else {
        val matches = input.indices.count { it < item.text.length && input[it] == item.text[it] }
        matches * 100f / input.length
    }
    val minutes = (elapsedSeconds.coerceAtLeast(1)).toFloat() / 60f
    val wpm = if (input.isEmpty()) 0f else input.length / 5f / minutes
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        Spacer(Modifier.height(12.dp))
        Text(item.title, style = MaterialTheme.typography.titleLarge)
        Text("${elapsedSeconds}秒　${wpm.toInt()} WPM　正確率 ${accuracy.toInt()}%", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) { Text(item.text, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge) }
            // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(input, { value ->
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            input = value
            if (!running && !finished && value.isNotEmpty()) running = true
            if (value.length >= item.text.length && !finished) {
                finished = true
                running = false
            }
        }, label = { Text("ここに入力") }, modifier = Modifier.fillMaxWidth().height(160.dp))
        Spacer(Modifier.height(8.dp))
        if (finished) {
            Button(onClick = { onFinish(wpm, accuracy); onBack() }) { Text("結果を保存") }
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
        }
        TextButton(onClick = onBack) { Text("一覧へ戻る") }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun TypingDialog(item: TypingText?, onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var title by remember(item?.id) { mutableStateOf(item?.title ?: "") }
    var language by remember(item?.id) { mutableStateOf(item?.language ?: "日本語") }
    var text by remember(item?.id) { mutableStateOf(item?.text ?: "") }
    var difficulty by remember(item?.id) { mutableStateOf(item?.difficulty ?: "初級") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "練習文を追加" else "練習文を編集") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(language, { language = it }, label = { Text("言語") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(difficulty, { difficulty = it }, label = { Text("難易度") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(text, { text = it }, label = { Text("練習テキスト") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, language, text, difficulty) }, enabled = title.trim().isNotEmpty() && text.trim().isNotEmpty()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
