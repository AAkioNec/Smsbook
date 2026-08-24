package com.example.smsbook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.category.RemarkCatalog
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.data.entity.UnparsedSmsEntity
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.viewmodel.ReviewViewModel
import com.example.smsbook.util.Formatters
import kotlin.math.roundToLong

@Composable
fun ReviewScreen(onBack: () -> Unit) {
    val vm: ReviewViewModel = viewModel()
    val unparsed by vm.unparsed.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            Text("待确认短信", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        if (unparsed.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("没有待确认的短信", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(unparsed, key = { it.id }) { u ->
                    UnparsedCard(
                        entity = u,
                        onDismiss = { vm.dismiss(u.id) },
                        onConfirm = { amount, direction, merchant, remark ->
                            vm.confirm(u, amount, direction, merchant, remark, u.date, "", "")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UnparsedCard(
    entity: UnparsedSmsEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String, String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Card {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                Formatters.dateTime(entity.date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(entity.body, style = MaterialTheme.typography.bodyMedium)
            if (entity.reason.isNotBlank()) {
                Text("未识别原因：${entity.reason}", style = MaterialTheme.typography.bodySmall, color = ExpenseRed)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDismiss) {
                    Text("忽略", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { showDialog = true }) { Text("手动录入") }
            }
        }
    }

    if (showDialog) {
        ManualEntryDialog(
            entity = entity,
            onDismiss = { showDialog = false },
            onConfirm = { a, d, m, r -> onConfirm(a, d, m, r); showDialog = false }
        )
    }
}

@Composable
private fun ManualEntryDialog(
    entity: UnparsedSmsEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String, String) -> Unit
) {
    var direction by remember { mutableStateOf(TransactionEntity.DIRECTION_OUT) }
    var amountText by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("手动录入账单") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    entity.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = direction == TransactionEntity.DIRECTION_OUT,
                        onClick = { direction = TransactionEntity.DIRECTION_OUT },
                        label = { Text("支出") }
                    )
                    FilterChip(
                        selected = direction == TransactionEntity.DIRECTION_IN,
                        onClick = { direction = TransactionEntity.DIRECTION_IN },
                        label = { Text("收入") }
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("金额（元）") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text("收款方/付款方") },
                    singleLine = true
                )
                Text("备注分类", style = MaterialTheme.typography.labelLarge)
                RemarkCatalog.optionsFor(direction).chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { r ->
                            FilterChip(
                                selected = remark == r,
                                onClick = { remark = r },
                                label = { Text(r) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val yuan = amountText.toDoubleOrNull() ?: 0.0
                val cents = (yuan * 100).roundToLong()
                if (cents > 0) onConfirm(cents, direction, merchant, remark)
            }) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
