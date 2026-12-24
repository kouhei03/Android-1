/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.spacedrepetition

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spacedrepetition.data.ReviewCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SpacedTheme { SpacedApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun SpacedTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6750A4),
        background = androidx.compose.ui.graphics.Color(0xFFF8F7FB),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun SpacedApp(viewModel: ReviewViewModel = viewModel()) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val allCards by viewModel.allCards.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<ReviewCard?>(null) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    val dueCount = allCards.count { it.nextReviewAt <= System.currentTimeMillis() }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text("復習スケジュール", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Card(modifier = Modifier.fillMaxWidth()) {
                // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    Text("カード数\n${allCards.size}", fontWeight = FontWeight.Bold)
                    Text("復習予定\n$dueCount", fontWeight = FontWeight.Bold)
                    val reviewed = allCards.sumOf { it.reviews }
                    Text("復習回数\n$reviewed", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("表面") }, modifier = Modifier.fillMaxWidth())
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("裏面") }, modifier = Modifier.fillMaxWidth())
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(6.dp))
            Button(onClick = { viewModel.add(front, back); front = ""; back = "" }, enabled = front.trim().isNotEmpty() && back.trim().isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                Icon(Icons.Filled.Add, contentDescription = null); Text("カードを追加")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                ReviewFilter.entries.forEach { item ->
                    FilterChip(selected = filter == item, onClick = { viewModel.setFilter(item) }, label = { Text(item.label) })
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(cards, key = { it.id }) { card ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                    Card(modifier = Modifier.fillMaxWidth()) {
                        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            // ブロック詳細: Columnは子要素を縦方向に配置します。
                            Text(card.front, style = MaterialTheme.typography.titleMedium)
                            if (revealedId == card.id) {
                                Text(card.back, modifier = Modifier.padding(top = 6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                                    Button(onClick = { viewModel.schedule(card, "again"); revealedId = null }) { Text("もう一度") }
                                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                                    Button(onClick = { viewModel.schedule(card, "good"); revealedId = null }) { Text("普通") }
                                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                                    Button(onClick = { viewModel.schedule(card, "easy"); revealedId = null }) { Text("簡単") }
                                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                                }
                            } else {
                                TextButton(onClick = { revealedId = card.id }) { Text("答えを見る") }
                            }
                            Text("間隔 ${card.intervalDays}日・レビュー${card.reviews}回", style = MaterialTheme.typography.labelMedium)
                            val date = SimpleDateFormat("yyyy/MM/dd", Locale.JAPAN).format(Date(card.nextReviewAt))
                            Text("次回 $date", style = MaterialTheme.typography.labelMedium)
                            Row {
                                IconButton(onClick = { editing = card }) { Icon(Icons.Filled.EditOutlined, "編集") }
                                IconButton(onClick = { viewModel.delete(card) }) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }
    editing?.let { card ->
        EditCardDialog(card, { editing = null }) { newFront, newBack ->
            viewModel.update(card, newFront, newBack); editing = null
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun EditCardDialog(card: ReviewCard, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var front by remember(card.id) { mutableStateOf(card.front) }
    var back by remember(card.id) { mutableStateOf(card.back) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("カードを編集") },
        text = {
            Column {
                OutlinedTextField(front, { front = it }, label = { Text("表面") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(back, { back = it }, label = { Text("裏面") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(front, back) }, enabled = front.trim().isNotEmpty() && back.trim().isNotEmpty()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
