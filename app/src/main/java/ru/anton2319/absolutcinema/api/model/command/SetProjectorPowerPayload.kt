package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetProjectorPowerPayload(val projectors: List<String>, val powerOn: Boolean)
