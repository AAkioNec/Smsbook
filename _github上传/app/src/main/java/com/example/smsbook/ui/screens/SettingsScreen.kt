package com.example.smsbook.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsbook.AppConfig
import com.example.smsbook.ui.theme.ExpenseRed
import com.example.smsbook.ui.theme.IncomeGreen
import com.example.smsbook.ui.viewmodel.SettingsViewModel
import com.example.smsbook.ui.viewmodel.UpdateState

@Composable
fun SettingsScreen() {
    val vm: SettingsViewModel = viewModel()
    val updateState by vm.updateState.collectAsState()
    val context = LocalContext.current

    val smsGranted = ContextCompat.checkSelfPermission(
        context, Manifest.permission.READ_SMS
    ) == PackageManager.PERMISSION_GRANTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("设置", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("短信权限", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (smsGranted) "已授权" else "未授权",
                    color = if (smsGranted) IncomeGreen else ExpenseRed
                )
                if (!smsGranted) {
                    TextButton(onClick = { openAppSettings(context) }) { Text("去系统设置开启") }
                }
            }
        }

        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("检查更新", style = MaterialTheme.typography.titleMedium)
                Text(
                    "当前版本 ${AppConfig.APP_VERSION}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (val s = updateState) {
                    is UpdateState.Idle -> Button(onClick = { vm.checkUpdate() }) { Text("检查更新") }
                    is UpdateState.Checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("检查中…")
                    }
                    is UpdateState.Found -> {
                        Text("最新版本：${s.info.tag}", color = IncomeGreen)
                        if (s.info.notes.isNotBlank()) {
                            Text(
                                s.info.notes,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(onClick = { openUrl(context, s.info.url) }) { Text("前往更新") }
                    }
                    is UpdateState.Error -> {
                        Text(s.message, color = ExpenseRed)
                        Button(onClick = { vm.checkUpdate() }) { Text("重试") }
                    }
                }
            }
        }

        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("关于", style = MaterialTheme.typography.titleMedium)
                Text(
                    "短信记账 · 数据仅保存在本机",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "分享 APK 不包含任何账单数据",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.parse("package:${context.packageName}")
    )
    context.startActivity(intent)
}

private fun openUrl(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
