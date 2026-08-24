package com.example.smsbook.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.smsbook.data.entity.SyncStateEntity
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.data.entity.UnparsedSmsEntity

@Database(
    entities = [TransactionEntity::class, UnparsedSmsEntity::class, SyncStateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun unparsedSmsDao(): UnparsedSmsDao
    abstract fun syncStateDao(): SyncStateDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "smsbook.db")
                .build()
    }
}
