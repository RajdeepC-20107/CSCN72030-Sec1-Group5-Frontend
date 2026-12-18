package ru.anton2319.absolutcinema.model

/**
 * The room lights and the show (US-9, FR-008). The level is a percentage
 * from 0 to 100. The same rules run on the Hub: the lights dim when the show
 * starts and rise when someone moves while it plays. A level set by hand
 * holds until the next of those events. When the show ends the lights go
 * back to the level they had before it, unless you changed them by hand.
 *
 * [levelBeforeShow] is the level from before the show started. [automaticLevel]
 * is the level the automatic rules last gave the lights, so a later change by
 * hand can be told apart.
 */
data class LightsSettings(
    val level: Int = LightsSettings.FULL,
    val showPlaying: Boolean = false,
    val levelBeforeShow: Int? = null,
    val automaticLevel: Int? = null,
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
 * Starts or ends the show. Starting remembers the level and dims the lights
 * to 15%, but a light that is already dimmer stays as it is. Ending puts the
 * lights back to the remembered level, unless the level was changed by hand
 * since the automatic rules last set it. Starting a show that is playing, or
 * ending one that is not, does nothing.
 */
fun LightsSettings.withShowPlaying(playing: Boolean): LightsSettings = when {
    playing == showPlaying -> this
    playing -> {
        val dimmed = minOf(level, LightsSettings.DIM_LEVEL)
        copy(showPlaying = true, level = dimmed, levelBeforeShow = level, automaticLevel = dimmed)
    }
    else -> {
        val before = levelBeforeShow
        val restored = if (before != null && level == automaticLevel) before else level
        copy(showPlaying = false, level = restored, levelBeforeShow = null, automaticLevel = null)
    }
}

/**
 * Someone moved in the room. While the show plays the lights rise to 60%,
 * but lights that are already brighter stay as they are. With no show
 * playing nothing changes.
 */
fun LightsSettings.withMovement(): LightsSettings {
    if (!showPlaying) return this
    val raised = maxOf(level, LightsSettings.MOTION_LEVEL)
    return if (raised == level) this else copy(level = raised, automaticLevel = raised)
}
