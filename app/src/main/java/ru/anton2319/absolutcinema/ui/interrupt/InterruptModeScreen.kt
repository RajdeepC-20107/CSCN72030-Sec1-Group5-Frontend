package ru.anton2319.absolutcinema.ui.interrupt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.DeviceControl
import ru.anton2319.absolutcinema.model.DeviceFault
import ru.anton2319.absolutcinema.model.ImportantNumber
import ru.anton2319.absolutcinema.model.InterruptRule
import ru.anton2319.absolutcinema.model.InterruptTrigger
import ru.anton2319.absolutcinema.ui.components.CinemaTopBar
import ru.anton2319.absolutcinema.ui.components.ControlRow
import ru.anton2319.absolutcinema.ui.components.NavRow
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel
import ru.anton2319.absolutcinema.ui.components.SectionHeader
import ru.anton2319.absolutcinema.ui.components.inset

/**
 * What the "Try it" section needs to pretend a call arrives or a device fails, so the interrupts
 * can be shown without a real phone or real hardware. Leave it out to hide the section.
 */
data class InterruptSimulation(
    val callActive: Boolean,
    val importantCaller: ImportantNumber?,
    val unknownCaller: String,
    val faultTargets: List<DeviceFault>,
    val failedIds: Set<String>,
)

@Composable
fun InterruptModeScreen(
    rules: List<InterruptRule>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onRuleToggle: (id: String, enabled: Boolean) -> Unit = { _, _ -> },
    onRuleClick: (id: String) -> Unit = {},
    noInterrupt: Boolean = false,
    onNoInterruptChange: (Boolean) -> Unit = {},
    importantNumberCount: Int = 0,
    onImportantNumbersClick: () -> Unit = {},
    faultThreshold: Int = 2,
    onFaultThresholdStep: (delta: Int) -> Unit = {},
    simulation: InterruptSimulation? = null,
    onSimulateCall: (number: String) -> Unit = {},
    onEndCall: () -> Unit = {},
    onFaultToggle: (fault: DeviceFault, failed: Boolean) -> Unit = { _, _ -> },
) {
    Scaffold(modifier = modifier, topBar = { CinemaTopBar("Interrupt mode", onBack) }) { padding ->
        LazyColumn(contentPadding = padding.inset(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(
                    "Choose what events interrupt the playback.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            item {
                ControlRow(
                    control = DeviceControl.Toggle("No Interrupt", noInterrupt),
                    onToggle = onNoInterruptChange,
                )
            }
            item {
                Text(
                    if (noInterrupt) {
                        "On: calls are ignored. A device fault still pauses the show."
                    } else {
                        "Off: the events below interrupt the playback."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(rules, key = { it.id }) { rule ->
                OutlinedPanel(Modifier.fillMaxWidth(), onClick = { onRuleClick(rule.id) }) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(rule.trigger.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(Modifier.weight(1f)) {
                            Text(rule.trigger.label, style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = rule.enabled, onCheckedChange = { onRuleToggle(rule.id, it) })
                    }
                }
            }
            item { SectionHeader("Calls") }
            item { NavRow("Important numbers ($importantNumberCount)", onImportantNumbersClick) }
            item { SectionHeader("Device faults") }
            item {
                ControlRow(
                    control = DeviceControl.Stepper("Pause at", "$faultThreshold devices"),
                    onStep = onFaultThresholdStep,
                )
            }
            item {
                Text(
                    "The show pauses when this many devices lose power or disconnect.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (simulation != null) {
                item { SectionHeader("Try it (simulated)") }
                item {
                    Text(
                        "Pretend a call arrives or a device fails, then check the Home screen and the event log.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (simulation.callActive) {
                    item { ActionRow("End the call", onEndCall) }
                } else {
                    simulation.importantCaller?.let { caller ->
                        item { ActionRow("Call from ${caller.label}", { onSimulateCall(caller.number) }) }
                    }
                    item {
                        ActionRow(
                            "Call from an unknown number",
                            { onSimulateCall(simulation.unknownCaller) },
                        )
                    }
                }
                items(simulation.faultTargets, key = { it.deviceId }) { fault ->
                    val failed = fault.deviceId in simulation.failedIds
                    ControlRow(
                        control = DeviceControl.Toggle("${fault.deviceName} ${fault.status.phrase}", failed),
                        onToggle = { onFaultToggle(fault, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    OutlinedPanel(Modifier.fillMaxWidth(), onClick = onClick) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

private fun InterruptTrigger.icon() = when (this) {
    InterruptTrigger.Doorbell -> Icons.Outlined.Notifications
    InterruptTrigger.Timer -> Icons.Outlined.Timer
    InterruptTrigger.IncomingCall -> Icons.Outlined.Call
}
