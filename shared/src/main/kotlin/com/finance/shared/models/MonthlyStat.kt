package com.finance.shared.models

data class MonthlyStat(
    val month: String,
    val totalSpent: Double,
    val totalIncome: Double
)