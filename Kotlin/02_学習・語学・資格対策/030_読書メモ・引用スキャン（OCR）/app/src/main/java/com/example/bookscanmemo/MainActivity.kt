/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.bookscanmemo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookscanmemo.data.BookMemo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { BookScanMemoTheme { BookScanMemoApp() } }
    }
}

@Composable
fun BookScanMemoTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6A4C93),
        secondary = androidx.compose.ui.graphics.Color(0xFF9C7BB0),
        tertiary = androidx.compose.ui.graphics.Color(0xFFC98BB9),
        background = androidx.compose.ui.graphics.Color(0xFFFCF8FF),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookScanMemoApp(viewModel: BookMemoViewModel = viewModel()) {
    val memos by viewModel.memos.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var dialogMemo by remember { mutableStateOf<BookMemo?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            dialogMemo = null
            showDialog = true
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("読書メモ", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
        floatingActionButton = { FloatingActionButton(onClick = { dialogMemo = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "追加") } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(query, { query = it; viewModel.setQuery(it) }, Modifier.fillMaxWidth(), label = { Text("書名・著者・引用・メモを検索") }, shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = favoritesOnly, onClick = {
                    favoritesOnly = !favoritesOnly
                    viewModel.setFavoritesOnly(favoritesOnly)
                }, label = { Text("お気に入り") })
                FilterChip(selected = false, onClick = { cameraLauncher.launch(null) }, label = {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(Modifier.padding(2.dp))
                    Text("カメラ／OCR")
                })
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(memos, key = { it.id }) { memo ->
                    MemoCard(memo,
                        onFavorite = { viewModel.toggleFavorite(memo) },
                        onEdit = { dialogMemo = memo; showDialog = true },
                        onDelete = { viewModel.delete(memo) })
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
    if (showDialog) MemoDialog(dialogMemo, onDismiss = { showDialog = false }, onConfirm = { title, author, quote, memo, page ->
        if (dialogMemo == null) viewModel.add(title, author, quote, memo, page) else viewModel.update(dialogMemo!!, title, author, quote, memo, page)
        showDialog = false
    })
}

@Composable
private fun MemoCard(memo: BookMemo, onFavorite: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(memo.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("著者：${memo.author.ifBlank { "不明" }}　P.${memo.page}", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onFavorite) { Icon(if (memo.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "お気に入り") }
            }
            if (memo.quote.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text("「${memo.quote}」", Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (memo.memo.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(memo.memo)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "『${memo.title}』（${memo.author}） P.${memo.page}\n「${memo.quote}」\nメモ：${memo.memo}")
                    }
                    context.startActivity(Intent.createChooser(intent, "読書メモを共有"))
                }) { Icon(Icons.Filled.Share, contentDescription = "共有") }
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "編集") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "削除") }
            }
        }
    }
}

@Composable
private fun MemoDialog(memo: BookMemo?, onDismiss: () -> Unit, onConfirm: (String, String, String, String, Int) -> Unit) {
    var title by remember(memo) { mutableStateOf(memo?.title ?: "") }
    var author by remember(memo) { mutableStateOf(memo?.author ?: "") }
    var quote by remember(memo) { mutableStateOf(memo?.quote ?: "") }
    var memoText by remember(memo) { mutableStateOf(memo?.memo ?: "") }
    var page by remember(memo) { mutableStateOf(memo?.page?.toString() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (memo == null) "読書メモを追加" else "読書メモを編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("書名") })
                OutlinedTextField(author, { author = it }, label = { Text("著者") })
                OutlinedTextField(quote, { quote = it }, label = { Text("引用文") }, maxLines = 5)
                OutlinedTextField(memoText, { memoText = it }, label = { Text("メモ") }, maxLines = 4)
                OutlinedTextField(page, { page = it }, label = { Text("ページ") })
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, author, quote, memoText, page.toIntOrNull() ?: 0) }, enabled = title.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
