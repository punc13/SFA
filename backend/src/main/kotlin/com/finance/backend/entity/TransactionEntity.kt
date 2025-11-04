package com.finance.backend.entity

import com.finance.shared.models.Transaction
import com.finance.backend.enums.TransactionType
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "transaction_entity")
class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val amount: Double,

    @Column(nullable = false, length = 3)
    val currency: String,

    @Column(nullable = false)
    val category: String,

    @Column(nullable = false)
    val merchant: String,

    @Column(nullable = false)
    val transactionDate: Instant,

    @Column(columnDefinition = "TEXT")
    val sourceText: String,

    @Column(nullable = false)
    val userId: Long,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val transactionType: TransactionType

) {
    fun toModel(): Transaction = Transaction(
        id = id,
        amount = amount,
        currency = currency,
        category = category,
        merchant = merchant,
        date = transactionDate.toString(),
        sourceText = sourceText,
        userId = userId,
        transactionType = transactionType
    )

    companion object {
        fun fromModel(transaction: Transaction): TransactionEntity = TransactionEntity(
            amount = transaction.amount,
            currency = transaction.currency,
            category = transaction.category,
            merchant = transaction.merchant,
            transactionDate = Instant.parse(transaction.date),
            sourceText = transaction.sourceText,
            userId = transaction.userId,
            transactionType = transaction.transactionType
        )
    }
}