package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceReadingDto
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("stereoSpeaker")
data class StereoSpeakerStateDto(
    override val guid: String,
    override val name: String,
    val position: String,
    val volume: Double,
    val maxVolume: Double,
    val balance: Double,
    val equalizationBands: List<Double>,
    val status: String,
    val lastReading: DeviceReadingDto? = null
) : DeviceStateDto()
