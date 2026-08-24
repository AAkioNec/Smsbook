package com.example.smsbook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 语义色：支出红、收入绿、待修改灰
val ExpenseRed = Color(0xFFD32F2F)
val IncomeGreen = Color(0xFF2E7D32)
val PendingGray = Color(0xFF9E9E9E)
val PrimaryBlue = Color(0xFF2F6FED)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FB),
    onPrimaryContainer = Color(0xFF0B3B91),
    secondary = Color(0xFF5B7AC7),
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF1B1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1B1B1F),
    surfaceVariant = Color(0xFFE7EBF0),
    onSurfaceVariant = Color(0xFF44474E),
    outline = Color(0xFFC3C7CE),
    error = ExpenseRed
)

@Composable
fun SmsBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
