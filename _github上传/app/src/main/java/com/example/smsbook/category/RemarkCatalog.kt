package com.example.smsbook.category

import com.example.smsbook.data.entity.TransactionEntity

/** 备注（分类）选项，固定列表。 */
object RemarkCatalog {

    val expenseRemarks = listOf("饮食", "购物", "娱乐", "游戏", "出行", "服务", "存款", "转账", "其他")
    val incomeRemarks = listOf("薪资", "转账", "其他")

    fun optionsFor(direction: String): List<String> =
        if (direction == TransactionEntity.DIRECTION_IN) incomeRemarks else expenseRemarks
}
