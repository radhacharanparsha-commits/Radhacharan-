package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DailyProgress
import com.example.data.DailyProgressRepository
import com.example.data.GitaQuote
import com.example.data.GitaQuotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyTrackerViewModel(private val repository: DailyProgressRepository) : ViewModel() {

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Tracks the currently selected calendar date
    private val _selectedDate = MutableStateFlow(getCurrentDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Holds raw progress list
    val allHistory: StateFlow<List<DailyProgress>> = repository.allProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Automatically loads data for the selected date
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentProgress: StateFlow<DailyProgress> = _selectedDate
        .flatMapLatest { date ->
            repository.getProgressByDate(date).map { progress ->
                progress ?: DailyProgress(date = date)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyProgress(date = getCurrentDateString())
        )

    // Current daily Quote based on selected date
    val currentQuote: StateFlow<GitaQuote> = _selectedDate
        .map { date ->
            GitaQuotesRepository.getQuoteForDate(date)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GitaQuotesRepository.getQuoteForDate(getCurrentDateString())
        )

    // Statistics / Streak calculation
    val streakCount: StateFlow<Int> = allHistory.map { history ->
        calculateStreak(history)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun saveProgress(progress: DailyProgress) {
        viewModelScope.launch {
            repository.insertProgress(progress)
        }
    }

    private fun getCurrentDateString(): String {
        return dateFormatter.format(Calendar.getInstance().time)
    }

    // Helper to calculate consecutive tracking days with any activity
    private fun calculateStreak(history: List<DailyProgress>): Int {
        if (history.isEmpty()) return 0
        // Simple streak builder
        val sortedDates = history
            .filter { it.gymCompleted || it.ytCompleted || it.mpcHoursStudied > 0 }
            .map { it.date }
            .distinct()
            .sortedDescending()

        if (sortedDates.isEmpty()) return 0

        val calendar = Calendar.getInstance()
        val today = dateFormatter.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = dateFormatter.format(calendar.time)

        // Starting from today or yesterday
        var currentStreak = 0
        var expectedDateStr = if (sortedDates.first() == today) today else if (sortedDates.first() == yesterday) yesterday else return 0

        val checkCalendar = Calendar.getInstance()
        for (dateStr in sortedDates) {
            if (dateStr == expectedDateStr) {
                currentStreak++
                // Set to previous expected day
                try {
                    val date = dateFormatter.parse(expectedDateStr)
                    if (date != null) {
                        checkCalendar.time = date
                        checkCalendar.add(Calendar.DAY_OF_YEAR, -1)
                        expectedDateStr = dateFormatter.format(checkCalendar.time)
                    }
                } catch (e: Exception) {
                    break
                }
            } else {
                break
            }
        }
        return currentStreak
    }

    class Factory(private val repository: DailyProgressRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DailyTrackerViewModel::class.java)) {
                return DailyTrackerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
