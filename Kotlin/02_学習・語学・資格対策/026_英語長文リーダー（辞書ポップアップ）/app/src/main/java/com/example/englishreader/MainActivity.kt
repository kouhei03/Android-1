/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.englishreader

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { EnglishReaderTheme { EnglishReaderApp() } }
    }
}

@Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnglishReaderApp(viewModel: ReaderViewModel = viewModel()) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var screen by remember { mutableStateOf<ReaderScreen>(ReaderScreen.List) }
    var editing by remember { mutableStateOf<ReaderDocument?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = screen !is ReaderScreen.List) { screen = ReaderScreen.List }

    Scaffold(
        topBar = {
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
    data class Reader(val document: ReaderDocument) : ReaderScreen
}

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
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), label = { Text("タイトル・本文を検索") }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(documents, key = { it.id }) { document ->
                Card(Modifier.fillMaxWidth().clickable { onOpen(document) }) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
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

@Composable
private fun ReaderScreenView(document: ReaderDocument, modifier: Modifier, onProgress: (Int) -> Unit) {
    var progress by remember(document.id) { mutableStateOf(document.progress.toFloat()) }
    var textSize by remember { mutableStateOf(18f) }
    var lookup by remember { mutableStateOf("") }
    val bodyWords = document.body.split(Regex("\\s+"))

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(document.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = lookup, onValueChange = { lookup = it }, modifier = Modifier.fillMaxWidth(), label = { Text("単語を検索") }, shape = RoundedCornerShape(14.dp))
        val lookupKey = lookup.trim().lowercase()
        if (lookupKey.isNotEmpty()) Text(miniDictionary[lookupKey] ?: "辞書に登録がありません", Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.primary)
        Text("文字サイズ", style = MaterialTheme.typography.labelLarge)
        Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 14f..24f)
        Text("進捗 ${progress.toInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = progress, onValueChange = { progress = it }, onValueChangeFinished = { onProgress(progress.toInt()) }, valueRange = 0f..100f)
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            SelectionContainer {
                Column(Modifier.padding(16.dp)) {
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

@Composable
private fun DocumentDialog(document: ReaderDocument?, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember(document) { mutableStateOf(document?.title ?: "") }
    var body by remember(document) { mutableStateOf(document?.body ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (document == null) "文書を追加" else "文書を編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") })
                OutlinedTextField(body, { body = it }, label = { Text("本文（英語）") }, modifier = Modifier.fillMaxWidth(), maxLines = 8)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, body) }, enabled = title.isNotBlank() && body.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
