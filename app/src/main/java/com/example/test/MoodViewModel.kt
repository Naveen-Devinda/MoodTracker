package com.example.test

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MoodViewModel(private val repository: MoodRepository) : ViewModel() {

    val availableMoods = listOf("Happy", "Sad", "Angry", "Calm", "Excited")

    val moodEntries: StateFlow<List<MoodEntry>> = repository.allMoods.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // NEW: StateFlow to hold the currently selected mood entry for the detail screen (Tier 3)
    private val _selectedMoodEntry = MutableStateFlow<MoodEntry?>(null)
    val selectedMoodEntry: StateFlow<MoodEntry?> = _selectedMoodEntry.asStateFlow()

    // NEW: Process the last 7 days of data into a map of mood counts for the chart (Tier 4)
    val weeklyMoodCount: StateFlow<Map<String, Int>> = repository.getEntriesForLast7Days()
        .map { entries ->
            entries.groupingBy { it.mood }.eachCount()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    // NEW: Fetch a single entry and update the _selectedMoodEntry StateFlow (Tier 3)
    fun getEntryById(id: Int) {
        viewModelScope.launch {
            _selectedMoodEntry.value = repository.getEntryById(id).first()
        }
    }

    fun addMoodEntry(mood: String) {
        viewModelScope.launch {
            repository.insert(MoodEntry(mood = mood))
        }
    }

    // NEW: Update an existing entry with a new mood and note (Tier 3)
    fun updateMoodEntry(moodEntry: MoodEntry, newMood: String, newNote: String) {
        viewModelScope.launch {
            val updatedEntry = moodEntry.copy(mood = newMood, note = newNote)
            repository.update(updatedEntry)
        }
    }

    fun deleteMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            repository.delete(moodEntry)
        }
    }
}

class MoodViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            val database = MoodDatabase.getDatabase(application)
            val repository = MoodRepository(database.moodDao())
            return MoodViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
