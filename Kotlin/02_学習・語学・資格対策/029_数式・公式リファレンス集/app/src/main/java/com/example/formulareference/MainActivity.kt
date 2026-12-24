/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.formulareference

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.formulareference.data.Formula

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FormulaReferenceTheme { FormulaReferenceApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun FormulaReferenceTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF3949AB),
        secondary = androidx.compose.ui.graphics.Color(0xFF5C6BC0),
        tertiary = androidx.compose.ui.graphics.Color(0xFF00838F),
        background = androidx.compose.ui.graphics.Color(0xFFF7F8FF),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun FormulaReferenceApp(viewModel: FormulaViewModel = viewModel()) {
    val formulas by viewModel.formulas.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val selected by viewModel.selectedCategory.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var dialogFormula by remember { mutableStateOf<Formula?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = { CenterAlignedTopAppBar(title = { Text("公式リファレンス", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
        floatingActionButton = { FloatingActionButton(onClick = { dialogFormula = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "追加") } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(query, { query = it; viewModel.setQuery(it) }, Modifier.fillMaxWidth(), label = { Text("タイトル・式・説明を検索") }, shape = RoundedCornerShape(14.dp))
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                categories.forEach { category ->
                    FilterChip(selected = selected == category, onClick = { viewModel.setCategory(category) }, label = { Text(category) })
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(formulas, key = { it.id }) { formula ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                    FormulaCard(formula,
                        onFavorite = { viewModel.toggleFavorite(formula) },
                        onEdit = { dialogFormula = formula; showDialog = true },
                        onDelete = { viewModel.delete(formula) })
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
    if (showDialog) FormulaDialog(dialogFormula, onDismiss = { showDialog = false }, onConfirm = { category, title, expression, description ->
        if (dialogFormula == null) viewModel.add(category, title, expression, description) else viewModel.update(dialogFormula!!, category, title, expression, description)
        showDialog = false
    })
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun FormulaCard(formula: Formula, onFavorite: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Column(Modifier.padding(16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(Modifier.fillMaxWidth()) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Column(Modifier.weight(1f)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    Text(formula.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(formula.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onFavorite) { Icon(if (formula.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "お気に入り") }
            }
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                Row(Modifier.padding(12.dp)) {
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    Text(formula.expression, Modifier.weight(1f), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = {
                        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        manager.setPrimaryClip(ClipData.newPlainText("公式", formula.expression))
                    }) { Icon(Icons.Filled.ContentCopy, contentDescription = "コピー") }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(formula.description)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "編集") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "削除") }
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun FormulaDialog(formula: Formula?, onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var category by remember(formula) { mutableStateOf(formula?.category ?: "") }
    var title by remember(formula) { mutableStateOf(formula?.title ?: "") }
    var expression by remember(formula) { mutableStateOf(formula?.expression ?: "") }
    var description by remember(formula) { mutableStateOf(formula?.description ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (formula == null) "公式を追加" else "公式を編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                OutlinedTextField(category, { category = it }, label = { Text("カテゴリ") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(expression, { expression = it }, label = { Text("式（プレーンテキスト）") })
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                OutlinedTextField(description, { description = it }, label = { Text("説明") }, maxLines = 4)
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(category, title, expression, description) }, enabled = category.isNotBlank() && title.isNotBlank() && expression.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
