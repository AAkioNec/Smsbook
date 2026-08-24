package com.example.smsbook.parser

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object FieldExtractor {

    private val cardTailRegex = Regex("尾号[^0-9]{0,4}([0-9]{4})")
    private val timeRegex =
        Regex("([0-9]{1,2})月([0-9]{1,2})日[^0-9]{0,4}([0-9]{1,2}):([0-9]{1,2})")

    fun cardTail(body: String): String =
        cardTailRegex.find(body)?.groupValues?.get(1) ?: ""

    fun merchant(body: String): String {
        val p = Regex("\\(([^()]+)\\)|（([^（）]+)）").find(body)
        if (p != null) {
            return (p.groupValues[1].ifEmpty { p.groupValues[2] }).trim()
        }
        val inKw = Regex("在([^，。,;；]+?)(?:消费|支付|购买)").find(body)
        return inKw?.groupValues?.get(1)?.trim() ?: ""
    }

    /**
     * 短信只有月/日/时分没有年份，推断最近一次出现该月日的年份：
     * 若解析出的月日比今天晚，则属于去年。
     */
    fun occurredAt(body: String, fallback: Long, today: LocalDate): Long {
        val m = timeRegex.find(body) ?: return fallback
        val month = m.groupValues[1].toInt()
        val day = m.groupValues[2].toInt()
        val hour = m.groupValues[3].toInt()
        val minute = m.groupValues[4].toInt()
        val isFuture = month > today.monthValue ||
            (month == today.monthValue && day > today.dayOfMonth)
        val year = if (isFuture) today.year - 1 else today.year
        val dt = LocalDateTime.of(year, month, day, hour, minute)
        return dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
