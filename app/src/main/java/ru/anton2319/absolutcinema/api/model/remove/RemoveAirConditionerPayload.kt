package ru.anton2319.absolutcinema.api.model.remove

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("airConditioner")
data class RemoveAirConditionerPayload(override val guid: String) : RemoveDevicePayload()
