package ru.anton2319.absolutcinema.api.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceSnapshotDto(
    val version: Int,
    val devices: List<DeviceStateDto>
)
