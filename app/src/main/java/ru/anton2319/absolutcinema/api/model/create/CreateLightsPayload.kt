package ru.anton2319.absolutcinema.api.model.create

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.create.CreateDevicePayload

@Serializable
@SerialName("lights")
data class CreateLightsPayload(
    val minimumBrightness: Int? = null,
    val maximumBrightness: Int? = null,
    val red: Int? = null,
    val green: Int? = null,
    val blue: Int? = null
) : CreateDevicePayload()
