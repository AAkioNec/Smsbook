package com.example.smsbook.sync

/** 一次同步的结果统计。 */
data class SyncResult(
    val added: Int,
    val skipped: Int,
    val pending: Int,
    val ignored: Int,
    val durationMs: Long
) {
    fun summary(): String {
        val parts = mutableListOf<String>()
        if (added > 0) parts.add("新增 $added 笔")
        if (pending > 0) parts.add("$pending 笔待确认")
        if (added == 0 && pending == 0) parts.add("没有新账单")
        return parts.joinToString("，")
    }
}
