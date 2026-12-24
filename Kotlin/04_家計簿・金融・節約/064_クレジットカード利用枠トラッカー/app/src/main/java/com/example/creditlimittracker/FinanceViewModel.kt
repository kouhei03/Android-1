package com.example.creditlimittracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.creditlimittracker.data.FinanceDatabase
import com.example.creditlimittracker.data.FinanceRecord
import com.example.creditlimittracker.data.FinanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(
        FinanceDatabase.getInstance(application).financeDao()
    )

    val records: StateFlow<List<FinanceRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, amount: Double) {
        viewModelScope.launch {
            repository.add(FinanceRecord(title = title, amount = amount))
        }
    }

    fun delete(record: FinanceRecord) {
        viewModelScope.launch {
            repository.delete(record)
        }
    }
}
