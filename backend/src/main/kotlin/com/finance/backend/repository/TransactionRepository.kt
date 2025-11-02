package com.finance.backend.repository

import com.finance.backend.entity.TransactionEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TransactionRepository : JpaRepository<TransactionEntity, Long> {
    fun findByUserId(userId: Long): List<TransactionEntity>
    fun findByUserIdOrderByTransactionDateDesc(userId: Long): List<TransactionEntity>
}