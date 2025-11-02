package com.finance.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val id: Long? = null,
    val amount: Double,
    val currency: String,
    val category: String,
    val merchant: String,
    val date: String,
    val sourceText: String,
    val userId: Long
)