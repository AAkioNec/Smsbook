package com.example.smsbook.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smsbook.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class DirectionSum(val direction: String, val total: Long, val count: Int)
data class RemarkSum(val remark: String, val total: Long, val count: Int)
data class CardInfo(val bankName: String, val cardTail: String)

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<TransactionEntity>): List<Long>

    @Query("SELECT * FROM transactions WHERE fingerprint = :fingerprint LIMIT 1")
    suspend fun findByFingerprint(fingerprint: String): TransactionEntity?

    @Query(
        "SELECT * FROM transactions WHERE isDeleted = 0 AND occurredAt >= :start AND occurredAt < :end " +
            "ORDER BY occurredAt DESC, id DESC"
    )
    fun observeBetween(start: Long, end: Long): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions WHERE isDeleted = 0 AND occurredAt >= :start AND occurredAt < :end " +
            "ORDER BY occurredAt DESC, id DESC"
    )
    suspend fun getBetween(start: Long, end: Long): List<TransactionEntity>

    @Query(
        "SELECT direction, SUM(amountCents) AS total, COUNT(*) AS count FROM transactions " +
            "WHERE isDeleted = 0 AND occurredAt >= :start AND occurredAt < :end GROUP BY direction"
    )
    suspend fun sumByDirection(start: Long, end: Long): List<DirectionSum>

    @Query(
        "SELECT remark, SUM(amountCents) AS total, COUNT(*) AS count FROM transactions " +
            "WHERE isDeleted = 0 AND occurredAt >= :start AND occurredAt < :end " +
            "GROUP BY remark ORDER BY total DESC"
    )
    suspend fun sumByRemark(start: Long, end: Long): List<RemarkSum>

    @Query(
        "SELECT DISTINCT bankName, cardTail FROM transactions WHERE isDeleted = 0 " +
            "ORDER BY bankName, cardTail"
    )
    fun observeCards(): Flow<List<CardInfo>>

    @Query("UPDATE transactions SET remark = :remark WHERE id = :id")
    suspend fun updateRemark(id: Long, remark: String)

    @Query("UPDATE transactions SET amountCents = :amountCents WHERE id = :id")
    suspend fun updateAmount(id: Long, amountCents: Long)

    @Query("UPDATE transactions SET isDeleted = 1 WHERE id = :id")
    suspend fun softDelete(id: Long)

    @Query("SELECT COUNT(*) FROM transactions WHERE isDeleted = 0")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM transactions WHERE isDeleted = 0 AND remark != ''")
    fun observeModifiedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM transactions WHERE isDeleted = 0 AND remark = ''")
    fun observeUnmodifiedCount(): Flow<Int>
}
