package ru.anton2319.absolutcinema.model

/**
 * The projector and the room temperature (SCRUM-13, SCRUM-15).
 * Brightness is a percentage from 0 to 100. The target temperature is in
 * degrees Celsius, from 16 to 30, the same limits the Hub applies.
 */
data class RoomControls(
    val projectorOn: Boolean = false,
    val brightness: Int = RoomControls.DEFAULT_BRIGHTNESS,
    val targetTemperature: Int = RoomControls.DEFAULT_TARGET,
) {
    companion object {
        const val MAX_BRIGHTNESS = 100
        const val DEFAULT_BRIGHTNESS = 80
        const val MIN_TARGET = 16
        const val MAX_TARGET = 30
        const val DEFAULT_TARGET = 21
    }
}

/** Turns the projector on or off. The brightness is kept for next time. */
fun RoomControls.withProjectorOn(on: Boolean): RoomControls = copy(projectorOn = on)

/**
 * Sets the brightness, held between 0 and 100. Like the Hub, it does nothing
 * while the projector is off.
 */
fun RoomControls.withBrightness(value: Int): RoomControls =
    if (projectorOn) copy(brightness = value.coerceIn(0, RoomControls.MAX_BRIGHTNESS)) else this

/** Sets the target temperature, held between 16 and 30 degrees. */
fun RoomControls.withTargetTemperature(value: Int): RoomControls =
    copy(targetTemperature = value.coerceIn(RoomControls.MIN_TARGET, RoomControls.MAX_TARGET))

/** Moves the target temperature by [delta] degrees, held between 16 and 30. */
fun RoomControls.stepTargetTemperature(delta: Int): RoomControls =
    withTargetTemperature(targetTemperature + delta)

/** True when a further step in [delta]'s direction would go past the limit. */
fun RoomControls.atTemperatureLimit(delta: Int): Boolean =
    if (delta > 0) targetTemperature >= RoomControls.MAX_TARGET else targetTemperature <= RoomControls.MIN_TARGET
