package com.example.smsbook.parser

import com.example.smsbook.sms.SmsRecord

object SenderFilter {

    /** 匹配银行（发件号白名单 或 正文银行标记），非银行短信返回 null。 */
    fun matchBank(sms: SmsRecord, rules: BankRules): BankRule? {
        val addr = sms.address.trim().replace("+86", "").replace(" ", "")
        return rules.banks.firstOrNull { rule ->
            val senderHit = rule.senders.any { addr.contains(it) }
            val markerHit = rule.bankMarkers.any { sms.body.contains(it) }
            senderHit || markerHit
        }
    }

    /** 噪声过滤：验证码/营销/账单提醒等，命中即丢弃。 */
    fun isNoise(body: String, rule: BankRule): Boolean =
        rule.noiseKeywords.any { body.contains(it) }
}
