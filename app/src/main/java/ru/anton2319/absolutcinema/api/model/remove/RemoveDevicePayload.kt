package ru.anton2319.absolutcinema.api.model.remove

import kotlinx.serialization.Serializable

@Serializable
sealed class RemoveDevicePayload {
    abstract val guid: String
}
