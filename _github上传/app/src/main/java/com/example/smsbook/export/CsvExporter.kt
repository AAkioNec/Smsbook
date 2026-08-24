package com.example.smsbook.export

import android.content.Context
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.stats.StatsCalculator
import com.example.smsbook.util.Formatters
import java.io.File

class CsvExporter(private val context: Context) {

    fun export(transactions: List<TransactionEntity>, startMs: Long, endMs: Long): File {
        val dir = File(context.cacheDir, "export").apply { mkdirs() }
        val name = "账单_${Formatters.date(startMs)}_至_${Formatters.date(endMs)}.csv"
        val file = File(dir, name)

        val sb = StringBuilder()
        sb.append('﻿') // UTF-8 BOM，防止 Excel 打开中文乱码

        appendDetail(sb, transactions)
        appendSummary(sb, transactions)

        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    private fun appendDetail(sb: StringBuilder, transactions: List<TransactionEntity>) {
        sb.append("日期,时间,收支,金额(元),银行,卡尾号,收款方/付款方,类型,方式,备注,余额(元)\n")
        for (t in transactions) {
            sb.append(csvLine(
                Formatters.date(t.occurredAt),
                Formatters.time(t.occurredAt),
                if (t.direction == TransactionEntity.DIRECTION_IN) "收入" else "支出",
                Formatters.yuan(t.amountCents),
                t.bankName,
                t.cardTail,
                t.merchant,
                if (t.direction == TransactionEntity.DIRECTION_IN) "收入" else "支出",
                t.method,
                t.remark.ifBlank { "待修改" },
                t.balanceCents?.let { Formatters.yuan(it) } ?: ""
            ))
            sb.append('\n')
        }
    }

    private fun appendSummary(sb: StringBuilder, transactions: List<TransactionEntity>) {
        val summary = StatsCalculator.summarize(transactions)
        val expenseSlices = StatsCalculator.remarkSlices(transactions, TransactionEntity.DIRECTION_OUT)
        val incomeSlices = StatsCalculator.remarkSlices(transactions, TransactionEntity.DIRECTION_IN)

        sb.append('\n')
        sb.append("总计\n")
        sb.append(csvLine("总收入(元)", Formatters.yuan(summary.incomeCents))).append('\n')
        sb.append(csvLine("总支出(元)", Formatters.yuan(summary.expenseCents))).append('\n')
        sb.append(csvLine("总笔数", summary.count.toString())).append('\n')

        sb.append('\n')
        sb.append("支出分类汇总\n")
        sb.append("备注分类,金额(元),笔数\n")
        for (s in expenseSlices) {
            sb.append(csvLine(s.remark, Formatters.yuan(s.totalCents), s.count.toString())).append('\n')
        }

        sb.append('\n')
        sb.append("收入分类汇总\n")
        sb.append("备注分类,金额(元),笔数\n")
        for (s in incomeSlices) {
            sb.append(csvLine(s.remark, Formatters.yuan(s.totalCents), s.count.toString())).append('\n')
        }
    }

    private fun csvLine(vararg fields: String): String =
        fields.joinToString(",") { escape(it) }

    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
}
