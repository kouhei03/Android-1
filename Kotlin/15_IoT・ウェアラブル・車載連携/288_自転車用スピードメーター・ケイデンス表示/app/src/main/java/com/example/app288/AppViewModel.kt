package com.example.app288

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app288.data.AppDatabase
import com.example.app288.data.AppRecord
import com.example.app288.data.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(AppDatabase.getInstance(application).appDao())
    val records: StateFlow<List<AppRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, note: String) {
        viewModelScope.launch { repository.add(AppRecord(title = title, note = note)) }
    }
    fun delete(record: AppRecord) {
        viewModelScope.launch { repository.delete(record) }
    }
}
