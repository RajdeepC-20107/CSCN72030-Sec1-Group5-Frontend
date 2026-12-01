package ru.anton2319.absolutcinema.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LightsSettingsTest {
    @Test
    fun defaultsAreFullLightsAndNoShow() {
        val s = LightsSettings()
        assertEquals(100, s.level)
        assertFalse(s.showPlaying)
    }

    @Test
    fun levelIsSetByHandAndShownBack() {
        assertEquals(40, LightsSettings().withLevel(40).level)
    }

    @Test
    fun levelOutsideZeroToOneHundredIsClamped() {
        assertEquals(100, LightsSettings().withLevel(150).level)
        assertEquals(0, LightsSettings().withLevel(-5).level)
    }

    @Test
    fun lightsAtSixtyDimToFifteenWhenTheShowStarts() {
        val s = LightsSettings(level = 60).withShowPlaying(true)
        assertEquals(15, s.level)
        assertTrue(s.showPlaying)
    }

    @Test
    fun lightsAlreadyDimmerThanFifteenStayWhenTheShowStarts() {
        assertEquals(8, LightsSettings(level = 8).withShowPlaying(true).level)
    }

    @Test
    fun startingAShowThatIsPlayingDoesNothing() {
        val playing = LightsSettings(level = 40, showPlaying = true)
        assertEquals(playing, playing.withShowPlaying(true))
    }

    @Test
    fun endingTheShowLeavesTheLevelAlone() {
        val s = LightsSettings(level = 15, showPlaying = true).withShowPlaying(false)
        assertFalse(s.showPlaying)
        assertEquals(15, s.level)
    }

    @Test
    fun movementDuringTheShowRaisesTheLightsToSixty() {
        val s = LightsSettings(level = 15, showPlaying = true).withMovement()
        assertEquals(60, s.level)
    }

    @Test
    fun movementDoesNotLowerBrighterLights() {
        val s = LightsSettings(level = 85, showPlaying = true).withMovement()
        assertEquals(85, s.level)
    }

    @Test
    fun movementWithNoShowChangesNothing() {
        val s = LightsSettings(level = 30)
        assertEquals(s, s.withMovement())
    }

    @Test
    fun aHandSetLevelHoldsUntilTheNextEvent() {
        val s = LightsSettings().withShowPlaying(true).withLevel(40)
        assertEquals(40, s.level)
        assertEquals(60, s.withMovement().level)
    }

    @Test
    fun endingTheShowBringsTheLightsBackToTheLevelFromBeforeIt() {
        val s = LightsSettings(level = 60).withShowPlaying(true).withShowPlaying(false)
        assertEquals(60, s.level)
        assertFalse(s.showPlaying)
    }

    @Test
    fun endingTheShowAfterTheLightsRoseRestoresTheLevelFromBeforeIt() {
        val s = LightsSettings(level = 30).withShowPlaying(true).withMovement().withShowPlaying(false)
        assertEquals(30, s.level)
    }

    @Test
    fun endingTheShowLeavesALevelSetByHandDuringItAlone() {
        val s = LightsSettings(level = 60).withShowPlaying(true).withLevel(40).withShowPlaying(false)
        assertEquals(40, s.level)
    }

    @Test
    fun endingTheShowKeepsALevelThatWasAlreadyDimmerThanFifteen() {
        val s = LightsSettings(level = 8).withShowPlaying(true).withShowPlaying(false)
        assertEquals(8, s.level)
    }

    @Test
    fun endingAShowThatIsNotPlayingDoesNothing() {
        val s = LightsSettings(level = 25)
        assertEquals(s, s.withShowPlaying(false))
    }

    @Test
    fun aNewShowRestoresToTheLevelFromBeforeThatShow() {
        val s = LightsSettings(level = 60)
            .withShowPlaying(true).withShowPlaying(false)
            .withLevel(90)
            .withShowPlaying(true).withShowPlaying(false)
        assertEquals(90, s.level)
    }
}
