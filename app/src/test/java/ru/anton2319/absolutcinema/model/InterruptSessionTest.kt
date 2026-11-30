package ru.anton2319.absolutcinema.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterruptSessionTest {
    private val settings = InterruptSettings(
        rules = listOf(InterruptRule("call", InterruptTrigger.IncomingCall, enabled = true)),
        importantNumbers = listOf(ImportantNumber("5195550123", "Mom")),
        faultThreshold = 2,
    )
    private val speaker = DeviceFault("speaker-left", "Left speaker", FaultStatus.Disconnected)
    private val other = DeviceFault("speaker-right", "Right speaker", FaultStatus.NoPower)
    private val ac = DeviceFault("ac", "Air conditioning", FaultStatus.Fault)

    @Test
    fun callFromAnImportantNumberInterruptsAndRaisesTheLights() {
        val s = InterruptSession().incomingCall(settings, "(519) 555-0123", "21:00")
        assertTrue(s.isInterrupted(settings))
        assertEquals(60, s.lightLevel(settings))
        assertEquals(listOf("Call from Mom (5195550123)"), s.banner(settings)?.reasons)
        assertEquals(listOf("Playback paused", "Call received"), s.log.map { it.title })
    }

    @Test
    fun callFromAnUnknownNumberChangesNothingAndIsLoggedAsIgnored() {
        val s = InterruptSession().incomingCall(settings, "2125550100", "21:00")
        assertFalse(s.isInterrupted(settings))
        assertEquals(15, s.lightLevel(settings))
        assertNull(s.banner(settings))
        assertEquals("Call ignored", s.log.single().title)
        assertEquals("2125550100 is not on the Important Numbers list.", s.log.single().detail)
    }

    @Test
    fun noInterruptIgnoresEvenAnImportantCall() {
        val on = settings.withNoInterrupt(true)
        val s = InterruptSession().incomingCall(on, "5195550123", "21:00")
        assertFalse(s.isInterrupted(on))
        assertEquals("Call ignored", s.log.single().title)
        assertEquals("Mom called. No Interrupt is on.", s.log.single().detail)
    }

    @Test
    fun callsAreIgnoredWhenTheIncomingCallRuleIsSwitchedOff() {
        val off = settings.withRule("call", false)
        val s = InterruptSession().incomingCall(off, "5195550123", "21:00")
        assertFalse(s.isInterrupted(off))
        assertEquals("Call ignored", s.log.single().title)
    }

    @Test
    fun endingTheCallResumesPlaybackAndLowersTheLights() {
        val s = InterruptSession()
            .incomingCall(settings, "5195550123", "21:00")
            .endCall(settings, "21:03")
        assertFalse(s.isInterrupted(settings))
        assertEquals(15, s.lightLevel(settings))
        assertEquals(listOf("Playback resumed", "Call ended"), s.log.take(2).map { it.title })
        assertEquals("21:03", s.log.first().time)
    }

    @Test
    fun endingACallThatNeverRangDoesNothing() {
        val s = InterruptSession()
        assertEquals(s, s.endCall(settings, "21:00"))
    }

    @Test
    fun oneFailedDeviceKeepsTheShowPlayingAndIsLogged() {
        val s = InterruptSession().setFault(settings, speaker, failed = true, time = "21:00")
        assertFalse(s.isInterrupted(settings))
        assertEquals("Device fault", s.log.single().title)
        assertEquals("Left speaker disconnected", s.log.single().detail)
    }

    @Test
    fun enoughFailedDevicesPauseTheShowAndTheBannerNamesThem() {
        val s = InterruptSession()
            .setFault(settings, speaker, true, "21:00")
            .setFault(settings, other, true, "21:01")
        assertTrue(s.isInterrupted(settings))
        assertEquals(60, s.lightLevel(settings))
        assertEquals(
            listOf("Left speaker disconnected, Right speaker lost power"),
            s.banner(settings)?.reasons,
        )
        assertEquals("Playback paused", s.log.first().title)
    }

    @Test
    fun playbackResumesWhenEnoughDevicesRecover() {
        val s = InterruptSession()
            .setFault(settings, speaker, true, "21:00")
            .setFault(settings, other, true, "21:01")
            .setFault(settings, other, false, "21:05")
        assertFalse(s.isInterrupted(settings))
        assertEquals(listOf("Playback resumed", "Device recovered"), s.log.take(2).map { it.title })
    }

    @Test
    fun noInterruptDoesNotStopAFaultFromPausingTheShow() {
        val on = settings.withNoInterrupt(true)
        val s = InterruptSession()
            .setFault(on, speaker, true, "21:00")
            .setFault(on, other, true, "21:01")
        assertTrue(s.isInterrupted(on))
    }

    @Test
    fun theThresholdSettingDecidesHowManyFaultsAreTooMany() {
        val s = InterruptSession()
            .setFault(settings, speaker, true, "21:00")
            .setFault(settings, other, true, "21:01")
        assertFalse(s.isInterrupted(settings.withFaultThreshold(3)))
        assertTrue(InterruptSession().setFault(settings, ac, true, "21:00").isInterrupted(settings.withFaultThreshold(1)))
    }

    @Test
    fun repeatingTheSameFaultStateChangesNothing() {
        val once = InterruptSession().setFault(settings, speaker, true, "21:00")
        assertEquals(once, once.setFault(settings, speaker, true, "21:01"))
        assertEquals(InterruptSession(), InterruptSession().setFault(settings, speaker, false, "21:00"))
    }

    @Test
    fun aCallAndFaultsCanInterruptTogetherAndBothAreNamed() {
        val s = InterruptSession()
            .setFault(settings, speaker, true, "21:00")
            .setFault(settings, other, true, "21:01")
            .incomingCall(settings, "5195550123", "21:02")
        assertEquals(2, s.banner(settings)?.reasons?.size)
        assertNotNull(s.banner(settings))
    }

    @Test
    fun logIdsAreUniqueAndTheNewestEntryComesFirst() {
        val s = InterruptSession()
            .incomingCall(settings, "5195550123", "21:00")
            .endCall(settings, "21:01")
            .setFault(settings, ac, true, "21:02")
        assertEquals(s.log.size, s.log.map { it.id }.toSet().size)
        assertEquals("Device fault", s.log.first().title)
    }
}
