package com.finance.shared.models

import kotlinx.serialization.Serializable
import com.finance.backend.enums.TransactionType

@Serializable
data class Transaction(
    val id: Long? = null,
    val amount: Double,
    val currency: String,
    val category: String,
    val merchant: String,
    val date: String,
    val sourceText: String,
    val userId: Long,
    val transactionType: TransactionType
)