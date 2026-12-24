/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.programmingquiz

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.programmingquiz.data.CodingQuestion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ProgrammingQuizTheme { ProgrammingQuizApp() } }
    }
}

@Composable
fun ProgrammingQuizTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF00796B),
        secondary = androidx.compose.ui.graphics.Color(0xFF26A69A),
        tertiary = androidx.compose.ui.graphics.Color(0xFF5C6BC0),
        background = androidx.compose.ui.graphics.Color(0xFFF4FBF9),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgrammingQuizApp(viewModel: QuizViewModel = viewModel()) {
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val allQuestions by viewModel.questions.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    var quizIndex by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<CodingQuestion?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val languages = listOf("すべて", "Kotlin", "Java", "Python")

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("プログラミングクイズ", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
        floatingActionButton = androidx.compose.material3.FloatingActionButton(onClick = { dialog = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "問題追加") },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                languages.forEach { item ->
                    FilterChip(selected = language == item, onClick = { viewModel.setLanguage(item); quizIndex = 0; selected = null }, label = { Text(item) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("スコア $score　連続正解 $streak", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            if (questions.isEmpty()) {
                Text("この言語の問題はありません")
            } else {
                if (quizIndex >= questions.size) quizIndex = 0
                val item = questions[quizIndex]
                QuizCard(
                    item = item,
                    selected = selected,
                    onSelect = { answer ->
                        if (selected != null) return@QuizCard
                        selected = answer
                        if (answer == item.answerIndex) { score++; streak++ } else streak = 0
                    },
                    onNext = { quizIndex = (quizIndex + 1) % questions.size; selected = null },
                    onEdit = { dialog = item; showDialog = true },
                    onDelete = { viewModel.delete(item); quizIndex = 0; selected = null }
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { quizIndex = 0; selected = null; score = 0; streak = 0 }) { Text("リセット") }
        }
    }
    if (showDialog) QuestionDialog(dialog, onDismiss = { showDialog = false }, onConfirm = { lang, title, question, options, answer, explanation ->
        if (dialog == null) viewModel.add(lang, title, question, options, answer, explanation) else viewModel.update(dialog!!, lang, title, question, options, answer, explanation)
        showDialog = false
    })
}

@Composable
private fun QuizCard(item: CodingQuestion, selected: Int?, onSelect: (Int) -> Unit, onNext: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val options = item.optionsJson.split("|")
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text(item.title, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "編集") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "削除") }
            }
            Text("${item.language}　${item.question}")
            Spacer(Modifier.height(8.dp))
            options.forEachIndexed { index, option ->
                val color = when {
                    selected == null -> MaterialTheme.colorScheme.surface
                    index == item.answerIndex -> androidx.compose.ui.graphics.Color(0xFFC8E6C9)
                    selected == index -> androidx.compose.ui.graphics.Color(0xFFFFCDD2)
                    else -> MaterialTheme.colorScheme.surface
                }
                Card(Modifier.fillMaxWidth().padding(vertical = 3.dp), colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(10.dp)) {
                    TextButton(onClick = { onSelect(index) }, modifier = Modifier.fillMaxWidth()) { Text(option) }
                }
            }
            if (selected != null) {
                Spacer(Modifier.height(6.dp))
                Text(if (selected == item.answerIndex) "正解！" else "不正解", fontWeight = FontWeight.Bold)
                Text(item.explanation)
                Spacer(Modifier.height(6.dp))
                Button(onClick = onNext) { Text("次の問題") }
            }
        }
    }
}

@Composable
private fun QuestionDialog(question: CodingQuestion?, onDismiss: () -> Unit, onConfirm: (String, String, String, List<String>, Int, String) -> Unit) {
    var language by remember(question) { mutableStateOf(question?.language ?: "Kotlin") }
    var title by remember(question) { mutableStateOf(question?.title ?: "") }
    var text by remember(question) { mutableStateOf(question?.question ?: "") }
    var options by remember(question) { mutableStateOf(question?.optionsJson?.split("|")?.joinToString("\n") ?: "") }
    var answer by remember(question) { mutableStateOf(question?.answerIndex?.toString() ?: "0") }
    var explanation by remember(question) { mutableStateOf(question?.explanation ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (question == null) "問題を追加" else "問題を編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(language, { language = it }, label = { Text("言語") })
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") })
                OutlinedTextField(text, { text = it }, label = { Text("問題") })
                OutlinedTextField(options, { options = it }, label = { Text("選択肢（改行区切り）") }, maxLines = 4)
                OutlinedTextField(answer, { answer = it }, label = { Text("正解番号（0から）") })
                OutlinedTextField(explanation, { explanation = it }, label = { Text("解説") })
            }
        },
        confirmButton = { TextButton(onClick = {
            val list = options.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val index = answer.toIntOrNull() ?: 0
            if (title.isNotBlank() && text.isNotBlank() && list.size >= 2 && index in list.indices) onConfirm(language, title, text, list, index, explanation)
        }) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
