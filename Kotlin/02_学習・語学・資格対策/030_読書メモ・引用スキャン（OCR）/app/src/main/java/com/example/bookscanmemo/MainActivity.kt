/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.bookscanmemo

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { BookScanMemoTheme { BookScanMemoApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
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

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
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
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = { CenterAlignedTopAppBar(title = { Text("読書メモ", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
        floatingActionButton = { FloatingActionButton(onClick = { dialogMemo = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "追加") } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(query, { query = it; viewModel.setQuery(it) }, Modifier.fillMaxWidth(), label = { Text("書名・著者・引用・メモを検索") }, shape = RoundedCornerShape(14.dp))
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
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
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(memos, key = { it.id }) { memo ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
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

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun MemoCard(memo: BookMemo, onFavorite: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Column(Modifier.padding(16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(Modifier.fillMaxWidth()) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Column(Modifier.weight(1f)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    Text(memo.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("著者：${memo.author.ifBlank { "不明" }}　P.${memo.page}", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onFavorite) { Icon(if (memo.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "お気に入り") }
            }
            if (memo.quote.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                    Text("「${memo.quote}」", Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (memo.memo.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(memo.memo)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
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

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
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
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                OutlinedTextField(title, { title = it }, label = { Text("書名") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(author, { author = it }, label = { Text("著者") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(quote, { quote = it }, label = { Text("引用文") }, maxLines = 5)
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(memoText, { memoText = it }, label = { Text("メモ") }, maxLines = 4)
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(page, { page = it }, label = { Text("ページ") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, author, quote, memoText, page.toIntOrNull() ?: 0) }, enabled = title.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
