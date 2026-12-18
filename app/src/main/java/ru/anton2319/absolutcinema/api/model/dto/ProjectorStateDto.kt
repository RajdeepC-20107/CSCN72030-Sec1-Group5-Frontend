package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceReadingDto
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("projector")
data class ProjectorStateDto(
    override val guid: String,
    override val name: String,
    val powerOn: Boolean,
    val brightness: Double,
    val targetBrightness: Double,
    val focus: Double,
    val keystoneHorizontal: Double,
    val keystoneVertical: Double,
    val status: String,
    val lastReading: DeviceReadingDto? = null
) : DeviceStateDto()
