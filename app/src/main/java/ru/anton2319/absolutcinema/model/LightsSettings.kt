package ru.anton2319.absolutcinema.model

/**
 * The room lights and the show (US-9, FR-008). The level is a percentage
 * from 0 to 100. The same rules run on the Hub: the lights dim when the show
 * starts and rise when someone moves while it plays. A level set by hand
 * holds until the next of those events.
 */
data class LightsSettings(
    val level: Int = LightsSettings.FULL,
    val showPlaying: Boolean = false,
) {
    companion object {
        const val FULL = 100

        /** The level the lights dim to when the show starts. */
        const val DIM_LEVEL = 15

        /** The level the lights rise to when someone moves during the show. */
        const val MOTION_LEVEL = 60
    }
}

/** Sets the level by hand, held between 0 and 100. */
fun LightsSettings.withLevel(value: Int): LightsSettings =
    copy(level = value.coerceIn(0, LightsSettings.FULL))

/**
 * Starts or ends the show. Starting dims the lights to 15%, but a light that
 * is already dimmer stays as it is. Starting a show that is playing does nothing.
 */
fun LightsSettings.withShowPlaying(playing: Boolean): LightsSettings = when {
    playing == showPlaying -> this
    playing -> copy(showPlaying = true, level = minOf(level, LightsSettings.DIM_LEVEL))
    else -> copy(showPlaying = false)
}

/**
 * Someone moved in the room. While the show plays the lights rise to 60%,
 * but lights that are already brighter stay as they are. With no show
 * playing nothing changes.
 */
fun LightsSettings.withMovement(): LightsSettings =
    if (showPlaying) copy(level = maxOf(level, LightsSettings.MOTION_LEVEL)) else this
