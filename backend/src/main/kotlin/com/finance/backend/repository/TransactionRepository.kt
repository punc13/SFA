package com.finance.backend.repository

import com.finance.backend.entity.TransactionEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface TransactionRepository : JpaRepository<TransactionEntity, Long> {
    fun findByUserId(userId: Long): List<TransactionEntity>
    fun findByUserIdOrderByTransactionDateDesc(userId: Long): List<TransactionEntity>

    @Query("SELECT COALESCE(SUM(ABS(t.amount)), 0) FROM TransactionEntity t WHERE t.userId = :userId AND t.transactionType = com.finance.backend.enums.TransactionType.EXPENSE")
    fun sumSpendingByUserId(@Param("userId") userId: Long): Double

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM TransactionEntity t WHERE t.userId = :userId AND t.transactionType = com.finance.backend.enums.TransactionType.INCOME")  
    fun sumIncomeByUserId(@Param("userId") userId: Long): Double

    @Query("SELECT t.category, SUM(ABS(t.amount)) FROM TransactionEntity t WHERE t.userId = :userId AND t.transactionType = com.finance.backend.enums.TransactionType.EXPENSE GROUP BY t.category")
    fun sumSpendingByCategory(@Param("userId") userId: Long): List<Array<Any>>

    // Дополнительный метод для отладки - посмотрим все транзакции
    @Query("SELECT t FROM TransactionEntity t WHERE t.userId = :userId")
    fun findAllByUserId(@Param("userId") userId: Long): List<TransactionEntity>
    
    @Query("SELECT t FROM TransactionEntity t WHERE t.userId = :userId ORDER BY t.transactionDate DESC LIMIT 5")
    fun findRecentTransactions(@Param("userId") userId: Long): List<TransactionEntity>
}