package com.example.smsbook.parser

import com.example.smsbook.data.entity.TransactionEntity

sealed class ParseResult {
    /** 解析成功，得到一笔账单。 */
    data class Success(val transaction: TransactionEntity) : ParseResult()

    /** 主动忽略（非银行短信 / 噪声短信），不计入待确认。 */
    data class Ignored(val reason: String) : ParseResult()

    /** 是银行短信但解析失败，进入「待确认」。 */
    data class Failed(val reason: String) : ParseResult()
}
