package com.finance.backend.service

import com.finance.backend.entity.TransactionEntity
import com.finance.backend.exception.AmountExtractionException
import com.finance.backend.exception.EmptySmsException
import com.finance.backend.exception.InvalidUserIdException
import com.finance.backend.exception.MerchantExtractionException
import com.finance.backend.enums.TransactionType
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class SmsParsingService {

    private val logger = KotlinLogging.logger {}

    fun parseSms(smsText: String, userId: Long): TransactionEntity {
        logger.info { "🔄 Начало парсинга SMS для пользователя $userId" }

        validateInput(smsText, userId)

        val amount = extractAmount(smsText)
        val merchant = extractMerchant(smsText)
        val category = predictCategory(smsText)
        val transactionType = TransactionType.EXPENSE

        logger.debug { "🔍 Результаты парсинга: сумма=$amount, мерчант=$merchant, категория=$category" }

        return TransactionEntity(
            amount = amount,
            currency = "RUB",
            category = category,
            merchant = merchant,
            transactionDate = Instant.now(),
            sourceText = smsText,
            userId = userId,
            transactionType = transactionType
        )
    }

    private fun validateInput(smsText: String, userId: Long) {
        if (smsText.isBlank()) throw EmptySmsException()
        if (userId <= 0) throw InvalidUserIdException(userId)
    }

    private fun extractAmount(text: String): Double {
        val regex = """(\d+[.,]\d{2})""".toRegex()
        val match = regex.find(text)
        val amount = match?.value?.replace(",", ".")?.toDoubleOrNull() ?: 0.0

        if (amount <= 0) {
            throw AmountExtractionException("Не удалось извлечь сумму из SMS")
        }

        return amount
    }

    private fun extractMerchant(text: String): String {
        val patterns = listOf(
            """(?:в|у|из|с)\s+([А-Яа-яA-Za-z0-9\sё\-]+?(?=\s+(?:успеш|соверш|отказ|счет|карт|сумм|баланс|\d|$)))""".toRegex(),
            """([А-Яа-яA-Za-z0-9\sё\-]+)\s+(?:покупк|оплат|заказ)""".toRegex(),
            """(?:покупк|оплат)[а-я]*\s+в\s+([А-Яа-яA-Za-z0-9\sё\-]+)""".toRegex()
        )

        // Поиск известных брендов
        val knownMerchants = mapOf(
            "пят" to "Пятерочка", "магнит" to "Магнит", "перекрест" to "Перекресток",
            "ашан" to "Ашан", "лента" to "Лента", "мкд" to "Макдональдс",
            "kfc" to "KFC", "бк" to "Бургер Кинг"
        )

        knownMerchants.forEach { (keyword, merchant) ->
            if (text.lowercase().contains(keyword)) return merchant
        }

        // Поиск по регулярным выражениям
        patterns.forEach { pattern ->
            val match = pattern.find(text)
            if (match != null) {
                val extractedMerchant = match.groupValues[1].trim()
                    .replace(Regex("\\d+.*"), "")
                    .trim()
                    .takeIf { it.length > 2 }

                if (!extractedMerchant.isNullOrBlank()) return extractedMerchant
            }
        }

        throw MerchantExtractionException("Не удалось определить магазин")
    }

    private fun predictCategory(text: String): String {
        val lowerText = text.lowercase()

        val categoryPatterns = mapOf(
            "Продукты" to listOf("пят", "магнит", "перекрест", "ашан", "лента", "метро", "спар"),
            "Транспорт" to listOf("такс", "бензин", "заправк", "автобус", "транспорт", "метро", "яндекс"),
            "Еда вне дома" to listOf("кафе", "ресторан", "кофе", "столов", "макдональдс", "бургер", "шаурм"),
            "Здоровье" to listOf("аптек", "лекарств", "медицин", "врач", "больниц"),
            "Развлечения" to listOf("кино", "театр", "концерт", "развлечен", "клуб")
        )

        categoryPatterns.forEach { (category, keywords) ->
            if (keywords.any { keyword -> lowerText.contains(keyword) }) return category
        }

        return "Другое"
    }
}