package ru.anton2319.absolutcinema.api.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val requestId: String,
    val success: Boolean,
    val data: T? = null,
    val error: String? = null
)
