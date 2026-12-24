/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.locationreminder.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class LocationReminderRepository(private val dao: LocationReminderDao) {
    val reminders: Flow<List<LocationReminder>> = dao.getReminders()

    suspend fun add(
        title: String,
        memo: String,
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ) {
        dao.insert(
            LocationReminder(
                title = title.trim(),
                memo = memo.trim(),
                latitude = latitude,
                longitude = longitude,
                radiusMeters = radiusMeters
            )
        )
    }

    suspend fun update(reminder: LocationReminder) {
        dao.update(reminder)
    }

    suspend fun toggleActive(reminder: LocationReminder) {
        dao.update(reminder.copy(isActive = !reminder.isActive))
    }

    suspend fun delete(reminder: LocationReminder) {
        dao.delete(reminder)
    }
}
