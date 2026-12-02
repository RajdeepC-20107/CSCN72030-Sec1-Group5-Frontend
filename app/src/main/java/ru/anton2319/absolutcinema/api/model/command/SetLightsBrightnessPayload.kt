package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetLightsBrightnessPayload(
    val lights: List<String>,
    val targetBrightness: Int
)
