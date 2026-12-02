package ru.anton2319.absolutcinema.api

import ru.anton2319.absolutcinema.api.model.dto.*
import ru.anton2319.absolutcinema.model.*

/** Maps Hub DTOs into existing presentation models without changing the screens. */
// TODO: unify models between the API and the app
fun DeviceStateDto.mapDevice(pinned: Boolean = false): Device {
    val kind = when (this) {
        is LightsStateDto -> DeviceKind.Light
        is StereoSpeakerStateDto -> DeviceKind.Speaker
        is AirConditionerStateDto -> DeviceKind.Climate
        is ProjectorStateDto -> DeviceKind.Projector
        is MotionSensorStateDto -> DeviceKind.Motion
        is HelloDeviceStateDto -> DeviceKind.HelloDevice
        else -> DeviceKind.Other
    }
    val summary = when (this) {
        is LightsStateDto -> "${brightness.toInt()}% brightness"
        is StereoSpeakerStateDto -> "${volume.toInt()}% volume"
        is AirConditionerStateDto -> "${targetTemperature.toInt()}°C"
        is ProjectorStateDto -> if (powerOn) "${brightness.toInt()}% brightness" else "Off"
        is MotionSensorStateDto -> "${occupiedSeats.size} occupied seats"
        is HelloDeviceStateDto -> message
        else -> "Connected"
    }
    val on = when (this) {
        is LightsStateDto -> brightness > 0
        is StereoSpeakerStateDto -> volume > 0
        is AirConditionerStateDto -> true
        is ProjectorStateDto -> powerOn
        is MotionSensorStateDto -> occupiedSeats.isNotEmpty()
        else -> true
    }
    return Device(guid, name, kind, summary, on, pinned)
}

fun List<DeviceStateDto>.mapDeviceList(): DeviceListUiState {
    val devices = mapIndexed { index, dto -> dto.mapDevice(pinned = index < 3) }
    val sections = devices.groupBy { device ->
        when (device.kind) {
            DeviceKind.Light -> "Lights"
            DeviceKind.Projector -> "Projectors"
            DeviceKind.Speaker -> "Speakers"
            DeviceKind.Climate -> "Climate"
            DeviceKind.Motion -> "Motion sensors"
            DeviceKind.HelloDevice, DeviceKind.Other, DeviceKind.PopcornMachine -> "Other devices"
        }
    }.map { (title, rows) -> DeviceSection(title, rows) }
    return DeviceListUiState(sections)
}

fun DeviceStateDto.getUiState(): DeviceDetailUiState {
    val device = mapDevice()
    val controls = when (this) {
        is LightsStateDto -> listOf(DeviceControl.Stepper("Brightness", "${brightness.toInt()}%"))
        is StereoSpeakerStateDto -> listOf(
            DeviceControl.Stepper("Volume", "${volume.toInt()}%"),
            DeviceControl.Readout("Balance", balance.toString())
        )
        is AirConditionerStateDto -> listOf(DeviceControl.Stepper("Target", "${targetTemperature.toInt()}°C"))
        is ProjectorStateDto -> listOf(DeviceControl.Stepper("Brightness", "${brightness.toInt()}%"))
        is MotionSensorStateDto -> listOf(DeviceControl.Readout("Occupied seats", occupiedSeats.size.toString()))
        is HelloDeviceStateDto -> listOf(DeviceControl.Readout("Message", message))
        else -> emptyList()
    }
    return DeviceDetailUiState(device, controls)
}
