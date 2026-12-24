/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.dailyphrase

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyphrase.data.Phrase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DailyPhraseTheme { DailyPhraseApp { hour -> schedulePhrase(this, hour) } } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun DailyPhraseTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF6D4C41),
        secondary = androidx.compose.ui.graphics.Color(0xFFBCAAA4),
        tertiary = androidx.compose.ui.graphics.Color(0xFF00897B),
        background = androidx.compose.ui.graphics.Color(0xFFFFFBF7),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

private enum class PhraseTab(val label: String) { TODAY("今日"), FAVORITES("お気に入り"), HISTORY("履歴") }

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun DailyPhraseApp(viewModel: PhraseViewModel = viewModel(), onSchedule: (Int) -> Unit) {
    val phrases by viewModel.phrases.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(PhraseTab.TODAY) }
    var hour by remember { mutableStateOf(8f) }
    var historyDate by remember { mutableStateOf("") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.JAPAN).format(System.currentTimeMillis()) }
    val historyDates = remember {
        (0 until 7).map { offset ->
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -offset)
            SimpleDateFormat("yyyy-MM-dd", Locale.JAPAN).format(calendar.time)
        }
    }
    if (historyDate.isEmpty()) historyDate = today
    val shown = when (tab) {
        PhraseTab.TODAY -> phrases.filter { it.shownDate == today }.ifEmpty { phrases.take(1) }
        PhraseTab.FAVORITES -> phrases.filter { it.isFavorite }
        PhraseTab.HISTORY -> phrases.filter { it.shownDate == historyDate }.ifEmpty { phrases.take(1) }
    }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = { CenterAlignedTopAppBar(title = { Text("毎日1フレーズ", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                Column(Modifier.padding(14.dp)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    Text("通知時刻", style = MaterialTheme.typography.labelLarge)
                    Slider(value = hour, onValueChange = { hour = it }, valueRange = 0f..23f, steps = 22)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                        Text("${hour.toInt()}:00")
                        FilterChip(selected = true, onClick = { onSchedule(hour.toInt()) }, label = { Text("スケジュール") })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                PhraseTab.entries.forEach { item ->
                    FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item.label) })
                }
            }
            if (tab == PhraseTab.HISTORY) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    historyDates.take(4).forEach { date ->
                        FilterChip(
                            selected = historyDate == date,
                            onClick = { historyDate = date },
                            label = { Text(date.substring(5)) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                items(shown, key = { it.id }) { phrase ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                    PhraseCard(phrase, onFavorite = { viewModel.toggleFavorite(phrase) })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun PhraseCard(phrase: Phrase, onFavorite: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Column(Modifier.padding(16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Text(phrase.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(phrase.reading, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(6.dp))
            Text(phrase.translation)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                IconButton(onClick = onFavorite) { Icon(if (phrase.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "お気に入り") }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${phrase.text}\n${phrase.reading}\n${phrase.translation}")
                    }
                    val context = androidx.compose.ui.platform.LocalContext.current
                    context.startActivity(Intent.createChooser(intent, "フレーズを共有"))
                }) { Icon(Icons.Filled.Share, contentDescription = "共有") }
            }
        }
    }
}

private fun schedulePhrase(context: Context, hour: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmReceiver::class.java)
    val pending = PendingIntent.getBroadcast(context, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }
    alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, AlarmManager.INTERVAL_DAY, pending)
    Toast.makeText(context, "毎日${hour}時に通知を予約しました", Toast.LENGTH_SHORT).show()
}
