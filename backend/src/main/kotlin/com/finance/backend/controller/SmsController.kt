package com.finance.backend.controller

import com.finance.backend.service.SmsParsingService
import com.finance.backend.repository.TransactionRepository
import com.finance.shared.models.SmsParseRequest
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/sms")
class SmsController(
    private val smsParsingService: SmsParsingService,
    private val transactionRepository: TransactionRepository
) {

    private val logger = KotlinLogging.logger {}

    @PostMapping("/parse-sms")
    fun parseSms(@RequestBody request: SmsParseRequest): ResponseEntity<Any> {
        logger.info { "🔄 Обработка запроса парсинга SMS для пользователя ${request.userId}" }

        val entity = smsParsingService.parseSms(request.smsText, request.userId)
        val savedEntity = transactionRepository.save(entity)

        logger.info { "✅ Успешно создана транзакция ID: ${savedEntity.id} для пользователя ${request.userId}" }

        return ResponseEntity.ok(savedEntity.toModel())
    }
}