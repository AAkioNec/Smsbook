package com.example.smsbook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.ui.components.RangeSelector
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.viewmodel.ExportViewModel

@Composable
fun ExportScreen() {
    val vm: ExportViewModel = viewModel()
    val previewCount by vm.previewCount.collectAsState()
    val rangeType by vm.rangeType.collectAsState()
    val customStart by vm.customStart.collectAsState()
    val customEnd by vm.customEnd.collectAsState()
    val message by vm.message.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("导出账单", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        RangeSelector(rangeType, customStart, customEnd, vm::selectRange, vm::setCustomRange)

        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("导出为 CSV 文件（Excel 可直接打开）")
                Text("共 $previewCount 笔账单", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "导出后自动跳转到微信「转发」，选择接收人即可发送。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = { vm.export() },
            enabled = previewCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("导出并分享到微信")
        }

        message?.let {
            Text(it, color = ExpenseRed, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
