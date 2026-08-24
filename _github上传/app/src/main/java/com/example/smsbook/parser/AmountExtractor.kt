package com.example.smsbook.parser

import kotlin.math.roundToLong

object AmountExtractor {

    private val balanceRegex =
        Regex("余额[为是]?\\s*[人民币RMB￥¥CNY]?\\s*([0-9][0-9,]*\\.?[0-9]{0,2})\\s*元")
    private val amountRegex =
        Regex("([0-9][0-9,]*\\.?[0-9]{0,2})\\s*元")

    /**
     * 提取交易金额与余额。
     * 顺序很关键：① 先剥「余额…元」② 再剥「(商户)」③ 剩下的「…元」才是交易金额。
     */
    fun extract(body: String): AmountResult? {
        var text = body
        var balanceCents: Long? = null

        val balanceMatch = balanceRegex.find(text)
        if (balanceMatch != null) {
            balanceCents = parseCents(balanceMatch.groupValues[1])
            text = text.removeRange(balanceMatch.range)
        }

        // 去掉半角/全角括号内容，防止商户名里的数字（如"充值98元套餐"）干扰金额
        text = text.replace(Regex("\\([^()]*\\)"), " ")
            .replace(Regex("（[^（）]*）"), " ")

        val amountMatch = amountRegex.find(text) ?: return null
        val amountCents = parseCents(amountMatch.groupValues[1])
        return AmountResult(amountCents, balanceCents)
    }

    private fun parseCents(raw: String): Long {
        val cleaned = raw.replace(",", "")
        val d = cleaned.toDoubleOrNull() ?: 0.0
        return (d * 100).roundToLong()
    }

    data class AmountResult(val amountCents: Long, val balanceCents: Long?)
}
