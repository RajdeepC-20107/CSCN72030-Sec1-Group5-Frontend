package ru.anton2319.absolutcinema.api.model.remove

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.remove.RemoveDevicePayload

@Serializable
@SerialName("motionSensor")
data class RemoveMotionSensorPayload(override val guid: String) : RemoveDevicePayload()
