package com.finance.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class SmsParseRequest(
    val smsText: String,
    val userId: Long
)