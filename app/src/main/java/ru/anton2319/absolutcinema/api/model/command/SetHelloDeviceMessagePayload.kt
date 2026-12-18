package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetHelloDeviceMessagePayload(val messages: Map<String, String>)
