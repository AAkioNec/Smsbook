package com.example.smsbook.sms

/** 一条原始短信，只保留解析需要的字段。 */
data class SmsRecord(
    val id: Long,
    val address: String,
    val body: String,
    val date: Long
)
