/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.formulareference

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.formulareference.data.Formula

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FormulaReferenceTheme { FormulaReferenceApp() } }
    }
}

@Composable
fun FormulaReferenceTheme(content: @Composable () -> Unit) {
    val scheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF3949AB),
        secondary = androidx.compose.ui.graphics.Color(0xFF5C6BC0),
        tertiary = androidx.compose.ui.graphics.Color(0xFF00838F),
        background = androidx.compose.ui.graphics.Color(0xFFF7F8FF),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaReferenceApp(viewModel: FormulaViewModel = viewModel()) {
    val formulas by viewModel.formulas.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val selected by viewModel.selectedCategory.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var dialogFormula by remember { mutableStateOf<Formula?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("公式リファレンス", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) },
        floatingActionButton = { FloatingActionButton(onClick = { dialogFormula = null; showDialog = true }) { Icon(Icons.Filled.Add, contentDescription = "追加") } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(query, { query = it; viewModel.setQuery(it) }, Modifier.fillMaxWidth(), label = { Text("タイトル・式・説明を検索") }, shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(selected = selected == category, onClick = { viewModel.setCategory(category) }, label = { Text(category) })
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(formulas, key = { it.id }) { formula ->
                    FormulaCard(formula,
                        onFavorite = { viewModel.toggleFavorite(formula) },
                        onEdit = { dialogFormula = formula; showDialog = true },
                        onDelete = { viewModel.delete(formula) })
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
    if (showDialog) FormulaDialog(dialogFormula, onDismiss = { showDialog = false }, onConfirm = { category, title, expression, description ->
        if (dialogFormula == null) viewModel.add(category, title, expression, description) else viewModel.update(dialogFormula!!, category, title, expression, description)
        showDialog = false
    })
}

@Composable
private fun FormulaCard(formula: Formula, onFavorite: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(formula.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(formula.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onFavorite) { Icon(if (formula.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "お気に入り") }
            }
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(Modifier.padding(12.dp)) {
                    Text(formula.expression, Modifier.weight(1f), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = {
                        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        manager.setPrimaryClip(ClipData.newPlainText("公式", formula.expression))
                    }) { Icon(Icons.Filled.ContentCopy, contentDescription = "コピー") }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(formula.description)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "編集") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "削除") }
            }
        }
    }
}

@Composable
private fun FormulaDialog(formula: Formula?, onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    var category by remember(formula) { mutableStateOf(formula?.category ?: "") }
    var title by remember(formula) { mutableStateOf(formula?.title ?: "") }
    var expression by remember(formula) { mutableStateOf(formula?.expression ?: "") }
    var description by remember(formula) { mutableStateOf(formula?.description ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (formula == null) "公式を追加" else "公式を編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(category, { category = it }, label = { Text("カテゴリ") })
                OutlinedTextField(title, { title = it }, label = { Text("タイトル") })
                OutlinedTextField(expression, { expression = it }, label = { Text("式（プレーンテキスト）") })
                OutlinedTextField(description, { description = it }, label = { Text("説明") }, maxLines = 4)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(category, title, expression, description) }, enabled = category.isNotBlank() && title.isNotBlank() && expression.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("キャンセル") } }
    )
}
