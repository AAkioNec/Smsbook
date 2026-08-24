package com.example.smsbook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.ui.components.PieChart
import com.example.smsbook.ui.components.PieLegend
import com.example.smsbook.ui.components.RangeSelector
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.theme.IncomeGreen
import com.example.smsbook.ui.viewmodel.StatsViewModel
import com.example.smsbook.util.Formatters

@Composable
fun StatsScreen() {
    val vm: StatsViewModel = viewModel()
    val summary by vm.summary.collectAsState()
    val expenseSlices by vm.expenseSlices.collectAsState()
    val incomeSlices by vm.incomeSlices.collectAsState()
    val rangeType by vm.rangeType.collectAsState()
    val customStart by vm.customStart.collectAsState()
    val customEnd by vm.customEnd.collectAsState()

    var showExpense by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("收支统计", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        RangeSelector(rangeType, customStart, customEnd, vm::selectRange, vm::setCustomRange)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TotalCard("总收入", summary.incomeCents, IncomeGreen, Modifier.weight(1f))
            TotalCard("总支出", summary.expenseCents, ExpenseRed, Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = showExpense, onClick = { showExpense = true }, label = { Text("支出分类") })
            FilterChip(selected = !showExpense, onClick = { showExpense = false }, label = { Text("收入分类") })
        }

        val slices = if (showExpense) expenseSlices else incomeSlices
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PieChart(slices = slices, modifier = Modifier.size(220.dp))
        }
        PieLegend(slices = slices)
    }
}

@Composable
private fun TotalCard(title: String, cents: Long, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                Formatters.yuan(cents) + " 元",
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
