package com.example.smsbook.data.repo

import com.example.smsbook.data.db.CardInfo
import com.example.smsbook.data.db.DirectionSum
import com.example.smsbook.data.db.RemarkSum
import com.example.smsbook.data.db.TransactionDao
import com.example.smsbook.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {

    fun observeBetween(start: Long, end: Long): Flow<List<TransactionEntity>> =
        dao.observeBetween(start, end)

    suspend fun getBetween(start: Long, end: Long): List<TransactionEntity> =
        dao.getBetween(start, end)

    suspend fun findByFingerprint(fingerprint: String): TransactionEntity? =
        dao.findByFingerprint(fingerprint)

    suspend fun insert(entity: TransactionEntity): Long = dao.insert(entity)

    suspend fun insertAll(entities: List<TransactionEntity>): List<Long> = dao.insertAll(entities)

    suspend fun updateRemark(id: Long, remark: String) = dao.updateRemark(id, remark)

    suspend fun softDelete(id: Long) = dao.softDelete(id)

    suspend fun sumByDirection(start: Long, end: Long): List<DirectionSum> =
        dao.sumByDirection(start, end)

    suspend fun sumByRemark(start: Long, end: Long): List<RemarkSum> =
        dao.sumByRemark(start, end)

    fun observeCards(): Flow<List<CardInfo>> = dao.observeCards()

    fun observeCount(): Flow<Int> = dao.observeCount()

    fun observeModifiedCount(): Flow<Int> = dao.observeModifiedCount()

    fun observeUnmodifiedCount(): Flow<Int> = dao.observeUnmodifiedCount()
}
