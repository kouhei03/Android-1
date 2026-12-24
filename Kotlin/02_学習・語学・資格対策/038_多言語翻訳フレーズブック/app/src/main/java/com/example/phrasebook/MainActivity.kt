/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.phrasebook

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PhraseTheme { PhraseApp() } }
    }
}

@Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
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
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("フレーズブック", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(query, viewModel::setQuery, label = { Text("フレーズを検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pairs) { item -> FilterChip(selected = pair == item, onClick = { viewModel.setPair(item) }, label = { Text(item) }) }
            }
            Row {
                FilterChip(selected = favoritesOnly, onClick = { viewModel.setFavoritesOnly(!favoritesOnly) }, label = { Text("お気に入りのみ") })
                Spacer(Modifier.weight(1f))
                Button(onClick = { adding = true }) { Icon(Icons.Filled.Add, null); Text("追加") }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(phrases, key = { it.id }) { phrase ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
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
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(source, { source = it }, label = { Text("元のフレーズ") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(targetLang, { targetLang = it }, label = { Text("翻訳先の言語") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(target, { target = it }, label = { Text("翻訳文") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(source, target, sourceLang, targetLang) }, enabled = source.trim().isNotEmpty() && target.trim().isNotEmpty()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
