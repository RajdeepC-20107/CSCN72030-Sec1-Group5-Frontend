package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.Serializable

@Serializable
sealed class DeviceStateDto {
    abstract val guid: String
    abstract val name: String
}
