package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class RenameDevicePayload(val guid: String, val name: String)
