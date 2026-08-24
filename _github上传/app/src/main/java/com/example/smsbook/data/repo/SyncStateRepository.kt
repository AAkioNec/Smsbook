package com.example.smsbook.data.repo

import com.example.smsbook.data.db.SyncStateDao
import com.example.smsbook.data.entity.SyncStateEntity

class SyncStateRepository(private val dao: SyncStateDao) {

    suspend fun getLong(key: String): Long? = dao.get(key)?.toLongOrNull()

    suspend fun putLong(key: String, value: Long) {
        dao.put(SyncStateEntity(key, value.toString()))
    }

    companion object {
        const val KEY_LAST_SYNC_WATERMARK = "last_sync_watermark"
    }
}
