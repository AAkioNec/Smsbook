package com.example.smsbook.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 键值对状态表，存同步水位线等。 */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val key: String,
    val value: String
)
