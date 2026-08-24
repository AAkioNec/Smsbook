package com.example.smsbook.parser

/** 一家银行的识别与解析规则。 */
data class BankRule(
    val bankCode: String,
    val bankName: String,
    val senders: List<String>,
    val bankMarkers: List<String>,
    val outKeywords: List<String>,
    val inKeywords: List<String>,
    val noiseKeywords: List<String>
)

data class BankRules(val banks: List<BankRule>)
