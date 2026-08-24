package com.example.smsbook.stats

import java.time.LocalDate
import java.time.ZoneId

/**
 * 日期区间计算。返回 [startMs, endMs) 左闭右开，方便 SQL 查询。
 */
object DateRange {

    fun thisMonth(today: LocalDate): Pair<Long, Long> {
        val start = today.withDayOfMonth(1)
        return start.toEpochMs() to start.plusMonths(1).toEpochMs()
    }

    fun lastMonth(today: LocalDate): Pair<Long, Long> {
        val start = today.minusMonths(1).withDayOfMonth(1)
        return start.toEpochMs() to start.plusMonths(1).toEpochMs()
    }

    fun thisWeek(today: LocalDate): Pair<Long, Long> {
        val start = today.minusDays((today.dayOfWeek.value - 1).toLong()) // 周一
        return start.toEpochMs() to start.plusWeeks(1).toEpochMs()
    }

    fun lastWeek(today: LocalDate): Pair<Long, Long> {
        val thisStart = today.minusDays((today.dayOfWeek.value - 1).toLong())
        return thisStart.minusWeeks(1).toEpochMs() to thisStart.toEpochMs()
    }

    fun custom(start: LocalDate, endInclusive: LocalDate): Pair<Long, Long> =
        start.toEpochMs() to endInclusive.plusDays(1).toEpochMs()

    private fun LocalDate.toEpochMs(): Long =
        atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
