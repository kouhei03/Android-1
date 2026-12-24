/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.locationreminder

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationreminder.data.LocationReminder
import com.example.locationreminder.data.LocationReminderDatabase
import com.example.locationreminder.data.LocationReminderRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReminderUiModel(
    val reminder: LocationReminder,
    val distanceMeters: Float?,
    val isInRange: Boolean
)

class LocationReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocationReminderRepository(
        LocationReminderDatabase.getInstance(application).locationReminderDao()
    )

    private val _currentLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val currentLocation: StateFlow<Pair<Double, Double>?> = _currentLocation.asStateFlow()

    private val _locatedAt = MutableStateFlow<Long?>(null)
    val locatedAt: StateFlow<Long?> = _locatedAt.asStateFlow()

    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()

    val reminders: StateFlow<List<ReminderUiModel>> = repository.reminders
        .combine(_currentLocation) { items, location ->
            val models = items.map { reminder ->
                val distance = location?.let { (lat, lng) ->
                    val results = FloatArray(1)
                    Location.distanceBetween(
                        lat,
                        lng,
                        reminder.latitude,
                        reminder.longitude,
                        results
                    )
                    results[0]
                }
                ReminderUiModel(
                    reminder = reminder,
                    distanceMeters = distance,
                    isInRange = reminder.isActive &&
                        distance != null &&
                        distance <= reminder.radiusMeters
                )
            }
            if (location == null) {
                models
            } else {
                models.sortedBy { it.distanceMeters ?: Float.MAX_VALUE }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun hasLocationPermission(): Boolean {
        val context = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun refreshLocation() {
        if (_isLocating.value) return
        if (!hasLocationPermission()) {
            _locationError.value = "位置情報の権限が許可されていません"
            return
        }
        _isLocating.value = true
        _locationError.value = null
        val client = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
        try {
            client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            )
                .addOnSuccessListener { location ->
                    if (location == null) {
                        _locationError.value = "現在地を取得できませんでした。位置情報をオンにしてください"
                    } else {
                        _currentLocation.value = location.latitude to location.longitude
                        _locatedAt.value = System.currentTimeMillis()
                    }
                    _isLocating.value = false
                }
                .addOnFailureListener { error ->
                    _locationError.value = "現在地の取得に失敗しました: ${error.localizedMessage ?: "不明なエラー"}"
                    _isLocating.value = false
                }
        } catch (e: SecurityException) {
            _locationError.value = "位置情報の権限が許可されていません"
            _isLocating.value = false
        }
    }

    fun clearLocationError() {
        _locationError.value = null
    }

    fun addReminder(
        title: String,
        memo: String,
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title, memo, latitude, longitude, radiusMeters)
        }
    }

    fun updateReminder(
        reminder: LocationReminder,
        title: String,
        memo: String,
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            repository.update(
                reminder.copy(
                    title = trimmedTitle,
                    memo = memo.trim(),
                    latitude = latitude,
                    longitude = longitude,
                    radiusMeters = radiusMeters
                )
            )
        }
    }

    fun toggleActive(reminder: LocationReminder) {
        viewModelScope.launch {
            repository.toggleActive(reminder)
        }
    }

    fun deleteReminder(reminder: LocationReminder) {
        viewModelScope.launch {
            repository.delete(reminder)
        }
    }
}
