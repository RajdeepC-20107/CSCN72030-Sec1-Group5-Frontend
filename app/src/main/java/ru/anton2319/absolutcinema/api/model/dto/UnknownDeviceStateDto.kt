package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("unknown")
data class UnknownDeviceStateDto(
    override val guid: String,
    override val name: String
) : DeviceStateDto()
