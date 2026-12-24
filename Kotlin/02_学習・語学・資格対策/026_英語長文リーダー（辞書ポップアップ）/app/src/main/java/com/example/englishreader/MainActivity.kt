/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.englishreader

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.englishreader.data.ReaderDocument

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { EnglishReaderTheme { EnglishReaderApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun EnglishReaderTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF1565C0),
        secondary = androidx.compose.ui.graphics.Color(0xFF42A5F5),
        tertiary = androidx.compose.ui.graphics.Color(0xFF00897B),
        background = androidx.compose.ui.graphics.Color(0xFFF5F9FF),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun EnglishReaderApp(viewModel: ReaderViewModel = viewModel()) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var screen by remember { mutableStateOf<ReaderScreen>(ReaderScreen.List) }
    var editing by remember { mutableStateOf<ReaderDocument?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = screen !is ReaderScreen.List) { screen = ReaderScreen.List }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text(if (screen is ReaderScreen.List) "英語リーダー" else "本文リーダー", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (screen is ReaderScreen.List) FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "新規")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (val current = screen) {
            is ReaderScreen.List -> DocumentList(
                documents, query, Modifier.padding(padding),
                onQuery = viewModel::setQuery,
                onOpen = { screen = ReaderScreen.Reader(it) },
                onEdit = { editing = it; showDialog = true },
                onDelete = viewModel::delete
            )
            is ReaderScreen.Reader -> ReaderScreenView(
                document = current.document,
                modifier = Modifier.padding(padding),
                onProgress = { viewModel.updateProgress(current.document, it) }
            )
        }
    }
    if (showDialog) DocumentDialog(
        document = editing,
        onDismiss = { showDialog = false },
        onConfirm = { title, body ->
            if (editing == null) viewModel.add(title, body) else viewModel.update(editing!!, title, body)
            showDialog = false
        }
    )
}

private sealed interface ReaderScreen {
    data object List : ReaderScreen
    // ブロック設定: データモデル。画面、ViewModel、Roomで共有するフィールドを定義します。
    data class Reader(val document: ReaderDocument) : ReaderScreen
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun DocumentList(
    documents: List<ReaderDocument>,
    query: String,
    modifier: Modifier,
    onQuery: (String) -> Unit,
    onOpen: (ReaderDocument) -> Unit,
    onEdit: (ReaderDocument) -> Unit,
    onDelete: (ReaderDocument) -> Unit
) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), label = { Text("タイトル・本文を検索") }, shape = RoundedCornerShape(14.dp))
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
            items(documents, key = { it.id }) { document ->
                // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                Card(Modifier.fillMaxWidth().clickable { onOpen(document) }) {
                    // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                    Column(Modifier.padding(14.dp)) {
                        // ブロック詳細: Columnは子要素を縦方向に配置します。
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                            Text(document.title, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onEdit(document) }) { Icon(Icons.Filled.Edit, contentDescription = "編集") }
                            IconButton(onClick = { onDelete(document) }) { Icon(Icons.Filled.Delete, contentDescription = "削除") }
                        }
                        Text(document.body.take(80) + if (document.body.length > 80) "…" else "", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(progress = { document.progress / 100f }, modifier = Modifier.fillMaxWidth())
                        Text("${document.progress}%", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

private val miniDictionary = mapOf(
    "learning" to "学習", "learn" to "学ぶ", "study" to "勉強する",
    "english" to "英語", "reader" to "読者／文章", "language" to "言語",
    "daily" to "毎日の", "progress" to "進歩", "the" to "その／あの",
    "and" to "そして", "with" to "～と一緒に", "practice" to "練習"
)

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun ReaderScreenView(document: ReaderDocument, modifier: Modifier, onProgress: (Int) -> Unit) {
    var progress by remember(document.id) { mutableStateOf(document.progress.toFloat()) }
    var textSize by remember { mutableStateOf(18f) }
    var lookup by remember { mutableStateOf("") }
    val bodyWords = document.body.split(Regex("\\s+"))

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        Text(document.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = lookup, onValueChange = { lookup = it }, modifier = Modifier.fillMaxWidth(), label = { Text("単語を検索") }, shape = RoundedCornerShape(14.dp))
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        val lookupKey = lookup.trim().lowercase()
        if (lookupKey.isNotEmpty()) Text(miniDictionary[lookupKey] ?: "辞書に登録がありません", Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.primary)
        Text("文字サイズ", style = MaterialTheme.typography.labelLarge)
        Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 14f..24f)
        Text("進捗 ${progress.toInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = progress, onValueChange = { progress = it }, onValueChangeFinished = { onProgress(progress.toInt()) }, valueRange = 0f..100f)
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
            SelectionContainer {
                Column(Modifier.padding(16.dp)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    bodyWords.forEach { word ->
                        Text(
                            text = "$word ",
                            fontSize = textSize.sp,
                            modifier = Modifier.clickable { lookup = word.replace(Regex("[^A-Za-z]"), "").lowercase() }
                        )
                    }
                }
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun DocumentDialog(document: ReaderDocument?, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember(document) { mutableStateOf(document?.title ?: "") }
    var body by remember(document) { mutableStateOf(document?.body ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (document == null) "文書を追加" else "文書を編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(body, { body = it }, label = { Text("本文（英語）") }, modifier = Modifier.fillMaxWidth(), maxLines = 8)
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, body) }, enabled = title.isNotBlank() && body.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
