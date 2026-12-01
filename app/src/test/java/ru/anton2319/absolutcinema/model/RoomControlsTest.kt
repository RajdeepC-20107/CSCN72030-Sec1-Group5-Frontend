package ru.anton2319.absolutcinema.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomControlsTest {
    private val on = RoomControls(projectorOn = true)

    @Test
    fun defaultsAreProjectorOffAndAMiddleTarget() {
        val c = RoomControls()
        assertFalse(c.projectorOn)
        assertEquals(80, c.brightness)
        assertEquals(21, c.targetTemperature)
    }

    @Test
    fun projectorTurnsOnAndOff() {
        assertTrue(RoomControls().withProjectorOn(true).projectorOn)
        assertFalse(on.withProjectorOn(false).projectorOn)
    }

    @Test
    fun brightnessIsSetWhileOn() {
        assertEquals(40, on.withBrightness(40).brightness)
    }

    @Test
    fun brightnessIsRefusedWhileOff() {
        assertEquals(80, RoomControls().withBrightness(40).brightness)
    }

    @Test
    fun brightnessOutsideZeroToOneHundredIsClamped() {
        assertEquals(100, on.withBrightness(150).brightness)
        assertEquals(0, on.withBrightness(-5).brightness)
    }

    @Test
    fun brightnessIsKeptWhenTheProjectorIsTurnedOffAndOn() {
        val c = on.withBrightness(35).withProjectorOn(false).withProjectorOn(true)
        assertEquals(35, c.brightness)
    }

    @Test
    fun targetIsSetAndShownBack() {
        assertEquals(24, RoomControls().withTargetTemperature(24).targetTemperature)
    }

    @Test
    fun targetBelowSixteenOrAboveThirtyIsHeldAtTheLimit() {
        assertEquals(16, RoomControls().withTargetTemperature(10).targetTemperature)
        assertEquals(30, RoomControls().withTargetTemperature(45).targetTemperature)
    }

    @Test
    fun stepsMoveTheTargetByOneDegree() {
        assertEquals(22, RoomControls().stepTargetTemperature(1).targetTemperature)
        assertEquals(20, RoomControls().stepTargetTemperature(-1).targetTemperature)
    }

    @Test
    fun stepsStopAtTheLimits() {
        assertEquals(30, RoomControls(targetTemperature = 30).stepTargetTemperature(1).targetTemperature)
        assertEquals(16, RoomControls(targetTemperature = 16).stepTargetTemperature(-1).targetTemperature)
    }

    @Test
    fun limitIsReportedOnlyInTheDirectionOfTheLimit() {
        val top = RoomControls(targetTemperature = 30)
        assertTrue(top.atTemperatureLimit(1))
        assertFalse(top.atTemperatureLimit(-1))
        val bottom = RoomControls(targetTemperature = 16)
        assertTrue(bottom.atTemperatureLimit(-1))
        assertFalse(bottom.atTemperatureLimit(1))
    }
}
