package com.finance.backend.service

import org.springframework.stereotype.Service
import com.finance.backend.repository.TransactionRepository
import com.finance.shared.models.DashboardData
import com.finance.shared.models.MonthlyStat
import kotlin.math.absoluteValue

@Service
class AnalyticsService(
    private val transactionRepository: TransactionRepository
) {
    
fun getDashboardData(userId: Long): DashboardData {
    // ДОПОЛНИТЕЛЬНАЯ ПРОВЕРКА: посмотрим все транзакции пользователя
    val allTransactions = transactionRepository.findAllByUserId(userId)
    println("🔍 DEBUG All transactions for user $userId:")
    allTransactions.forEach { transaction ->
        println("   Transaction: id=${transaction.id}, type=${transaction.transactionType}, category=${transaction.category}, amount=${transaction.amount}")
    }
    
    val totalSpent = transactionRepository.sumSpendingByUserId(userId)
    val totalIncome = transactionRepository.sumIncomeByUserId(userId)
    
    println("🔍 DEBUG: totalSpent=$totalSpent, totalIncome=$totalIncome")
    
    val spendingByCategory = getSpendingByCategory(userId)
    val recentTransactions = transactionRepository.findRecentTransactions(userId)
    val monthlyTrend = getMonthlyTrend(userId)
    
    return DashboardData(
        totalSpent = totalSpent,
        totalIncome = totalIncome,
        spendingByCategory = spendingByCategory,
        recentTransactions = recentTransactions.map { it.toModel() },
        monthlyTrend = monthlyTrend
    )
}

private fun getSpendingByCategory(userId: Long): Map<String, Double> {
    val result = transactionRepository.sumSpendingByCategory(userId)
    
    // ДЕТАЛЬНОЕ ЛОГИРОВАНИЕ ДЛЯ ОТЛАДКИ
    println("🔍 DEBUG getSpendingByCategory:")
    println("   UserId: $userId")
    println("   Raw result from DB: $result")
    
    result.forEachIndexed { index, array ->
        println("   Result $index: category='${array[0]}', amount=${array[1]}")
    }
    
    val spendingMap = result.associate { it[0] as String to (it[1] as Double) }
    println("   Final spending map: $spendingMap")
    
    return spendingMap
}
    
    private fun getMonthlyTrend(userId: Long): List<MonthlyStat> {
        // Пока заглушка - потом реализуем
        return listOf(
            MonthlyStat("2024-01", 15000.0, 50000.0),
            MonthlyStat("2024-02", 18000.0, 52000.0)
        )
    }
}