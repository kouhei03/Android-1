/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.learningroadmap

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.learningroadmap.data.Roadmap
import com.example.learningroadmap.data.RoadmapStep

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RoadmapTheme { RoadmapApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun RoadmapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF6D4C41),
            background = androidx.compose.ui.graphics.Color(0xFFFBF8F6),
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
fun RoadmapApp(viewModel: RoadmapViewModel = viewModel()) {
    val roadmaps by viewModel.roadmaps.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedRoadmapId.collectAsStateWithLifecycle()
    val steps by viewModel.steps.collectAsStateWithLifecycle()
    var addRoadmap by remember { mutableStateOf(false) }
    var addStep by remember { mutableStateOf(false) }
    val selected = roadmaps.find { it.id == selectedId }
    BackHandler(enabled = selected != null) { viewModel.selectRoadmap(null) }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = { Text(if (selected != null) "ロードマップ詳細" else "学習ロードマップ", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (selected != null) {
            DetailScreen(
                roadmap = selected,
                steps = steps,
                onBack = { viewModel.selectRoadmap(null) },
                onAddStep = { addStep = true },
                onProgress = viewModel::updateStep,
                onDeleteStep = viewModel::deleteStep
            )
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                Button(onClick = { addRoadmap = true }, modifier = Modifier.fillMaxWidth()) {
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                    Icon(Icons.Filled.Add, null); Text("ロードマップを追加")
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    items(roadmaps, key = { it.id }) { roadmap ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        Card(
                            // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectRoadmap(roadmap.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                                Column(modifier = Modifier.weight(1f)) {
                                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                                    Text(roadmap.title, style = MaterialTheme.typography.titleMedium)
                                    Text("期間：${roadmap.period}", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { viewModel.deleteRoadmap(roadmap) }) {
                                    Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (addRoadmap) {
        RoadmapDialog({ addRoadmap = false }) { title, period ->
            viewModel.addRoadmap(title, period); addRoadmap = false
        }
    }
    selected?.let { roadmap ->
        if (addStep) {
            StepDialog({ addStep = false }) { title, description ->
                viewModel.addStep(roadmap.id, title, description, steps.size + 1); addStep = false
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun DetailScreen(
    roadmap: Roadmap,
    steps: List<RoadmapStep>,
    onBack: () -> Unit,
    onAddStep: () -> Unit,
    onProgress: (RoadmapStep, Int, Boolean) -> Unit,
    onDeleteStep: (RoadmapStep) -> Unit
) {
    val average = if (steps.isEmpty()) 0 else steps.sumOf { it.progress } / steps.size
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        Spacer(Modifier.height(8.dp))
        Text(roadmap.title, style = MaterialTheme.typography.titleLarge)
        Text("期間：${roadmap.period}　全体進捗：$average%", style = MaterialTheme.typography.labelLarge)
        LinearProgressIndicator(progress = { average / 100f }, modifier = Modifier.fillMaxWidth().height(10.dp))
        Spacer(Modifier.height(8.dp))
        Button(onClick = onAddStep, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text("ステップを追加") }
            // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
            items(steps, key = { it.id }) { step ->
                // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                Card(modifier = Modifier.fillMaxWidth()) {
                    // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        // ブロック詳細: Columnは子要素を縦方向に配置します。
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                            Checkbox(checked = step.isDone, onCheckedChange = { checked -> onProgress(step, if (checked) 100 else step.progress, checked) })
                            Column(modifier = Modifier.weight(1f)) {
                                // ブロック詳細: Columnは子要素を縦方向に配置します。
                                Text(step.title, style = MaterialTheme.typography.titleMedium)
                                if (step.description.isNotBlank()) Text(step.description)
                            }
                            IconButton(onClick = { onDeleteStep(step) }) { Icon(Icons.Filled.DeleteOutline, "削除", tint = MaterialTheme.colorScheme.error) }
                        }
                        Text("進捗 ${step.progress}%")
                        Slider(
                            value = step.progress.toFloat(),
                            onValueChange = { onProgress(step, it.toInt(), it >= 100f) },
                            valueRange = 0f..100f,
                            steps = 9
                        )
                        LinearProgressIndicator(progress = { step.progress / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        TextButton(onClick = onBack) { Text("一覧へ戻る") }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun RoadmapDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ロードマップを追加") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(period, { period = it }, label = { Text("期間（例：3か月）") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, period) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun StepDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ステップを追加") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("ステップ名") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(description, { description = it }, label = { Text("説明") }, modifier = Modifier.fillMaxWidth())
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, description) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
