package ru.anton2319.absolutcinema.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeSettingsTest {
    @Test
    fun defaultsAreFullMaximumAndAMiddleVolume() {
        val s = VolumeSettings()
        assertEquals(100, s.maxVolume)
        assertEquals(55, s.volume)
    }

    @Test
    fun maximumIsSetAndShownBack() {
        assertEquals(60, VolumeSettings().withMaxVolume(60).maxVolume)
    }

    @Test
    fun maximumOutsideZeroToOneHundredIsClamped() {
        assertEquals(100, VolumeSettings().withMaxVolume(150).maxVolume)
        assertEquals(0, VolumeSettings().withMaxVolume(-5).maxVolume)
    }

    @Test
    fun loweringTheMaximumTurnsALouderVolumeDownToIt() {
        val s = VolumeSettings(maxVolume = 100, volume = 80).withMaxVolume(50)
        assertEquals(50, s.maxVolume)
        assertEquals(50, s.volume)
    }

    @Test
    fun raisingTheMaximumLeavesTheVolumeAlone() {
        val s = VolumeSettings(maxVolume = 50, volume = 40).withMaxVolume(90)
        assertEquals(40, s.volume)
    }

    @Test
    fun aLouderRequestIsHeldAtTheMaximum() {
        val s = VolumeSettings(maxVolume = 60, volume = 50).withVolume(90)
        assertEquals(60, s.volume)
        assertTrue(s.atMaximum)
    }

    @Test
    fun aVolumeBelowTheMaximumIsKept() {
        val s = VolumeSettings(maxVolume = 60, volume = 50).withVolume(40)
        assertEquals(40, s.volume)
        assertFalse(s.atMaximum)
    }

    @Test
    fun aVolumeBelowZeroIsHeldAtZero() {
        assertEquals(0, VolumeSettings(volume = 30).withVolume(-10).volume)
    }

    @Test
    fun steppingUpStopsAtTheMaximum() {
        var s = VolumeSettings(maxVolume = 60, volume = 50)
        repeat(5) { s = s.stepVolume(1) }
        assertEquals(60, s.volume)
    }

    @Test
    fun steppingMovesByFivePercent() {
        assertEquals(60, VolumeSettings(volume = 55).stepVolume(1).volume)
        assertEquals(50, VolumeSettings(volume = 55).stepVolume(-1).volume)
    }

    @Test
    fun steppingDownStopsAtZero() {
        var s = VolumeSettings(volume = 10)
        repeat(5) { s = s.stepVolume(-1) }
        assertEquals(0, s.volume)
    }

    @Test
    fun maximumOfZeroHoldsEverythingAtZero() {
        val s = VolumeSettings().withMaxVolume(0).withVolume(40)
        assertEquals(0, s.volume)
    }
}
