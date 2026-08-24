package com.example.smsbook.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.theme.IncomeGreen
import com.example.smsbook.ui.theme.PendingGray
import com.example.smsbook.ui.theme.PrimaryBlue
import com.example.smsbook.ui.viewmodel.HomeViewModel
import com.example.smsbook.util.Formatters

@Composable
fun HomeScreen(
    hasSmsPermission: Boolean,
    onRequestPermission: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenModified: () -> Unit,
    onOpenUnmodified: () -> Unit
) {
    val vm: HomeViewModel = viewModel()
    val running by vm.running.collectAsState()
    val monthSummary by vm.monthSummary.collectAsState()
    val totalCount by vm.totalCount.collectAsState()
    val pendingCount by vm.pendingCount.collectAsState()
    val modifiedCount by vm.modifiedCount.collectAsState()
    val unmodifiedCount by vm.unmodifiedCount.collectAsState()
    val lastResult by vm.lastResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("短信记账", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        if (!hasSmsPermission) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "未授权读取短信，无法自动记账。",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(onClick = onRequestPermission) { Text("去授权") }
                }
            }
        }

        Button(
            onClick = { vm.sync() },
            enabled = !running && hasSmsPermission,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (running) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text("同步中…")
            } else {
                Text("同步账单", style = MaterialTheme.typography.titleMedium)
            }
        }

        lastResult?.let { r ->
            Text(
                "上次同步：${r.summary()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("本月收入", monthSummary.incomeCents, IncomeGreen, "+", Modifier.weight(1f))
            StatCard("本月支出", monthSummary.expenseCents, ExpenseRed, "-", Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("累计笔数", totalCount.toLong(), PrimaryBlue, "", Modifier.weight(1f))
            if (pendingCount > 0) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenReview)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "$pendingCount",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PendingGray,
                            fontWeight = FontWeight.Bold
                        )
                        Text("条待确认短信", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ClickableStatCard("已修改账单", modifiedCount, PrimaryBlue, onOpenModified, Modifier.weight(1f))
            ClickableStatCard("待修改账单", unmodifiedCount, PendingGray, onOpenUnmodified, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    cents: Long,
    color: Color,
    prefix: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (prefix.isEmpty()) cents.toString() else prefix + Formatters.yuan(cents),
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ClickableStatCard(
    title: String,
    count: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "$count",
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}
