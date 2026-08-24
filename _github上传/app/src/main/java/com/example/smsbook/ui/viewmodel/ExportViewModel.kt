package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.export.CsvExporter
import com.example.smsbook.export.ShareHelper
import com.example.smsbook.stats.DateRange
import com.example.smsbook.ui.RangeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SmsBookApp
    private val repo = app.transactionRepository

    val rangeType = MutableStateFlow(RangeType.THIS_MONTH)
    val customStart = MutableStateFlow(LocalDate.now())
    val customEnd = MutableStateFlow(LocalDate.now())

    val previewCount: StateFlow<Int> =
        combine(rangeType, customStart, customEnd) { rt, cs, ce ->
            if (rt == RangeType.CUSTOM) DateRange.custom(cs, ce) else rt.resolve(LocalDate.now())
        }.flatMapLatest { (s, e) -> repo.observeBetween(s, e).map { it.size } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun selectRange(rt: RangeType) {
        rangeType.value = rt
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        customStart.value = start
        customEnd.value = end
    }

    fun export() {
        viewModelScope.launch {
            _message.value = null
            val (s, e) = if (rangeType.value == RangeType.CUSTOM) {
                DateRange.custom(customStart.value, customEnd.value)
            } else {
                rangeType.value.resolve(LocalDate.now())
            }
            val list = repo.getBetween(s, e)
            if (list.isEmpty()) {
                _message.value = "该时间段没有账单，无法导出"
                return@launch
            }
            val file = withContext(Dispatchers.IO) { CsvExporter(app).export(list, s, e) }
            ShareHelper.shareFile(app, file)
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
