package ru.anton2319.absolutcinema.api.model.remove

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.remove.RemoveDevicePayload

@Serializable
@SerialName("projector")
data class RemoveProjectorPayload(override val guid: String) : RemoveDevicePayload()
