package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetProjectorBrightnessPayload(val projectors: List<String>, val targetBrightness: Int)
