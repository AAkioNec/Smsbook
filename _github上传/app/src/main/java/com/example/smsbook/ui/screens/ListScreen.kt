package com.example.smsbook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.category.RemarkCatalog
import com.example.smsbook.data.db.CardInfo
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.stats.Summary
import com.example.smsbook.ui.components.RangeSelector
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.theme.IncomeGreen
import com.example.smsbook.ui.theme.PendingGray
import com.example.smsbook.ui.theme.PrimaryBlue
import com.example.smsbook.ui.viewmodel.ListViewModel
import com.example.smsbook.util.Formatters

@Composable
fun ListScreen(vm: ListViewModel) {
    val transactions by vm.transactions.collectAsState()
    val cards by vm.cards.collectAsState()
    val rangeType by vm.rangeType.collectAsState()
    val customStart by vm.customStart.collectAsState()
    val customEnd by vm.customEnd.collectAsState()
    val selectedCards by vm.selectedCards.collectAsState()
    val remarkFilter by vm.remarkFilter.collectAsState()
    val summary by vm.remarkSummary.collectAsState()

    var editing by remember { mutableStateOf<TransactionEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("账单明细", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        RangeSelector(rangeType, customStart, customEnd, vm::selectRange, vm::setCustomRange)
        RemarkFilterRow(remarkFilter, vm::toggleRemarkFilter)
        TotalSummaryRow(summary)
        CardFilterRow(cards, selectedCards, vm::toggleCard, vm::clearCards)
        TableHeader()

        if (transactions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "暂无账单，去首页点「同步账单」",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(transactions, key = { it.id }) { t ->
                    TransactionRow(t) { editing = t }
                }
            }
        }
    }

    editing?.let { t ->
        TransactionDetailDialog(
            transaction = t,
            onDismiss = { editing = null },
            onRemark = { r -> vm.updateRemark(t.id, r); editing = null },
            onDelete = { vm.softDelete(t.id); editing = null }
        )
    }
}

@Composable
private fun CardFilterRow(
    cards: List<CardInfo>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onClear: () -> Unit
) {
    if (cards.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("按卡筛选", style = MaterialTheme.typography.bodySmall)
            if (selected.isNotEmpty()) {
                TextButton(onClick = onClear) { Text("清除") }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cards.forEach { c ->
                val key = ListViewModel.cardKey(c)
                FilterChip(
                    selected = key in selected,
                    onClick = { onToggle(key) },
                    label = { Text("${c.bankName}·${c.cardTail}") }
                )
            }
        }
    }
}

@Composable
private fun TableHeader() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("金额", Modifier.weight(0.9f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("时间", Modifier.weight(1.3f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("对方", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("备注", Modifier.weight(0.8f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider()
}

@Composable
private fun TransactionRow(t: TransactionEntity, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            (if (t.direction == TransactionEntity.DIRECTION_IN) "+" else "-") + Formatters.yuan(t.amountCents),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (t.direction == TransactionEntity.DIRECTION_IN) IncomeGreen else ExpenseRed,
            modifier = Modifier.weight(0.9f)
        )
        Column(Modifier.weight(1.3f)) {
            Text(Formatters.date(t.occurredAt), style = MaterialTheme.typography.bodyMedium)
            Text(
                Formatters.time(t.occurredAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            t.merchant.ifBlank { "未知" },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        RemarkBadge(t.remark, Modifier.weight(0.8f))
    }
}

@Composable
private fun RemarkBadge(remark: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val pending = remark.isBlank()
        Text(
            if (pending) "待修改" else remark,
            style = MaterialTheme.typography.labelSmall,
            color = if (pending) PendingGray else PrimaryBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .background(
                    if (pending) PendingGray.copy(alpha = 0.12f) else PrimaryBlue.copy(alpha = 0.12f),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TransactionDetailDialog(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    onRemark: (String) -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = transaction.direction == TransactionEntity.DIRECTION_IN
    val options = RemarkCatalog.optionsFor(transaction.direction)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isIncome) "收入详情" else "支出详情") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow("时间", Formatters.dateTime(transaction.occurredAt))
                DetailRow("类型", if (isIncome) "收入" else "支出")
                DetailRow(
                    "金额",
                    (if (isIncome) "+" else "-") + Formatters.yuan(transaction.amountCents) + " 元"
                )
                DetailRow("收款方/付款方", transaction.merchant.ifBlank { "未知" })
                DetailRow("银行", "${transaction.bankName} ${transaction.cardTail}".trim())
                transaction.balanceCents?.let { DetailRow("余额", Formatters.yuan(it) + " 元") }
                DetailRow("方式", transaction.method)
                HorizontalDivider()
                Text("备注分类", style = MaterialTheme.typography.labelLarge)
                options.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { r ->
                            FilterChip(
                                selected = transaction.remark == r,
                                onClick = { onRemark(r) },
                                label = { Text(r) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
        dismissButton = { TextButton(onClick = onDelete) { Text("删除", color = ExpenseRed) } }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RemarkFilterRow(
    selected: Boolean?,
    onToggle: (Boolean) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == true,
            onClick = { onToggle(true) },
            label = { Text("已修改") }
        )
        FilterChip(
            selected = selected == false,
            onClick = { onToggle(false) },
            label = { Text("未修改") }
        )
    }
}

@Composable
private fun TotalSummaryRow(summary: Summary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "支出 -${Formatters.yuan(summary.expenseCents)} 元",
            style = MaterialTheme.typography.titleMedium,
            color = ExpenseRed,
            fontWeight = FontWeight.Bold
        )
        Text(
            "收入 +${Formatters.yuan(summary.incomeCents)} 元",
            style = MaterialTheme.typography.titleMedium,
            color = IncomeGreen,
            fontWeight = FontWeight.Bold
        )
    }
}
