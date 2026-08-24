package com.example.smsbook.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsbook.SmsBookApp
import com.example.smsbook.data.entity.TransactionEntity
import com.example.smsbook.data.entity.UnparsedSmsEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReviewViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as SmsBookApp).database
    private val unparsedDao = db.unparsedSmsDao()
    private val transactionDao = db.transactionDao()

    val unparsed: StateFlow<List<UnparsedSmsEntity>> = unparsedDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun dismiss(id: Long) {
        viewModelScope.launch { unparsedDao.delete(id) }
    }

    fun confirm(
        entity: UnparsedSmsEntity,
        amountCents: Long,
        direction: String,
        merchant: String,
        remark: String,
        occurredAt: Long,
        bankName: String,
        cardTail: String
    ) {
        viewModelScope.launch {
            val t = TransactionEntity(
                fingerprint = entity.fingerprint,
                bankName = bankName,
                cardTail = cardTail,
                amountCents = amountCents,
                direction = direction,
                merchant = merchant,
                method = entity.body,
                remark = remark,
                occurredAt = occurredAt,
                balanceCents = null,
                smsBody = entity.body,
                smsAddress = entity.address
            )
            transactionDao.insert(t)
            unparsedDao.delete(entity.id)
        }
    }
}
