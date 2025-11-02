package com.finance.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Long? = null,
    val name: String,
    val color: String,
    val keywords: List<String> = emptyList()
)