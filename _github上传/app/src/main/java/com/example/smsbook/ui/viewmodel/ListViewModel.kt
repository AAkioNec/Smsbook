package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.data.db.CardInfo
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.stats.DateRange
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
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as SmsBookApp).transactionRepository

    val rangeType = MutableStateFlow(RangeType.THIS_MONTH)
    val customStart = MutableStateFlow(LocalDate.now())
    val customEnd = MutableStateFlow(LocalDate.now())
    val selectedCards = MutableStateFlow<Set<String>>(emptySet())
    /** 备注筛选：null=全部，true=已修改，false=未修改（待修改）。 */
    val remarkFilter = MutableStateFlow<Boolean?>(null)

    val cards: StateFlow<List<CardInfo>> = repo.observeCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = combine(
        rangeType, customStart, customEnd, remarkFilter, selectedCards
    ) { rt, cs, ce, rf, sc ->
        val (s, e) = if (rt == RangeType.CUSTOM) DateRange.custom(cs, ce) else rt.resolve(LocalDate.now())
        Filter(s, e, rf, sc)
    }.flatMapLatest { f ->
        repo.observeBetween(f.start, f.end).map { list ->
            list
                .filter {
                    when (f.remarkFilter) {
                        null -> true
                        true -> it.remark.isNotBlank()
                        false -> it.remark.isBlank()
                    }
                }
                .filter { f.cards.isEmpty() || cardKey(it) in f.cards }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 收支总金额：跟随日期 + 备注状态，不跟随卡片筛选。 */
    val remarkSummary: StateFlow<Summary> = combine(
        rangeType, customStart, customEnd, remarkFilter
    ) { rt, cs, ce, rf ->
        val (s, e) = if (rt == RangeType.CUSTOM) DateRange.custom(cs, ce) else rt.resolve(LocalDate.now())
        Triple(s, e, rf)
    }.flatMapLatest { (s, e, rf) ->
        repo.observeBetween(s, e).map { list ->
            val filtered = when (rf) {
                null -> list
                true -> list.filter { it.remark.isNotBlank() }
                false -> list.filter { it.remark.isBlank() }
            }
            StatsCalculator.summarize(filtered)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Summary(0, 0, 0))

    fun selectRange(rt: RangeType) {
        rangeType.value = rt
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        customStart.value = start
        customEnd.value = end
    }

    fun setRemarkFilter(modified: Boolean) {
        remarkFilter.value = modified
    }

    /** 点选「已修改/未修改」：再次点击已选中项则取消，回到全部。 */
    fun toggleRemarkFilter(modified: Boolean) {
        remarkFilter.value = if (remarkFilter.value == modified) null else modified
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

    private data class Filter(
        val start: Long,
        val end: Long,
        val remarkFilter: Boolean?,
        val cards: Set<String>
    )

    companion object {
        fun cardKey(t: TransactionEntity) = "${t.bankName}-${t.cardTail}"
        fun cardKey(c: CardInfo) = "${c.bankName}-${c.cardTail}"
    }
}
