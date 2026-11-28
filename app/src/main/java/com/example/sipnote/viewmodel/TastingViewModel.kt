package com.example.sipnote.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sipnote.data.local.TastingEntity
import com.example.sipnote.data.repository.TastingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TastingViewModel(private val repository: TastingRepository) : ViewModel() {

    // This observes the database. Any changes will automatically update the UI
    val allEntries: StateFlow<List<TastingEntity>> = repository.allEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertEntry(entry: TastingEntity) {
        viewModelScope.launch {
            repository.insert(entry)
        }
    }

    fun updateEntry(entry: TastingEntity) {
        viewModelScope.launch {
            repository.update(entry)
        }
    }

    fun deleteEntry(entry: TastingEntity) {
        viewModelScope.launch {
            repository.delete(entry)
        }
    }

    // Factory to create the ViewModel with the Repository
    class TastingViewModelFactory(private val repository: TastingRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TastingViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return TastingViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}