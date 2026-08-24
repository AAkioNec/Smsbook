package com.example.smsbook.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 一笔账单。金额一律以「分」存储（Long），避免浮点误差。
 * remark 为空表示「待修改」，选过分类后为「已修改」。
 */
@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["fingerprint"], unique = true),
        Index(value = ["occurredAt"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fingerprint: String,
    val bankName: String,
    val cardTail: String,
    val amountCents: Long,
    val direction: String,
    val merchant: String,
    val method: String,
    val remark: String = "",
    val occurredAt: Long,
    val balanceCents: Long? = null,
    val smsBody: String = "",
    val smsAddress: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
) {
    companion object {
        const val DIRECTION_OUT = "OUT"
        const val DIRECTION_IN = "IN"
    }
}
