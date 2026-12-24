/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.learningroadmap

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RoadmapTheme { RoadmapApp() } }
    }
}

@Composable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapApp(viewModel: RoadmapViewModel = viewModel()) {
    val roadmaps by viewModel.roadmaps.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedRoadmapId.collectAsStateWithLifecycle()
    val steps by viewModel.steps.collectAsStateWithLifecycle()
    var addRoadmap by remember { mutableStateOf(false) }
    var addStep by remember { mutableStateOf(false) }
    val selected = roadmaps.find { it.id == selectedId }
    BackHandler(enabled = selected != null) { viewModel.selectRoadmap(null) }

    Scaffold(
        topBar = {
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
                Button(onClick = { addRoadmap = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, null); Text("ロードマップを追加")
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                    items(roadmaps, key = { it.id }) { roadmap ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectRoadmap(roadmap.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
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
        Spacer(Modifier.height(8.dp))
        Text(roadmap.title, style = MaterialTheme.typography.titleLarge)
        Text("期間：${roadmap.period}　全体進捗：$average%", style = MaterialTheme.typography.labelLarge)
        LinearProgressIndicator(progress = { average / 100f }, modifier = Modifier.fillMaxWidth().height(10.dp))
        Spacer(Modifier.height(8.dp))
        Button(onClick = onAddStep, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Add, null); Text("ステップを追加") }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(steps, key = { it.id }) { step ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = step.isDone, onCheckedChange = { checked -> onProgress(step, if (checked) 100 else step.progress, checked) })
                            Column(modifier = Modifier.weight(1f)) {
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
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(period, { period = it }, label = { Text("期間（例：3か月）") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, period) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}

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
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(description, { description = it }, label = { Text("説明") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, description) }, enabled = title.trim().isNotEmpty()) { Text("追加") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
