package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetAirConditionerTargetPayload(
    val airConditioners: List<String>,
    val targetTemperature: Int
)
