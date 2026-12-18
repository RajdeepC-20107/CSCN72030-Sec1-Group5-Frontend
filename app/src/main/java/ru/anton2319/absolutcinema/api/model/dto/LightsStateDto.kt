package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceReadingDto
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("lights")
data class LightsStateDto(
    override val guid: String,
    override val name: String,
    val isDimmed: Boolean,
    val minimumBrightness: Int,
    val maximumBrightness: Int,
    val red: Int,
    val green: Int,
    val blue: Int,
    val brightness: Double,
    val targetBrightness: Double,
    val status: String,
    val lastReading: DeviceReadingDto? = null
) : DeviceStateDto()
