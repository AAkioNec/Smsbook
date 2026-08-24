package com.example.smsbook.util

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

object Formatters {

    /** 分 → "64.00" */
    fun yuan(cents: Long): String = String.format(Locale.CHINA, "%.2f", cents / 100.0)

    /** 带符号金额：支出负、收入正，如 "-64.00" / "+8000.00" */
    fun signedYuan(cents: Long, direction: String): String {
        val sign = if (direction == "IN") "+" else "-"
        return sign + yuan(cents)
    }

    /** "2026年08月23日 21:53" */
    fun dateTime(ms: Long): String =
        SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA).format(Date(ms))

    fun date(ms: Long): String =
        SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA).format(Date(ms))

    fun time(ms: Long): String =
        SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(ms))
}

/** LocalDate → 当天 0 点毫秒时间戳，便于与 DB 的时间戳对齐。 */
fun LocalDate.epochMillis(): Long =
    atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
