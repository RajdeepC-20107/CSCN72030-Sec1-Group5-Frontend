package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceReadingDto
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("motionSensor")
data class MotionSensorStateDto(
    override val guid: String,
    override val name: String,
    val occupiedSeats: List<Int>,
    val status: String,
    val lastReading: DeviceReadingDto? = null
) : DeviceStateDto()
