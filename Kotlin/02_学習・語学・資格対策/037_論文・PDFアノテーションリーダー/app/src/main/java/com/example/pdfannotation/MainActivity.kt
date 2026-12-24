/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pdfannotation

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pdfannotation.data.PdfNote

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PdfTheme { PdfApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PdfTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFFB3261E),
            background = androidx.compose.ui.graphics.Color(0xFFFFFBFE),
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
fun PdfApp(viewModel: PdfViewModel = viewModel()) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var addDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val openDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "PDFノート"
            viewModel.add(name, uri.toString())
        }
    }

    BackHandler(enabled = selectedId != null) { selectedId = null }
    val selected = notes.find { it.id == selectedId }
    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text(if (selected != null) "文書エディター" else "論文PDFリーダー", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (selected != null) {
            DocumentEditor(selected, onBack = { selectedId = null }, onSave = viewModel::save)
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("タイトル・本文を検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    Button(onClick = { openDocument.launch(arrayOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) }) { Text("文書を開く") }
                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                    Button(onClick = { addDialog = true }) { Icon(Icons.Filled.Add, null); Text("ノート追加") }
                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    items(notes, key = { it.id }) { note ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        Card(modifier = Modifier.fillMaxWidth().clickable { selectedId = note.id }) {
                            // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                                Column(modifier = Modifier.weight(1f)) {
                                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                                    Text(note.title, style = MaterialTheme.typography.titleMedium)
                                    Text("ページ ${note.pageNumber}", style = MaterialTheme.typography.labelMedium)
                                    if (note.notes.isNotBlank()) Text(note.notes, maxLines = 2)
                                }
                                IconButton(onClick = { viewModel.delete(note) }) {
                                    Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (addDialog) {
        AddPdfDialog(
            onDismiss = { addDialog = false },
            onConfirm = { title, uri -> viewModel.add(title, uri); addDialog = false },
            openDocument = openDocument
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun AddPdfDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit, openDocument: androidx.activity.compose.ManagedActivityResultLauncher<Array<String>, Uri?>) {
    var title by remember { mutableStateOf("") }
    var uri by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PDFノートを追加") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(8.dp))
                Button(onClick = { openDocument.launch(arrayOf("application/pdf", "text/plain")) }) { Text(if (uri.isBlank()) "ファイルを選択" else "ファイル選択済み") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, uri) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun DocumentEditor(note: PdfNote, onBack: () -> Unit, onSave: (PdfNote, String, String, String, Int) -> Unit) {
    var title by remember(note.id) { mutableStateOf(note.title) }
    var documentText by remember(note.id) { mutableStateOf(note.documentText) }
    var notes by remember(note.id) { mutableStateOf(note.notes) }
    var page by remember(note.id) { mutableStateOf(note.pageNumber.toString()) }
    val context = LocalContext.current
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { it.write("$title\n\n$documentText\n\nメモ\n$notes".toByteArray(Charsets.UTF_8)) }
        }
    }
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(title, { title = it }, label = { Text("タイトル") }, modifier = Modifier.fillMaxWidth())
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(page, { page = it.filter(Char::isDigit) }, label = { Text("ページ番号") }, modifier = Modifier.fillMaxWidth())
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(documentText, { documentText = it }, label = { Text("文書テキスト") }, modifier = Modifier.fillMaxWidth().height(180.dp))
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(notes, { notes = it }, label = { Text("アノテーション・メモ") }, modifier = Modifier.fillMaxWidth().height(140.dp))
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
            Button(onClick = { onSave(note, title, documentText, notes, page.toIntOrNull() ?: 1) }) { Text("保存") }
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            Button(onClick = { export.launch("${title}.txt") }) { Text("テキストを書き出し") }
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            IconButton(onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "$title\n\n$documentText\n\nメモ\n$notes")
                }
                context.startActivity(Intent.createChooser(intent, "共有"))
            }) { Icon(Icons.Filled.Share, "共有") }
        }
        TextButton(onClick = onBack) { Text("一覧へ戻る") }
    }
}
