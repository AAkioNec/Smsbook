package com.example.smsbook.parser

import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.data.entity.UnparsedSmsEntity
import com.example.smsbook.sms.Fingerprint
import com.example.smsbook.sms.SmsRecord
import java.time.LocalDate

class SmsParser(private val rules: BankRules) {

    fun parse(sms: SmsRecord, today: LocalDate): ParseResult {
        val rule = SenderFilter.matchBank(sms, rules)
            ?: return ParseResult.Ignored("非银行短信")
        if (SenderFilter.isNoise(sms.body, rule)) {
            return ParseResult.Ignored("噪声短信")
        }

        val amount = AmountExtractor.extract(sms.body)
            ?: return ParseResult.Failed("无法提取金额")

        val merchant = FieldExtractor.merchant(sms.body)
        val transaction = TransactionEntity(
            fingerprint = Fingerprint.of(sms.address, sms.date, sms.body),
            bankName = rule.bankName,
            cardTail = FieldExtractor.cardTail(sms.body),
            amountCents = amount.amountCents,
            direction = DirectionResolver.resolve(sms.body, rule),
            merchant = merchant,
            method = merchant,
            remark = "",
            occurredAt = FieldExtractor.occurredAt(sms.body, sms.date, today),
            balanceCents = amount.balanceCents,
            smsBody = sms.body,
            smsAddress = sms.address
        )
        return ParseResult.Success(transaction)
    }

    fun toUnparsed(sms: SmsRecord, reason: String): UnparsedSmsEntity = UnparsedSmsEntity(
        fingerprint = Fingerprint.of(sms.address, sms.date, sms.body),
        address = sms.address,
        body = sms.body,
        date = sms.date,
        reason = reason
    )
}
