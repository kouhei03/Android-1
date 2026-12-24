/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.spacedrepetition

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SpacedTheme { SpacedApp() } }
    }
}

@Composable
fun SpacedTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6750A4),
        background = androidx.compose.ui.graphics.Color(0xFFF8F7FB),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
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
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("復習スケジュール", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("カード数\n${allCards.size}", fontWeight = FontWeight.Bold)
                    Text("復習予定\n$dueCount", fontWeight = FontWeight.Bold)
                    val reviewed = allCards.sumOf { it.reviews }
                    Text("復習回数\n$reviewed", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("表面") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("裏面") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Button(onClick = { viewModel.add(front, back); front = ""; back = "" }, enabled = front.trim().isNotEmpty() && back.trim().isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null); Text("カードを追加")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = query, onValueChange = viewModel::setQuery, label = { Text("検索") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                ReviewFilter.entries.forEach { item ->
                    FilterChip(selected = filter == item, onClick = { viewModel.setFilter(item) }, label = { Text(item.label) })
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(cards, key = { it.id }) { card ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(card.front, style = MaterialTheme.typography.titleMedium)
                            if (revealedId == card.id) {
                                Text(card.back, modifier = Modifier.padding(top = 6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    Button(onClick = { viewModel.schedule(card, "again"); revealedId = null }) { Text("もう一度") }
                                    Button(onClick = { viewModel.schedule(card, "good"); revealedId = null }) { Text("普通") }
                                    Button(onClick = { viewModel.schedule(card, "easy"); revealedId = null }) { Text("簡単") }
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
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(back, { back = it }, label = { Text("裏面") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(front, back) }, enabled = front.trim().isNotEmpty() && back.trim().isNotEmpty()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
