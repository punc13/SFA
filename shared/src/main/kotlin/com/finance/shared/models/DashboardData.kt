package com.finance.shared.models

import com.finance.shared.models.MonthlyStat

data class DashboardData(
    val totalSpent: Double,
    val totalIncome: Double,
    val spendingByCategory: Map<String, Double>,
    val recentTransactions: List<Transaction>,
    val monthlyTrend: List<MonthlyStat>
)