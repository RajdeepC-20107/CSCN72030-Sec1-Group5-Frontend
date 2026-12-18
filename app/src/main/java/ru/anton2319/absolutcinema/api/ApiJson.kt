package ru.anton2319.absolutcinema.api

import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto
import ru.anton2319.absolutcinema.api.model.dto.UnknownDeviceStateDto
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

@OptIn(ExperimentalSerializationApi::class)
val ApiJson = Json {
    classDiscriminator = "\$type"
    ignoreUnknownKeys = true
    explicitNulls = false
    serializersModule = SerializersModule {
        polymorphicDefaultDeserializer(DeviceStateDto::class) { UnknownDeviceStateDto.serializer() }
    }
}
