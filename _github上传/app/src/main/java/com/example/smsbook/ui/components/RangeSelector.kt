package com.example.smsbook.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smsbook.ui.RangeType
import com.example.smsbook.util.Formatters
import com.example.smsbook.util.epochMillis
import java.time.LocalDate
import java.time.YearMonth

/** 日期范围快捷选择：本月/上月/本周/上周/自定义（自定义弹滚轮选起止）。 */
@Composable
fun RangeSelector(
    rangeType: RangeType,
    customStart: LocalDate,
    customEnd: LocalDate,
    onSelect: (RangeType) -> Unit,
    onCustomChange: (LocalDate, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showStart by remember { mutableStateOf(false) }
    var showEnd by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box {
            OutlinedButton(onClick = { menuExpanded = true }) {
                Text(rangeType.label)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                RangeType.entries.forEach { rt ->
                    DropdownMenuItem(
                        text = { Text(rt.label) },
                        onClick = { onSelect(rt); menuExpanded = false }
                    )
                }
            }
        }

        if (rangeType == RangeType.CUSTOM) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showStart = true }) {
                    Text(Formatters.date(customStart.epochMillis()))
                }
                Text("至")
                OutlinedButton(onClick = { showEnd = true }) {
                    Text(Formatters.date(customEnd.epochMillis()))
                }
            }
        }
    }

    if (showStart) {
        DateWheelPickerDialog(
            initialDate = customStart,
            onConfirm = { onCustomChange(it, customEnd); showStart = false },
            onDismiss = { showStart = false }
        )
    }
    if (showEnd) {
        DateWheelPickerDialog(
            initialDate = customEnd,
            onConfirm = { onCustomChange(customStart, it); showEnd = false },
            onDismiss = { showEnd = false }
        )
    }
}

/** 年/月/日三列滚轮日期选择对话框。 */
@Composable
fun DateWheelPickerDialog(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val years = (2026..2126).map { it.toString() }
    val months = (1..12).map { it.toString() }

    var year by remember { mutableStateOf(initialDate.year) }
    var month by remember { mutableStateOf(initialDate.monthValue) }
    var day by remember { mutableStateOf(initialDate.dayOfMonth) }

    val maxDay = YearMonth.of(year, month).lengthOfMonth()
    val days = (1..maxDay).map { it.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择日期") },
        text = {
            Row(horizontalArrangement = Arrangement.Center) {
                WheelPicker(years, years.indexOf(year.toString()), Modifier.weight(1f)) {
                    year = 2026 + it
                }
                WheelPicker(months, month - 1, Modifier.weight(1f)) {
                    month = 1 + it
                }
                val dayMod = Modifier.weight(1f)
                androidx.compose.runtime.key(year, month) {
                    WheelPicker(days, (day - 1).coerceIn(0, maxDay - 1), dayMod) {
                        day = 1 + it
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalDate.of(year, month, day.coerceAtMost(maxDay))) }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
