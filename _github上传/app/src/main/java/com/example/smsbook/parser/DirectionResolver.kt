package com.example.smsbook.parser

import com.example.smsbook.data.entity.TransactionEntity

object DirectionResolver {

    /** 按关键词位置判定收支：谁出现得靠前就判谁。 */
    fun resolve(body: String, rule: BankRule): String {
        val outIndex = rule.outKeywords
            .mapNotNull { kw -> body.indexOf(kw).takeIf { it >= 0 } }
            .minOrNull()
        val inIndex = rule.inKeywords
            .mapNotNull { kw -> body.indexOf(kw).takeIf { it >= 0 } }
            .minOrNull()
        return when {
            inIndex == null -> TransactionEntity.DIRECTION_OUT
            outIndex == null -> TransactionEntity.DIRECTION_IN
            inIndex < outIndex -> TransactionEntity.DIRECTION_IN
            else -> TransactionEntity.DIRECTION_OUT
        }
    }
}
