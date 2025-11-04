package com.finance.backend.exception

import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.dao.DataAccessException
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = KotlinLogging.logger {}

    // Обработка кастомных исключений SMS
    @ExceptionHandler(EmptySmsException::class)
    fun handleEmptySmsException(e: EmptySmsException): ResponseEntity<ErrorResponse> {
        logger.warn { "⚠️ ${e.message}" }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(
                code = "EMPTY_SMS",
                message = e.message ?: "Текст SMS не может быть пустым",
                timestamp = LocalDateTime.now()
            ))
    }

    @ExceptionHandler(InvalidUserIdException::class)
    fun handleInvalidUserIdException(e: InvalidUserIdException): ResponseEntity<ErrorResponse> {
        logger.warn { "⚠️ ${e.message}" }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(
                code = "INVALID_USER_ID",
                message = e.message ?: "Некорректный ID пользователя",
                timestamp = LocalDateTime.now()
            ))
    }

    @ExceptionHandler(SmsProcessingException::class)
    fun handleSmsProcessingException(e: SmsProcessingException): ResponseEntity<ErrorResponse> {
        logger.warn { "⚠️ ${e.message}" }

        val errorCode = when (e) {
            is EmptySmsException -> "EMPTY_SMS"
            is InvalidUserIdException -> "INVALID_USER_ID"
            is AmountExtractionException -> "AMOUNT_EXTRACTION_ERROR"
            is MerchantExtractionException -> "MERCHANT_EXTRACTION_ERROR"
            else -> "SMS_PROCESSING_ERROR"
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(
                code = errorCode,
                message = e.message ?: "Ошибка обработки SMS",
                timestamp = LocalDateTime.now()
            ))
    }

    // Обработка исключений валидации Spring
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(e: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errorMessage = e.bindingResult.fieldErrors.joinToString(", ") { error ->
            "${error.field}: ${error.defaultMessage ?: "недопустимое значение"}"
        }
        logger.warn { "⚠️ Ошибка валидации: $errorMessage" }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(
                code = "VALIDATION_ERROR",
                message = "Ошибка валидации: $errorMessage",
                timestamp = LocalDateTime.now()
            ))
    }

    // Обработка ошибок базы данных
    @ExceptionHandler(DataAccessException::class)
    fun handleDataAccessException(e: DataAccessException): ResponseEntity<ErrorResponse> {
        logger.error(e) { "🚨 Ошибка базы данных: ${e.message}" }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(
                code = "DATABASE_ERROR",
                message = "Ошибка работы с базой данных",
                timestamp = LocalDateTime.now()
            ))
    }

    // Обработка всех остальных исключений
    @ExceptionHandler(Exception::class)
    fun handleGenericException(e: Exception): ResponseEntity<ErrorResponse> {
        logger.error(e) { "🚨 Непредвиденная ошибка: ${e.message}" }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(
                code = "INTERNAL_ERROR",
                message = "Внутренняя ошибка сервера",
                timestamp = LocalDateTime.now()
            ))
    }
}

data class ErrorResponse(
    val code: String,
    val message: String,
    val timestamp: LocalDateTime
)