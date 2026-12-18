package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("airConditioner")
data class AirConditionerStateDto(
    override val guid: String,
    override val name: String,
    val temperature: Double,
    val targetTemperature: Double,
    val mode: String,
    val status: String,
    val lastReading: DeviceReadingDto? = null
) : DeviceStateDto()
