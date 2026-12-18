package ru.anton2319.absolutcinema.api.model.create

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("airConditioner")
data class CreateAirConditionerPayload(val targetTemperature: Int? = null) : CreateDevicePayload()
