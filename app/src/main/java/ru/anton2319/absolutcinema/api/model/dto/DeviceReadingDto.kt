package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceReadingDto(
    val timestamp: String,
    val value: Double,
    val unit: String,
    val status: String,
    val detail: String? = null
)
