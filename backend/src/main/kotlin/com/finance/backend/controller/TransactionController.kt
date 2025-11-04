package com.finance.backend.controller

import com.finance.backend.entity.TransactionEntity
import com.finance.backend.repository.TransactionRepository
import com.finance.shared.models.SmsParseRequest
import com.finance.shared.models.Transaction
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/transactions")
class TransactionController(
    private val transactionRepository: TransactionRepository
) {

    @GetMapping("/test")
    fun test(): String {
        return "Transactions API is working! ✅"
    }

    @GetMapping
    fun getTransactions(@RequestParam userId: Long): List<Transaction> {
        // Получаем транзакции из базы данных
        return transactionRepository.findByUserIdOrderByTransactionDateDesc(userId)
            .map { it.toModel() }
    }

    @GetMapping("/{id}")
    fun getTransaction(@PathVariable id: Long): Transaction? {
        return transactionRepository.findById(id)
            .map { it.toModel() }
            .orElse(null)
    }
}
