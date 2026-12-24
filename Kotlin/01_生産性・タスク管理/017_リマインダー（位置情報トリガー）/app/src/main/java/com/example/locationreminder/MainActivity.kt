/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.locationreminder

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditOutlined
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locationreminder.data.LocationReminder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocationReminderTheme {
                LocationReminderApp()
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun LocationReminderTheme(content: @Composable () -> Unit) {
    val colorScheme = androidx.compose.material3.lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF00696E),
        secondary = androidx.compose.ui.graphics.Color(0xFF4A6364),
        tertiary = androidx.compose.ui.graphics.Color(0xFF4D5F7C),
        background = androidx.compose.ui.graphics.Color(0xFFF4FAFA),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private val radiusOptions = listOf(100, 300, 500, 1000)

private val locationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun LocationReminderApp(viewModel: LocationReminderViewModel = viewModel()) {
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val locatedAt by viewModel.locatedAt.collectAsStateWithLifecycle()
    val isLocating by viewModel.isLocating.collectAsStateWithLifecycle()
    val locationError by viewModel.locationError.collectAsStateWithLifecycle()

    var hasPermission by remember { mutableStateOf(viewModel.hasLocationPermission()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<LocationReminder?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result.values.any { it }
        if (hasPermission) {
            viewModel.clearLocationError()
            viewModel.refreshLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (hasPermission && currentLocation == null) {
            viewModel.refreshLocation()
        }
    }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "位置リマインダー",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "リマインダーを追加"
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
            CurrentLocationCard(
                location = currentLocation,
                locatedAt = locatedAt,
                isLocating = isLocating,
                error = locationError,
                hasPermission = hasPermission,
                onRefresh = { viewModel.refreshLocation() },
                onRequestPermission = { permissionLauncher.launch(locationPermissions) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "※ バックグラウンドのジオフェンス通知は未実装。アプリを開いた時に現在地と照合します",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (reminders.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reminders, key = { it.reminder.id }) { model ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        ReminderCard(
                            model = model,
                            onToggle = { viewModel.toggleActive(model.reminder) },
                            onEdit = { editingReminder = model.reminder },
                            onDelete = { viewModel.deleteReminder(model.reminder) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        ReminderDialog(
            reminder = null,
            currentLocation = currentLocation,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, memo, lat, lng, radius ->
                viewModel.addReminder(title, memo, lat, lng, radius)
                showAddDialog = false
            }
        )
    }

    editingReminder?.let { reminder ->
        ReminderDialog(
            reminder = reminder,
            currentLocation = currentLocation,
            onDismiss = { editingReminder = null },
            onConfirm = { title, memo, lat, lng, radius ->
                viewModel.updateReminder(reminder, title, memo, lat, lng, radius)
                editingReminder = null
            }
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun CurrentLocationCard(
    location: Pair<Double, Double>?,
    locatedAt: Long?,
    isLocating: Boolean,
    error: String?,
    hasPermission: Boolean,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit
) {
    Card(
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(verticalAlignment = Alignment.CenterVertically) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
                    Text(
                        text = "現在地",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = location?.let { (lat, lng) -> formatCoordinate(lat, lng) }
                            ?: "未取得",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = locatedAt?.let { "取得時刻: ${formatTime(it)}" } ?: "取得時刻: --:--:--",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isLocating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                if (hasPermission) {
                    Button(
                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                        onClick = onRefresh,
                        enabled = !isLocating,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("現在地を更新")
                    }
                } else {
                    Button(
                        // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("位置情報を許可")
                    }
                }
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun ReminderCard(
    model: ReminderUiModel,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val reminder = model.reminder
    Card(
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (reminder.isActive) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 4.dp)) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            Row(verticalAlignment = Alignment.CenterVertically) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    color = if (reminder.isActive) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                if (model.isInRange) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "📍 到着",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = reminder.isActive,
                    onCheckedChange = { onToggle() }
                )
            }
            if (reminder.memo.isNotEmpty()) {
                Text(
                    text = reminder.memo,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${formatCoordinate(reminder.latitude, reminder.longitude)}  半径 ${reminder.radiusMeters} m",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Text(
                    text = model.distanceMeters?.let { "現在地から ${formatDistance(it)}" } ?: "距離: 現在地未取得",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (model.isInRange) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.EditOutlined,
                        contentDescription = "編集"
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
private fun EmptyState() {
    Column(
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "場所を登録してリマインダーを作りましょう",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun ReminderDialog(
    reminder: LocationReminder?,
    currentLocation: Pair<Double, Double>?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, Double, Int) -> Unit
) {
    val key = reminder?.id ?: 0L
    var title by remember(key) { mutableStateOf(reminder?.title ?: "") }
    var memo by remember(key) { mutableStateOf(reminder?.memo ?: "") }
    var latitudeText by remember(key) {
        mutableStateOf(reminder?.latitude?.toString() ?: "")
    }
    var longitudeText by remember(key) {
        mutableStateOf(reminder?.longitude?.toString() ?: "")
    }
    var radius by remember(key) { mutableStateOf(reminder?.radiusMeters ?: 300) }

    val latitude = latitudeText.trim().toDoubleOrNull()
    val longitude = longitudeText.trim().toDoubleOrNull()
    val latitudeValid = latitude != null && latitude >= -90.0 && latitude <= 90.0
    val longitudeValid = longitude != null && longitude >= -180.0 && longitude <= 180.0
    val canSave = title.trim().isNotEmpty() && latitudeValid && longitudeValid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (reminder == null) "リマインダーを追加" else "リマインダーを編集") },
        text = {
            Column(
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("タイトル") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = memo,
                    onValueChange = { memo = it },
                    label = { Text("メモ") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = latitudeText,
                    onValueChange = { latitudeText = it },
                    label = { Text("緯度 (-90〜90)") },
                    singleLine = true,
                    isError = latitudeText.isNotEmpty() && !latitudeValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = longitudeText,
                    onValueChange = { longitudeText = it },
                    label = { Text("経度 (-180〜180)") },
                    singleLine = true,
                    isError = longitudeText.isNotEmpty() && !longitudeValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        currentLocation?.let { (lat, lng) ->
                            latitudeText = lat.toString()
                            longitudeText = lng.toString()
                        }
                    },
                    enabled = currentLocation != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("現在地を使う")
                }
                Text(
                    text = "半径",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    radiusOptions.forEach { option ->
                        FilterChip(
                            selected = radius == option,
                            onClick = { radius = option },
                            label = { Text("$option m") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (latitude != null && longitude != null) {
                        onConfirm(title, memo, latitude, longitude, radius)
                    }
                },
                enabled = canSave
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

private fun formatCoordinate(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.4f, %.4f", latitude, longitude)

private fun formatDistance(meters: Float): String =
    if (meters < 1000f) {
        "${meters.roundToInt()} m"
    } else {
        String.format(Locale.US, "%.1f km", meters / 1000f)
    }

private fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.JAPAN).format(Date(millis))
