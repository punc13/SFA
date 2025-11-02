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

    @PostMapping("/parse-sms")
    fun parseSms(@RequestBody request: SmsParseRequest): Transaction {
        val amount = extractAmount(request.smsText)
        val merchant = extractMerchant(request.smsText)
        val category = predictCategory(request.smsText)

        // Создаем транзакцию
        val transaction = Transaction(
            amount = amount,
            currency = "RUB",
            category = category,
            merchant = merchant,
            date = Instant.now().toString(),
            sourceText = request.smsText,
            userId = request.userId
        )

        // Сохраняем в базу данных
        val savedEntity = transactionRepository.save(TransactionEntity.fromModel(transaction))

        return savedEntity.toModel()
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

    private fun extractAmount(text: String): Double {
        val regex = """(\d+[.,]\d{2})""".toRegex()
        val match = regex.find(text)
        return match?.value?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
    }

    private fun extractMerchant(text: String): String {
        val patterns = listOf(
            """в\s+([А-Яа-яA-Za-z0-9\sё]+)""".toRegex(),
            """у\s+([А-Яа-яA-Za-z0-9\sё]+)""".toRegex(),
            """из\s+([А-Яа-яA-Za-z0-9\sё]+)""".toRegex(),
            """([А-Яа-яA-Za-z0-9\sё]+)\s+\d""".toRegex()
        )

        patterns.forEach { pattern ->
            val match = pattern.find(text)
            if (match != null) {
                val merchant = match.groupValues[1].trim()
                // Убираем цифры и лишние слова
                return merchant.replace(Regex("\\d+.*"), "").trim()
            }
        }

        return "Неизвестный магазин"
    }


    private fun predictCategory(text: String): String {
        val lowerText = text.lowercase()

        val categoryPatterns = mapOf(
            "Продукты" to listOf(
                "пят",
                "магнит",
                "перекрест",
                "ашан",
                "лента",
                "метро",
                "спар",
                "продукт",
                "супермаркет",
                "маркет"
            ),
            "Транспорт" to listOf("такс", "бензин", "заправк", "автобус", "транспорт", "метро", "яндекс"),
            "Еда вне дома" to listOf("кафе", "ресторан", "кофе", "столов", "макдональдс", "бургер", "шаурм", "пицц"),
            "Здоровье" to listOf("аптек", "лекарств", "медицин", "врач", "больниц"),
            "Развлечения" to listOf("кино", "театр", "концерт", "развлечен", "клуб")
        )

        categoryPatterns.forEach { (category, keywords) ->
            if (keywords.any { keyword ->
                    lowerText.contains(keyword, ignoreCase = true)
                }) {
                return category
            }
        }

        return "Другое"
    }
}
