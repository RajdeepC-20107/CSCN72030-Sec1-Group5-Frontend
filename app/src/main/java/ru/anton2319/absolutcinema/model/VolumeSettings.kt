package ru.anton2319.absolutcinema.model

/**
 * The speaker volume and the highest it may ever go (US-4, FR-006).
 * Both are percentages from 0 to 100.
 */
data class VolumeSettings(
    val maxVolume: Int = VolumeSettings.LIMIT,
    val volume: Int = VolumeSettings.DEFAULT_VOLUME,
) {
    companion object {
        const val LIMIT = 100
        const val DEFAULT_VOLUME = 55

        /** How far the volume moves with one tap of + or -. */
        const val STEP = 5
    }
}

/** True when the volume has reached the maximum, so a louder request is held there. */
val VolumeSettings.atMaximum: Boolean get() = volume >= maxVolume

/**
 * Sets the maximum. A volume that is louder than the new maximum is turned
 * down to it straight away.
 */
fun VolumeSettings.withMaxVolume(value: Int): VolumeSettings {
    val max = value.coerceIn(0, VolumeSettings.LIMIT)
    return copy(maxVolume = max, volume = volume.coerceAtMost(max))
}

/** Sets the volume, held between 0 and the maximum. */
fun VolumeSettings.withVolume(value: Int): VolumeSettings =
    copy(volume = value.coerceIn(0, maxVolume))

/** Moves the volume by [delta] steps, held between 0 and the maximum. */
fun VolumeSettings.stepVolume(delta: Int): VolumeSettings =
    withVolume(volume + delta * VolumeSettings.STEP)
