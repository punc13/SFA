package com.finance.shared.models

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import kotlinx.serialization.Serializable

@Serializable
data class SmsParseRequest(
    @field:NotBlank
    val smsText: String,

    @field:Min(1)
    val userId: Long
)