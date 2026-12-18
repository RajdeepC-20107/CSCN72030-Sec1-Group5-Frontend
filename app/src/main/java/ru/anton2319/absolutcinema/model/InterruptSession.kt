package ru.anton2319.absolutcinema.model

/** How a device failed. Each of these counts toward the fault threshold (FR-015). */
enum class FaultStatus(val phrase: String) {
    Fault("has a fault"),
    NoPower("lost power"),
    Disconnected("disconnected"),
}

data class DeviceFault(val deviceId: String, val deviceName: String, val status: FaultStatus)

/** Light level while the show plays, and while an interrupt has the lights raised (percent). */
const val SHOW_LIGHT_LEVEL = 15
const val INTERRUPT_LIGHT_LEVEL = 60

/** What the INTERRUPT banner shows: one line per reason, then what the system did about it. */
data class InterruptBanner(val reasons: List<String>, val detail: String)

/**
 * What is happening right now (US-8, US-13): the call in progress, the devices that have failed,
 * and the log of what the app did about them. Whether the show is interrupted is worked out from
 * this and the [InterruptSettings], so playback resumes by itself when the call ends or the
 * devices recover.
 */
data class InterruptSession(
    val activeCall: String? = null,
    val faults: List<DeviceFault> = emptyList(),
    val log: List<LogEntry> = emptyList(),
)

private fun InterruptSettings.callsCanInterrupt(): Boolean =
    rules.none { it.trigger == InterruptTrigger.IncomingCall } ||
        rules.any { it.trigger == InterruptTrigger.IncomingCall && it.enabled }

private fun InterruptSettings.callerName(number: String): String =
    importantNumbers.firstOrNull { it.number == number }?.label ?: number

/** A call interrupts only when the caller is listed, calls are allowed and No Interrupt is off. */
fun InterruptSession.callInterrupts(settings: InterruptSettings): Boolean {
    val number = activeCall ?: return false
    return !settings.noInterrupt && settings.callsCanInterrupt() && settings.isImportant(number)
}

/** Device faults interrupt at the threshold, and No Interrupt does not stop them (FR-013). */
fun InterruptSession.faultsInterrupt(settings: InterruptSettings): Boolean =
    faults.size >= settings.faultThreshold

fun InterruptSession.isInterrupted(settings: InterruptSettings): Boolean =
    callInterrupts(settings) || faultsInterrupt(settings)

fun InterruptSession.lightLevel(settings: InterruptSettings): Int =
    if (isInterrupted(settings)) INTERRUPT_LIGHT_LEVEL else SHOW_LIGHT_LEVEL

/** The banner to show, or null when nothing is interrupting. */
fun InterruptSession.banner(settings: InterruptSettings): InterruptBanner? {
    val reasons = buildList {
        val number = activeCall
        if (number != null && callInterrupts(settings)) {
            val name = settings.callerName(number)
            add(if (name == number) "Call from $number" else "Call from $name ($number)")
        }
        if (faultsInterrupt(settings)) {
            add(faults.joinToString(", ") { "${it.deviceName} ${it.status.phrase}" })
        }
    }
    if (reasons.isEmpty()) return null
    return InterruptBanner(reasons, "Playback paused, lights raised to $INTERRUPT_LIGHT_LEVEL%")
}

/** A call starts ringing. Calls that cannot interrupt are logged as ignored with the reason. */
fun InterruptSession.incomingCall(settings: InterruptSettings, number: String, time: String): InterruptSession {
    val digits = normalizeNumber(number)
    if (digits.isEmpty()) return this
    val wasInterrupted = isInterrupted(settings)
    val who = settings.callerName(digits)
    val entry = when {
        settings.noInterrupt -> "Call ignored" to "$who called. No Interrupt is on."
        !settings.callsCanInterrupt() -> "Call ignored" to "$who called. Incoming call interrupts are switched off."
        !settings.isImportant(digits) -> "Call ignored" to "$digits is not on the Important Numbers list."
        else -> "Call received" to "$who is calling."
    }
    return copy(activeCall = digits).record(settings, wasInterrupted, time, listOf(entry))
}

/** The call ends or is dropped. Playback resumes if the call was what interrupted it. */
fun InterruptSession.endCall(settings: InterruptSettings, time: String): InterruptSession {
    val number = activeCall ?: return this
    val wasInterrupted = isInterrupted(settings)
    val entry = "Call ended" to "Call from ${settings.callerName(number)} ended."
    return copy(activeCall = null).record(settings, wasInterrupted, time, listOf(entry))
}

/** A device fails ([failed] true) or recovers ([failed] false). Repeating the same state does nothing. */
fun InterruptSession.setFault(
    settings: InterruptSettings,
    fault: DeviceFault,
    failed: Boolean,
    time: String,
): InterruptSession {
    val alreadyFailed = faults.any { it.deviceId == fault.deviceId }
    if (failed == alreadyFailed) return this
    val wasInterrupted = isInterrupted(settings)
    val next = if (failed) {
        copy(faults = faults + fault)
    } else {
        copy(faults = faults.filterNot { it.deviceId == fault.deviceId })
    }
    val entry = if (failed) {
        "Device fault" to "${fault.deviceName} ${fault.status.phrase}"
    } else {
        "Device recovered" to "${fault.deviceName} is back"
    }
    return next.record(settings, wasInterrupted, time, listOf(entry))
}

/** Adds the entries to the log (newest first), plus a pause or resume entry if that changed. */
private fun InterruptSession.record(
    settings: InterruptSettings,
    wasInterrupted: Boolean,
    time: String,
    entries: List<Pair<String, String>>,
): InterruptSession {
    val nowInterrupted = isInterrupted(settings)
    val all = entries + when {
        !wasInterrupted && nowInterrupted -> listOf(
            "Playback paused" to "Lights raised to $INTERRUPT_LIGHT_LEVEL%. " +
                banner(settings)?.reasons?.joinToString("; ").orEmpty(),
        )
        wasInterrupted && !nowInterrupted -> listOf(
            "Playback resumed" to "Lights back to $SHOW_LIGHT_LEVEL%.",
        )
        else -> emptyList()
    }
    val created = all.mapIndexed { index, (title, detail) ->
        LogEntry("live-${log.size + index + 1}", time, title, detail)
    }
    return copy(log = created.reversed() + log)
}
