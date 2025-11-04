package com.finance.backend.exception

open class SmsProcessingException(message: String) : RuntimeException(message)

class EmptySmsException : SmsProcessingException("Текст SMS не может быть пустым")
class InvalidUserIdException(userId: Long) : SmsProcessingException("Некорректный ID пользователя: $userId")
class AmountExtractionException(details: String) : SmsProcessingException("Не удалось извлечь сумму: $details")
class MerchantExtractionException(details: String) : SmsProcessingException("Не удалось определить магазин: $details")