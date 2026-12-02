package ru.anton2319.absolutcinema.api.model

import ru.anton2319.absolutcinema.api.ApiJson
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto
import kotlinx.serialization.json.JsonElement

fun ApiResponse<JsonElement>.deviceOrNull(): DeviceStateDto? =
    data?.let {
        runCatching { ApiJson.decodeFromJsonElement(DeviceStateDto.serializer(), it) }.getOrNull()
    }
