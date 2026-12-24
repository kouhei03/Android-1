/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.studytimer

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studytimer.data.StudyCategory
import com.example.studytimer.data.StudyLog
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { StudyTimerTheme { StudyTimerApp() } } }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun StudyTimerTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(primary = Color(0xFFEF6C00), background = Color(0xFFFFF8F1)), content = content) }

// ブロック設定: 列挙型。固定値と表示ラベルを型安全に管理します。
enum class Range(val label: String) { TODAY("今日"), WEEK("今週"), ALL("全期間") }

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun StudyTimerApp(vm: StudyTimerViewModel = viewModel()) {
    val categories by vm.categories.collectAsStateWithLifecycle(); val logs by vm.logs.collectAsStateWithLifecycle(); var selectedCategory by remember { mutableStateOf<StudyCategory?>(null) }; var running by remember { mutableStateOf(false) }; var seconds by remember { mutableIntStateOf(0) }; var range by remember { mutableStateOf(Range.TODAY) }; var newCategory by remember { mutableStateOf("") }; var editing by remember { mutableStateOf<StudyLog?>(null) }
    LaunchedEffect(running) { while (running) { delay(1000); seconds++ } }
    val selected = selectedCategory ?: categories.firstOrNull()
    val filtered = filterLogs(logs, range)
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("勉強タイマー", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { Range.entries.forEach { item -> FilterChip(range == item, { range = item }, label = { Text(item.label) }) } }
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
            Spacer(Modifier.height(8.dp)); Text(formatSeconds(seconds), style = MaterialTheme.typography.displaySmall, modifier = Modifier.align(Alignment.CenterHorizontally)); Spacer(Modifier.height(8.dp))
            OutlinedTextField(newCategory, { newCategory = it }, label = { Text("科目を追加") }, modifier = Modifier.fillMaxWidth(), singleLine = true); Spacer(Modifier.height(6.dp)); Button({ vm.addCategory(newCategory); newCategory = "" }, enabled = newCategory.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("科目を追加") }
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { categories.forEach { item -> FilterChip(selected?.id == item.id, { selectedCategory = item }, label = { Text(item.name) }) } }
            Spacer(Modifier.height(8.dp)); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button({ running = true }, enabled = selected != null && !running, modifier = Modifier.weight(1f)) { Text("開始") }; Button({ if (selected != null) vm.stopAndSave(selected, seconds); running = false; seconds = 0 }, enabled = running && selected != null, modifier = Modifier.weight(1f)) { Text("停止して保存") } }
            Spacer(Modifier.height(12.dp)); Text("科目別合計", style = MaterialTheme.typography.titleMedium); CategoryChart(filtered)
            Spacer(Modifier.height(8.dp)); Text("記録", style = MaterialTheme.typography.titleMedium); LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) { items(filtered, key = { it.id }) { log -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(log.categoryName, style = MaterialTheme.typography.titleSmall); Text("${formatSeconds(log.durationSeconds)}・${formatDate(log.startedAt)}") }; IconButton({ editing = log }) { Icon(Icons.Filled.EditOutlined, "編集") }; IconButton({ vm.deleteLog(log) }) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) } } } } }
        }
    }
    editing?.let { log -> EditLogDialog(log, onDismiss = { editing = null }, onSave = { value -> vm.updateLog(log.copy(durationSeconds = value)); editing = null }) }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun CategoryChart(logs: List<StudyLog>) {
    val totals = logs.groupBy { it.categoryName }.mapValues { entry -> entry.value.sumOf { it.durationSeconds } }.toList().sortedByDescending { it.second }
    if (totals.isEmpty()) { Text("記録はありません") ; return }
    val max = totals.maxOf { it.second }.coerceAtLeast(1)
    Column(Modifier.fillMaxWidth().height(150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { totals.take(5).forEach { (name, total) -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(name, modifier = Modifier.width(70.dp)); Canvas(Modifier.weight(1f).height(18.dp)) { val fraction = total.toFloat() / max; drawRoundRect(color = Color(0xFFEF6C00), topLeft = Offset.Zero, size = Size(size.width * fraction, size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())) }; Text(" ${formatSeconds(total)}", modifier = Modifier.width(64.dp)) } } }
        // ブロック詳細: Columnは子要素を縦方向に配置します。
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun EditLogDialog(log: StudyLog, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var minutes by remember(log.id) { mutableStateOf((log.durationSeconds / 60).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("記録を編集") }, text = { OutlinedTextField(minutes, { minutes = it.filter { char -> char.isDigit() } }, label = { Text("分") }, singleLine = true) }, confirmButton = { TextButton({ val value = minutes.toIntOrNull() ?: 0; if (value > 0) onSave(value * 60) }, enabled = (minutes.toIntOrNull() ?: 0) > 0) { Text("保存") } }, dismissButton = { TextButton(onDismiss) { Text("キャンセル") } })
}

private fun filterLogs(logs: List<StudyLog>, range: Range): List<StudyLog> {
    if (range == Range.ALL) return logs
    val cal = Calendar.getInstance(); cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val from = if (range == Range.TODAY) cal.timeInMillis else { cal.add(Calendar.DAY_OF_YEAR, -(cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY)); cal.timeInMillis }
    return logs.filter { it.startedAt >= from }
}

private fun formatSeconds(seconds: Int): String { val h = seconds / 3600; val m = (seconds % 3600) / 60; val s = seconds % 60; return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s) }
private fun formatDate(time: Long): String = SimpleDateFormat("MM/dd HH:mm", Locale.JAPAN).format(time)
