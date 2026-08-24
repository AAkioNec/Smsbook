package com.example.smsbook

import android.app.Application
import com.example.smsbook.data.db.AppDatabase
import com.example.smsbook.data.repo.SyncStateRepository
import com.example.smsbook.data.repo.TransactionRepository
import com.example.smsbook.parser.BankRules
import com.example.smsbook.parser.RuleLoader
import com.example.smsbook.parser.SmsParser
import com.example.smsbook.sync.SyncManager

/** 应用入口，手工装配依赖（不用依赖注入框架，保持简单）。 */
class SmsBookApp : Application() {

    lateinit var database: AppDatabase
        private set
    lateinit var transactionRepository: TransactionRepository
        private set
    lateinit var syncStateRepository: SyncStateRepository
        private set
    lateinit var syncManager: SyncManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.build(this)
        transactionRepository = TransactionRepository(database.transactionDao())
        syncStateRepository = SyncStateRepository(database.syncStateDao())

        val rules = runCatching { RuleLoader.load(this) }.getOrDefault(BankRules(emptyList()))
        syncManager = SyncManager(this, database, SmsParser(rules))
    }
}
