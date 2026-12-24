package com.example.publicfacilitymap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.publicfacilitymap.data.TravelDatabase
import com.example.publicfacilitymap.data.TravelRecord
import com.example.publicfacilitymap.data.TravelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TravelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TravelRepository(TravelDatabase.getInstance(application).travelDao())
    val records: StateFlow<List<TravelRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, note: String) {
        viewModelScope.launch { repository.add(TravelRecord(title = title, note = note)) }
    }
    fun delete(record: TravelRecord) {
        viewModelScope.launch { repository.delete(record) }
    }
}
