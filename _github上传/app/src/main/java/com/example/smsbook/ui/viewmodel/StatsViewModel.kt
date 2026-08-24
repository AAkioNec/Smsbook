package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.stats.DateRange
import com.example.smsbook.stats.RemarkSlice
import com.example.smsbook.stats.StatsCalculator
import com.example.smsbook.stats.Summary
import com.example.smsbook.ui.RangeType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as SmsBookApp).transactionRepository

    val rangeType = MutableStateFlow(RangeType.THIS_MONTH)
    val customStart = MutableStateFlow(LocalDate.now())
    val customEnd = MutableStateFlow(LocalDate.now())

    val transactions: StateFlow<List<TransactionEntity>> =
        combine(rangeType, customStart, customEnd) { rt, cs, ce ->
            if (rt == RangeType.CUSTOM) DateRange.custom(cs, ce) else rt.resolve(LocalDate.now())
        }.flatMapLatest { (s, e) -> repo.observeBetween(s, e) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<Summary> = transactions.map { StatsCalculator.summarize(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Summary(0, 0, 0))

    val expenseSlices: StateFlow<List<RemarkSlice>> = transactions.map {
        StatsCalculator.remarkSlices(it, TransactionEntity.DIRECTION_OUT)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomeSlices: StateFlow<List<RemarkSlice>> = transactions.map {
        StatsCalculator.remarkSlices(it, TransactionEntity.DIRECTION_IN)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectRange(rt: RangeType) {
        rangeType.value = rt
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        customStart.value = start
        customEnd.value = end
    }
}
