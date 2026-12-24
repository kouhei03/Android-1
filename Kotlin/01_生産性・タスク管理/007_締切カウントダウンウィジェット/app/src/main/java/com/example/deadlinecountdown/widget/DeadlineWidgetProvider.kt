/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.deadlinecountdown.widget

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.deadlinecountdown.MainActivity
import com.example.deadlinecountdown.R
import com.example.deadlinecountdown.data.Deadline
import com.example.deadlinecountdown.data.DeadlineDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DeadlineWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val next = DeadlineDatabase.getInstance(context)
                    .deadlineDao()
                    .getNextUpcoming(now)
                val views = buildViews(context, next, now)
                appWidgetIds.forEach { id ->
                    appWidgetManager.updateAppWidget(id, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildViews(context: Context, deadline: Deadline?, now: Long): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_deadline)
        if (deadline == null) {
            views.setTextViewText(R.id.widget_title, "締切はありません")
            views.setTextViewText(R.id.widget_remaining, "")
        } else {
            views.setTextViewText(R.id.widget_title, deadline.title)
            views.setTextViewText(R.id.widget_remaining, formatRemainingDays(deadline.dueAtMillis - now))
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        return views
    }

    private fun formatRemainingDays(diffMillis: Long): String {
        if (diffMillis <= 0) return "期限超過"
        val days = diffMillis / DAY_MILLIS
        val hours = (diffMillis % DAY_MILLIS) / HOUR_MILLIS
        return when {
            days > 0 -> "あと ${days}日"
            hours > 0 -> "あと ${hours}時間"
            else -> "あと 1時間未満"
        }
    }

    private companion object {
        const val HOUR_MILLIS = 60L * 60L * 1000L
        const val DAY_MILLIS = 24L * HOUR_MILLIS
    }
}
