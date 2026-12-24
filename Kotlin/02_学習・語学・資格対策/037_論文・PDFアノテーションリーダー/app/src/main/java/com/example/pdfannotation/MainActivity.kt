/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pdfannotation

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PdfTheme { PdfApp() } }
    }
}

@Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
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
        topBar = {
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
                OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("タイトル・本文を検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { openDocument.launch(arrayOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) }) { Text("文書を開く") }
                    Button(onClick = { addDialog = true }) { Icon(Icons.Filled.Add, null); Text("ノート追加") }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    items(notes, key = { it.id }) { note ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { selectedId = note.id }) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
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
                Spacer(Modifier.height(8.dp))
                Button(onClick = { openDocument.launch(arrayOf("application/pdf", "text/plain")) }) { Text(if (uri.isBlank()) "ファイルを選択" else "ファイル選択済み") }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, uri) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}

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
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(title, { title = it }, label = { Text("タイトル") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(page, { page = it.filter(Char::isDigit) }, label = { Text("ページ番号") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(documentText, { documentText = it }, label = { Text("文書テキスト") }, modifier = Modifier.fillMaxWidth().height(180.dp))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(notes, { notes = it }, label = { Text("アノテーション・メモ") }, modifier = Modifier.fillMaxWidth().height(140.dp))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onSave(note, title, documentText, notes, page.toIntOrNull() ?: 1) }) { Text("保存") }
            Button(onClick = { export.launch("${title}.txt") }) { Text("テキストを書き出し") }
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
