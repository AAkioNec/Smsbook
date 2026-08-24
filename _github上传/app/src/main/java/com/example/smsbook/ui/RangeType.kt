package com.example.smsbook.ui

import com.example.smsbook.stats.DateRange
import java.time.LocalDate

/** 日期范围快捷选项。 */
enum class RangeType(val label: String) {
    THIS_MONTH("本月"),
    LAST_MONTH("上月"),
    THIS_WEEK("本周"),
    LAST_WEEK("上周"),
    CUSTOM("自定义");

    fun resolve(today: LocalDate): Pair<Long, Long> = when (this) {
        THIS_MONTH -> DateRange.thisMonth(today)
        LAST_MONTH -> DateRange.lastMonth(today)
        THIS_WEEK -> DateRange.thisWeek(today)
        LAST_WEEK -> DateRange.lastWeek(today)
        CUSTOM -> DateRange.custom(today, today)
    }
}
