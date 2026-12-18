package ru.anton2319.absolutcinema.api.model.command

import kotlinx.serialization.Serializable

@Serializable
data class SetSpeakerMaxVolumePayload(val speakers: List<String>, val maxVolume: Int)
