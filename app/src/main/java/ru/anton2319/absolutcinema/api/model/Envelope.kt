package ru.anton2319.absolutcinema.api.model

import kotlinx.serialization.Serializable

@Serializable
data class Envelope<P>(
    val requestId: String,
    val payload: P? = null
)
