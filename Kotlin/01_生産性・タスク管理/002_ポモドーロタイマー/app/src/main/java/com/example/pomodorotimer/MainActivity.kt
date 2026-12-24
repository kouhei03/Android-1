/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pomodorotimer

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pomodorotimer.data.PomodoroSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PomodoroTimerTheme {
                PomodoroApp()
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PomodoroTimerTheme(content: @Composable () -> Unit) {
    val colorScheme = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFFD32F2F),
        secondary = Color(0xFF8E5A5A),
        tertiary = Color(0xFF3E7D6B),
        background = Color(0xFFFBF6F5),
        surface = Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PomodoroApp(viewModel: PomodoroViewModel = viewModel()) {
    val remainingSeconds by viewModel.remainingSeconds.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val currentPhase by viewModel.currentPhase.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val taskName by viewModel.taskName.collectAsStateWithLifecycle()
    val todaySessions by viewModel.todaySessions.collectAsStateWithLifecycle()
    val completedPomodoros by viewModel.completedPomodoros.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }

    val totalSeconds = settings.minutesFor(currentPhase) * 60

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "ポモドーロタイマー",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "設定"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PhaseChip(phase = currentPhase)
                    Spacer(modifier = Modifier.height(16.dp))
                    TimerCircle(
                        remainingSeconds = remainingSeconds,
                        totalSeconds = totalSeconds,
                        phase = currentPhase
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                        value = taskName,
                        onValueChange = viewModel::setTaskName,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("取り組むタスク") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = viewModel::reset,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("リセット")
                        }
                        Button(
                            // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                            onClick = { if (isRunning) viewModel.pause() else viewModel.start() },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isRunning) "一時停止" else "開始")
                        }
                        OutlinedButton(
                            onClick = viewModel::skip,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("スキップ")
                        }
                    }
                }
            }

            item {
                Card(
                    // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            // ブロック詳細: Columnは子要素を縦方向に配置します。
                            Text(
                                text = "本日の完了ポモドーロ数",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "$completedPomodoros 回",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "本日の履歴",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (todaySessions.isEmpty()) {
                item {
                    Text(
                        text = "まだ記録がありません",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(todaySessions, key = { it.id }) { session ->
                    // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                    SessionRow(
                        session = session,
                        onDelete = { viewModel.deleteSession(session) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onDismiss = { showSettings = false },
            onConfirm = { newSettings ->
                viewModel.updateSettings(newSettings)
                showSettings = false
            }
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun PhaseChip(phase: PomodoroPhase) {
    val color = when (phase) {
        PomodoroPhase.WORK -> MaterialTheme.colorScheme.primary
        PomodoroPhase.SHORT_BREAK -> MaterialTheme.colorScheme.tertiary
        PomodoroPhase.LONG_BREAK -> MaterialTheme.colorScheme.secondary
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = color
    ) {
        Text(
            text = phase.label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun TimerCircle(
    remainingSeconds: Int,
    totalSeconds: Int,
    phase: PomodoroPhase
) {
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val arcColor = when (phase) {
        PomodoroPhase.WORK -> MaterialTheme.colorScheme.primary
        PomodoroPhase.SHORT_BREAK -> MaterialTheme.colorScheme.tertiary
        PomodoroPhase.LONG_BREAK -> MaterialTheme.colorScheme.secondary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val inset = strokeWidth / 2
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Text(
                text = formatTime(remainingSeconds),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "残り時間",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun SessionRow(
    session: PomodoroSession,
    onDelete: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.JAPAN) }
    val phase = PomodoroPhase.fromKey(session.phase)

    Card(
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeFormat.format(Date(session.completedAt)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                Text(
                    text = session.taskName.ifBlank { "（タスク名なし）" },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${phase.label}・${session.durationMinutes}分",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "削除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun SettingsDialog(
    settings: PomodoroSettings,
    onDismiss: () -> Unit,
    onConfirm: (PomodoroSettings) -> Unit
) {
    var work by remember { mutableStateOf(settings.workMinutes.toString()) }
    var shortBreak by remember { mutableStateOf(settings.shortBreakMinutes.toString()) }
    var longBreak by remember { mutableStateOf(settings.longBreakMinutes.toString()) }
    var interval by remember { mutableStateOf(settings.pomodorosUntilLongBreak.toString()) }

    val workValue = work.toIntOrNull()
    val shortValue = shortBreak.toIntOrNull()
    val longValue = longBreak.toIntOrNull()
    val intervalValue = interval.toIntOrNull()
    val isValid = workValue != null && workValue > 0 &&
        shortValue != null && shortValue > 0 &&
        longValue != null && longValue > 0 &&
        intervalValue != null && intervalValue > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("タイマー設定") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                NumberField(label = "作業（分）", value = work, onValueChange = { work = it })
                NumberField(label = "短い休憩（分）", value = shortBreak, onValueChange = { shortBreak = it })
                NumberField(label = "長い休憩（分）", value = longBreak, onValueChange = { longBreak = it })
                NumberField(label = "長休憩までの回数", value = interval, onValueChange = { interval = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        PomodoroSettings(
                            workMinutes = workValue ?: settings.workMinutes,
                            shortBreakMinutes = shortValue ?: settings.shortBreakMinutes,
                            longBreakMinutes = longValue ?: settings.longBreakMinutes,
                            pomodorosUntilLongBreak = intervalValue ?: settings.pomodorosUntilLongBreak
                        )
                    )
                },
                enabled = isValid
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        value = value,
        onValueChange = { text -> onValueChange(text.filter(Char::isDigit)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.JAPAN, "%02d:%02d", minutes, seconds)
}
