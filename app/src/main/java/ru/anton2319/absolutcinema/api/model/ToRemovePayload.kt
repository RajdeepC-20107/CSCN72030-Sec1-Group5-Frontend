package ru.anton2319.absolutcinema.api.model

import ru.anton2319.absolutcinema.api.model.dto.AirConditionerStateDto
import ru.anton2319.absolutcinema.api.model.dto.DeviceStateDto
import ru.anton2319.absolutcinema.api.model.dto.HelloDeviceStateDto
import ru.anton2319.absolutcinema.api.model.dto.LightsStateDto
import ru.anton2319.absolutcinema.api.model.dto.MotionSensorStateDto
import ru.anton2319.absolutcinema.api.model.dto.ProjectorStateDto
import ru.anton2319.absolutcinema.api.model.dto.StereoSpeakerStateDto
import ru.anton2319.absolutcinema.api.model.dto.UnknownDeviceStateDto
import ru.anton2319.absolutcinema.api.model.remove.RemoveAirConditionerPayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveDevicePayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveHelloDevicePayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveLightsPayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveMotionSensorPayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveProjectorPayload
import ru.anton2319.absolutcinema.api.model.remove.RemoveStereoSpeakerPayload

fun DeviceStateDto.toRemovePayload(): RemoveDevicePayload? = when (this) {
    is HelloDeviceStateDto -> RemoveHelloDevicePayload(guid)
    is LightsStateDto -> RemoveLightsPayload(guid)
    is StereoSpeakerStateDto -> RemoveStereoSpeakerPayload(guid)
    is ProjectorStateDto -> RemoveProjectorPayload(guid)
    is AirConditionerStateDto -> RemoveAirConditionerPayload(guid)
    is MotionSensorStateDto -> RemoveMotionSensorPayload(guid)
    is UnknownDeviceStateDto -> null
}
