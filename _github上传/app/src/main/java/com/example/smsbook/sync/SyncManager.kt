package com.example.smsbook.sync

import android.content.Context
import androidx.room.withTransaction
import com.example.smsbook.data.db.AppDatabase
import com.example.smsbook.data.entity.SyncStateEntity
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.data.entity.UnparsedSmsEntity
import com.example.smsbook.data.repo.SyncStateRepository
import com.example.smsbook.parser.ParseResult
import com.example.smsbook.parser.SmsParser
import com.example.smsbook.sms.Fingerprint
import com.example.smsbook.sms.SmsReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import java.time.LocalDate

/**
 * 同步管线核心：读短信 → 过滤 → 解析 → 去重 → 入库 → 推进水位线。
 * 不重复靠「指纹 + 数据库唯一索引」，不漏读靠「水位线往前回溯 3 天」。
 * 广播、手动按钮、定时任务、冷启动全部走这一个 sync()，保证行为一致。
 */
class SyncManager(
    private val context: Context,
    private val db: AppDatabase,
    private val parser: SmsParser
) {
    private val mutex = Mutex()
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    private val lookbackWindowMs = 3L * 24 * 60 * 60 * 1000
    private val initialScanDays = 365L

    /** 已在同步中则直接返回空结果，防止并发。 */
    suspend fun sync(): SyncResult {
        if (!mutex.tryLock()) return SyncResult(0, 0, 0, 0, 0)
        _running.value = true
        try {
            return doSync()
        } finally {
            _running.value = false
            mutex.unlock()
        }
    }

    private suspend fun doSync(): SyncResult {
        val started = System.currentTimeMillis()
        val now = System.currentTimeMillis()
        val watermark =
            db.syncStateDao().get(SyncStateRepository.KEY_LAST_SYNC_WATERMARK)?.toLongOrNull()
        // 增量：往前多扫 3 天；首次：扫最近 365 天
        val fromTime = watermark?.let { it - lookbackWindowMs }
            ?: (now - initialScanDays * 24L * 60 * 60 * 1000)

        val records = SmsReader.read(context, fromTime)
        val today = LocalDate.now()

        val toInsert = mutableListOf<TransactionEntity>()
        val toUnparsed = mutableListOf<UnparsedSmsEntity>()
        val seen = HashSet<String>()
        var ignored = 0
        var maxDate = watermark ?: fromTime

        for (sms in records) {
            val fp = Fingerprint.of(sms.address, sms.date, sms.body)
            if (!seen.add(fp)) continue
            if (sms.date > maxDate) maxDate = sms.date
            when (val r = parser.parse(sms, today)) {
                is ParseResult.Success -> toInsert.add(r.transaction)
                is ParseResult.Failed -> toUnparsed.add(parser.toUnparsed(sms, r.reason))
                is ParseResult.Ignored -> ignored++
            }
        }

        var added = 0
        var skipped = 0
        var pending = 0
        if (records.isNotEmpty()) {
            // 单个事务：插入 + 推进水位线，要么全成要么全不推进
            db.withTransaction {
                if (toInsert.isNotEmpty()) {
                    val ids = db.transactionDao().insertAll(toInsert)
                    added = ids.count { it != -1L }
                    skipped = ids.count { it == -1L }
                }
                for (u in toUnparsed) {
                    if (db.unparsedSmsDao().insert(u) != -1L) pending++
                }
                db.syncStateDao().put(
                    SyncStateEntity(SyncStateRepository.KEY_LAST_SYNC_WATERMARK, maxDate.toString())
                )
            }
        }

        return SyncResult(added, skipped, pending, ignored, System.currentTimeMillis() - started)
    }
}
