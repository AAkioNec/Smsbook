package com.example.smsbook.stats

/** 区间收支汇总。 */
data class Summary(
    val incomeCents: Long,
    val expenseCents: Long,
    val count: Int
)

/** 饼图里的一个扇区（按备注分类）。 */
data class RemarkSlice(
    val remark: String,
    val totalCents: Long,
    val count: Int
)
