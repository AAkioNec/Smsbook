package com.example.smsbook.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 解析失败的银行短信，进入「待确认」列表，防止漏读。 */
@Entity(
    tableName = "unparsed_sms",
    indices = [Index(value = ["fingerprint"], unique = true)]
)
data class UnparsedSmsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fingerprint: String,
    val address: String,
    val body: String,
    val date: Long,
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
