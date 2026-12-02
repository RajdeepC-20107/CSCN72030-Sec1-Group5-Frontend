package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetLightsRgbPayload(
    val lights: List<String>,
    val red: Int? = null,
    val green: Int? = null,
    val blue: Int? = null
)
