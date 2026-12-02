package ru.anton2319.absolutcinema.api.model.create

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.create.CreateDevicePayload

@Serializable
@SerialName("helloDevice")
data class CreateHelloDevicePayload(val message: String? = null) : CreateDevicePayload()
