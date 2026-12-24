/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.clipboardhistory

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clipboardhistory.data.Account
import com.example.clipboardhistory.data.ClipEntry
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
            ClipboardHistoryTheme {
                ClipboardHistoryApp()
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun ClipboardHistoryTheme(content: @Composable () -> Unit) {
    val colorScheme = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF1F6FB2),
        secondary = Color(0xFF52606F),
        tertiary = Color(0xFF68587A),
        background = Color(0xFFF6F9FC),
        surface = Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

val accountColors = listOf(
    Color(0xFF1F6FB2),
    Color(0xFFE07A2F),
    Color(0xFF2E9E6B),
    Color(0xFFC94C6B),
    Color(0xFF7A5AC9),
    Color(0xFF3FA7B8)
)

// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun accountColor(index: Int): Color = accountColors[index.mod(accountColors.size)]

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun ClipboardHistoryApp(viewModel: ClipboardHistoryViewModel = viewModel()) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val selectedAccount by viewModel.selectedAccount.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    var showAddAccountDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<Account?>(null) }
    var showAddEntryDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.captureClipboard(silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "クリップボード履歴",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddEntryDialog = true }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "手動で追加"
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                accounts.forEach { account ->
                    val selected = selectedAccount?.id == account.id
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectAccount(account) },
                        label = { Text(account.name) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(accountColor(account.colorIndex))
                            )
                        }
                    )
                    if (selected) {
                        IconButton(
                            onClick = { editingAccount = account },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditOutlined,
                                contentDescription = "アカウントを編集",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                AssistChip(
                    onClick = { showAddAccountDialog = true },
                    label = { Text("追加") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                onClick = { viewModel.captureClipboard() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentPaste,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("クリップボードから保存")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                value = query,
                onValueChange = { viewModel.setQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("履歴を検索") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (entries.isEmpty()) {
                EmptyState(hasQuery = query.isNotBlank())
            } else {
                LazyColumn(
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        ClipEntryCard(
                            entry = entry,
                            onCopy = { viewModel.copyToClipboard(entry.text) },
                            onTogglePin = { viewModel.togglePin(entry) },
                            onDelete = { viewModel.deleteEntry(entry) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showAddAccountDialog) {
        AccountDialog(
            account = null,
            canDelete = false,
            onDismiss = { showAddAccountDialog = false },
            onConfirm = { name, colorIndex ->
                viewModel.addAccount(name, colorIndex)
                showAddAccountDialog = false
            },
            onDelete = {}
        )
    }

    editingAccount?.let { account ->
        AccountDialog(
            account = account,
            canDelete = accounts.size > 1,
            onDismiss = { editingAccount = null },
            onConfirm = { name, colorIndex ->
                viewModel.updateAccount(account, name, colorIndex)
                editingAccount = null
            },
            onDelete = {
                viewModel.deleteAccount(account)
                editingAccount = null
            }
        )
    }

    if (showAddEntryDialog) {
        AddEntryDialog(
            accountName = selectedAccount?.name ?: "",
            onDismiss = { showAddEntryDialog = false },
            onConfirm = { text ->
                viewModel.addEntry(text)
                showAddEntryDialog = false
            }
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun ClipEntryCard(
    entry: ClipEntry,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onCopy),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isPinned) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                Text(
                    text = entry.text,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatDateTime(entry.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column {
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (entry.isPinned) {
                            Icons.Filled.PushPin
                        } else {
                            Icons.Outlined.PushPin
                        },
                        contentDescription = if (entry.isPinned) "ピンを外す" else "ピン留め",
                        tint = if (entry.isPinned) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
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
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun EmptyState(hasQuery: Boolean) {
    Column(
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.ContentPaste,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (hasQuery) "一致する履歴はありません" else "まだ履歴がありません。コピーしたテキストを保存しましょう",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun AccountDialog(
    account: Account?,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit,
    onDelete: () -> Unit
) {
    val key = account?.id ?: 0L
    var name by remember(key) { mutableStateOf(account?.name ?: "") }
    var colorIndex by remember(key) { mutableStateOf(account?.colorIndex ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (account == null) "アカウントを追加" else "アカウントを編集") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("アカウント名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "色",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    accountColors.forEachIndexed { index, color ->
                        val selected = index == colorIndex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { colorIndex = index }
                        )
                    }
                }
                if (account != null) {
                    TextButton(
                        onClick = onDelete,
                        enabled = canDelete
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            tint = if (canDelete) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (canDelete) "このアカウントを削除" else "最後のアカウントは削除できません",
                            color = if (canDelete) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, colorIndex) },
                enabled = name.trim().isNotEmpty()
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
private fun AddEntryDialog(
    accountName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("テキストを追加") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                if (accountName.isNotEmpty()) {
                    Text(
                        text = "保存先: $accountName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("テキスト") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) },
                enabled = text.trim().isNotEmpty()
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

private fun formatDateTime(millis: Long): String =
    SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN).format(Date(millis))
