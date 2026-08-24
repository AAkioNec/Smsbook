package com.example.smsbook.stats

import com.example.smsbook.data.entity.TransactionEntity

object StatsCalculator {

    const val PENDING_REMARK = "待修改"

    fun summarize(transactions: List<TransactionEntity>): Summary {
        var income = 0L
        var expense = 0L
        for (t in transactions) {
            if (t.direction == TransactionEntity.DIRECTION_IN) income += t.amountCents
            else expense += t.amountCents
        }
        return Summary(income, expense, transactions.size)
    }

    /** 某方向的备注分类统计；空备注归入「待修改」。 */
    fun remarkSlices(transactions: List<TransactionEntity>, direction: String): List<RemarkSlice> =
        transactions
            .filter { it.direction == direction }
            .groupBy { it.remark.ifBlank { PENDING_REMARK } }
            .map { (remark, list) ->
                RemarkSlice(remark, list.sumOf { it.amountCents }, list.size)
            }
            .sortedByDescending { it.totalCents }
}
