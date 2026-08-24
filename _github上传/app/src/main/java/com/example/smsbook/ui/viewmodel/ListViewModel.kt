package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.data.db.CardInfo
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.stats.DateRange
import com.example.smsbook.ui.RangeType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as SmsBookApp).transactionRepository

    val rangeType = MutableStateFlow(RangeType.THIS_MONTH)
    val customStart = MutableStateFlow(LocalDate.now())
    val customEnd = MutableStateFlow(LocalDate.now())
    val selectedCards = MutableStateFlow<Set<String>>(emptySet())

    val cards: StateFlow<List<CardInfo>> = repo.observeCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = combine(
        rangeType, customStart, customEnd, selectedCards
    ) { rt, cs, ce, sc ->
        val (s, e) = if (rt == RangeType.CUSTOM) DateRange.custom(cs, ce) else rt.resolve(LocalDate.now())
        Triple(s, e, sc)
    }.flatMapLatest { (s, e, sc) ->
        repo.observeBetween(s, e).map { list ->
            if (sc.isEmpty()) list else list.filter { cardKey(it) in sc }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectRange(rt: RangeType) {
        rangeType.value = rt
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        customStart.value = start
        customEnd.value = end
    }

    fun toggleCard(key: String) {
        selectedCards.value = selectedCards.value.let {
            if (key in it) it - key else it + key
        }
    }

    fun clearCards() {
        selectedCards.value = emptySet()
    }

    fun updateRemark(id: Long, remark: String) {
        viewModelScope.launch { repo.updateRemark(id, remark) }
    }

    fun softDelete(id: Long) {
        viewModelScope.launch { repo.softDelete(id) }
    }

    companion object {
        fun cardKey(t: TransactionEntity) = "${t.bankName}-${t.cardTail}"
        fun cardKey(c: CardInfo) = "${c.bankName}-${c.cardTail}"
    }
}
