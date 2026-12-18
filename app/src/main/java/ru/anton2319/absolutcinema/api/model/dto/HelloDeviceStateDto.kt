package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto

@Serializable
@SerialName("helloDevice")
data class HelloDeviceStateDto(
    override val guid: String,
    override val name: String,
    val message: String
) : DeviceStateDto()
