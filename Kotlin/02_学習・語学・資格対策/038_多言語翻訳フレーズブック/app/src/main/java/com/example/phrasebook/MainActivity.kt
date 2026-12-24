/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.phrasebook

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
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
import com.example.phrasebook.data.TranslationPhrase

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PhraseTheme { PhraseApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PhraseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF006B5F),
            background = androidx.compose.ui.graphics.Color(0xFFF7FBF9),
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
fun PhraseApp(viewModel: PhraseViewModel = viewModel()) {
    val phrases by viewModel.phrases.collectAsStateWithLifecycle()
    val all by viewModel.allPhrases.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val pair by viewModel.pair.collectAsStateWithLifecycle()
    val favoritesOnly by viewModel.favoritesOnly.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<TranslationPhrase?>(null) }
    var adding by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val pairs = listOf("すべて") + all.map { "${it.sourceLang}→${it.targetLang}" }.distinct()

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text("フレーズブック", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(query, viewModel::setQuery, label = { Text("フレーズを検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pairs) { item -> FilterChip(selected = pair == item, onClick = { viewModel.setPair(item) }, label = { Text(item) }) }
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
            }
            Row {
                FilterChip(selected = favoritesOnly, onClick = { viewModel.setFavoritesOnly(!favoritesOnly) }, label = { Text("お気に入りのみ") })
                Spacer(Modifier.weight(1f))
                Button(onClick = { adding = true }) { Icon(Icons.Filled.Add, null); Text("追加") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(phrases, key = { it.id }) { phrase ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                    Card(modifier = Modifier.fillMaxWidth()) {
                        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            // ブロック詳細: Columnは子要素を縦方向に配置します。
                            Text("${phrase.sourceLang}：${phrase.sourceText}", style = MaterialTheme.typography.titleMedium)
                            Text("${phrase.targetLang}：${phrase.targetText}", modifier = Modifier.padding(top = 4.dp))
                            Row {
                                IconButton(onClick = { viewModel.toggleFavorite(phrase) }) {
                                    Icon(if (phrase.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline, "お気に入り", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("フレーズ", "${phrase.sourceText}\n${phrase.targetText}"))
                                }) { Icon(Icons.Filled.ContentCopy, "コピー") }
                                IconButton(onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "${phrase.sourceText}\n${phrase.targetText}") }
                                    context.startActivity(Intent.createChooser(intent, "フレーズを共有"))
                                }) { Icon(Icons.Filled.Share, "共有") }
                                IconButton(onClick = { dialog = phrase }) { Icon(Icons.Filled.EditOutlined, "編集") }
                                IconButton(onClick = { viewModel.delete(phrase) }) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }
    if (adding) {
        PhraseDialog(null, { adding = false }) { source, target, sourceLang, targetLang ->
            viewModel.add(source, target, sourceLang, targetLang); adding = false
        }
    }
    dialog?.let { phrase ->
        PhraseDialog(phrase, { dialog = null }) { source, target, sourceLang, targetLang ->
            viewModel.update(phrase, source, target, sourceLang, targetLang); dialog = null
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun PhraseDialog(phrase: TranslationPhrase?, onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var source by remember(phrase?.id) { mutableStateOf(phrase?.sourceText ?: "") }
    var target by remember(phrase?.id) { mutableStateOf(phrase?.targetText ?: "") }
    var sourceLang by remember(phrase?.id) { mutableStateOf(phrase?.sourceLang ?: "日本語") }
    var targetLang by remember(phrase?.id) { mutableStateOf(phrase?.targetLang ?: "英語") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (phrase == null) "フレーズを追加" else "フレーズを編集") },
        text = {
            Column {
                OutlinedTextField(sourceLang, { sourceLang = it }, label = { Text("元の言語") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(source, { source = it }, label = { Text("元のフレーズ") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(targetLang, { targetLang = it }, label = { Text("翻訳先の言語") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(target, { target = it }, label = { Text("翻訳文") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(source, target, sourceLang, targetLang) }, enabled = source.trim().isNotEmpty() && target.trim().isNotEmpty()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
