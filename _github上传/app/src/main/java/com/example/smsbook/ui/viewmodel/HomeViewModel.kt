package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.stats.DateRange
import com.example.smsbook.stats.StatsCalculator
import com.example.smsbook.stats.Summary
import com.example.smsbook.sync.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SmsBookApp

    val running: StateFlow<Boolean> = app.syncManager.running

    val totalCount: StateFlow<Int> = app.transactionRepository.observeCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingCount: StateFlow<Int> = app.database.unparsedSmsDao().observeCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val modifiedCount: StateFlow<Int> = app.transactionRepository.observeModifiedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val unmodifiedCount: StateFlow<Int> = app.transactionRepository.observeUnmodifiedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val monthRange = DateRange.thisMonth(LocalDate.now())
    val monthSummary: StateFlow<Summary> = app.transactionRepository
        .observeBetween(monthRange.first, monthRange.second)
        .map { StatsCalculator.summarize(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Summary(0, 0, 0))

    private val _lastResult = MutableStateFlow<SyncResult?>(null)
    val lastResult: StateFlow<SyncResult?> = _lastResult

    fun sync() {
        viewModelScope.launch {
            _lastResult.value = app.syncManager.sync()
        }
    }

    fun consumeResult() {
        _lastResult.value = null
    }
}
