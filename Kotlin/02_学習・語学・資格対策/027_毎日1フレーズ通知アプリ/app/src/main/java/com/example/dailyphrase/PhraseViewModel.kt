package com.example.dailyphrase

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyphrase.data.Phrase
import com.example.dailyphrase.data.PhraseDatabase
import com.example.dailyphrase.data.PhraseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PhraseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhraseRepository(PhraseDatabase.getInstance(application).phraseDao())
    val phrases: StateFlow<List<Phrase>> = repository.phrases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfNeeded() } }
    fun toggleFavorite(phrase: Phrase) { viewModelScope.launch { repository.toggleFavorite(phrase) } }
}
