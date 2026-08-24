package com.example.smsbook.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smsbook.stats.RemarkSlice
import com.example.smsbook.stats.StatsCalculator
import com.example.smsbook.ui.theme.PendingGray
import com.example.smsbook.util.Formatters
import java.util.Locale

/** 备注扇区配色，待修改固定灰色。 */
private val PiePalette = listOf(
    Color(0xFF42A5F5), // 蓝
    Color(0xFFFF7043), // 橙
    Color(0xFFAB47BC), // 紫
    Color(0xFFFFCA28), // 黄
    Color(0xFF26A69A), // 青
    Color(0xFFEC407A), // 粉
    Color(0xFF7E57C2), // 深紫
    Color(0xFF8D6E63)  // 棕
)

fun pieColor(remark: String, index: Int): Color =
    if (remark == StatsCalculator.PENDING_REMARK) PendingGray
    else PiePalette[index % PiePalette.size]

@Composable
fun PieChart(
    slices: List<RemarkSlice>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.totalCents }
    if (total <= 0L) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var startAngle = -90f
    Canvas(modifier = modifier) {
        slices.forEachIndexed { i, slice ->
            val sweep = slice.totalCents.toFloat() / total.toFloat() * 360f
            drawArc(
                color = pieColor(slice.remark, i),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true
            )
            startAngle += sweep
        }
    }
}

@Composable
fun PieLegend(
    slices: List<RemarkSlice>,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.totalCents }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slices.forEachIndexed { i, slice ->
            val percent = if (total > 0) slice.totalCents * 100.0 / total else 0.0
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(pieColor(slice.remark, i), CircleShape)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = slice.remark,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${Formatters.yuan(slice.totalCents)}元 · ${String.format(Locale.CHINA, "%.1f", percent)}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
