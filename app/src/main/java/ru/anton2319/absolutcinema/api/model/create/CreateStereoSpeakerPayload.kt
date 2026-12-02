package ru.anton2319.absolutcinema.api.model.create

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.anton2319.absolutcinema.api.model.create.CreateDevicePayload

@Serializable
@SerialName("stereoSpeaker")
data class CreateStereoSpeakerPayload(
    val position: String? = null,
    val maxVolume: Int? = null
) : CreateDevicePayload()
