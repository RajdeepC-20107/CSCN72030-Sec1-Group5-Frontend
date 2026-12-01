package ru.anton2319.absolutcinema.ui.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.DeviceControl
import ru.anton2319.absolutcinema.model.RoomControls
import ru.anton2319.absolutcinema.model.atTemperatureLimit
import ru.anton2319.absolutcinema.ui.components.CinemaTopBar
import ru.anton2319.absolutcinema.ui.components.ControlRow
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel
import ru.anton2319.absolutcinema.ui.components.SectionHeader
import ru.anton2319.absolutcinema.ui.components.inset
import kotlin.math.roundToInt

/**
 * The projector power and brightness (SCRUM-13) and the room temperature
 * target (SCRUM-15). Every value is shown as a number next to its control (UR-005).
 */
@Composable
fun RoomControlsScreen(
    controls: RoomControls,
    onBack: () -> Unit,
    onProjectorToggle: (Boolean) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onTemperatureStep: (delta: Int) -> Unit,
    modifier: Modifier = Modifier,
    roomTemperature: String = "23°C",
) {
    Scaffold(modifier = modifier, topBar = { CinemaTopBar("Projector and temperature", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding.inset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader("Projector")
            OutlinedPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Power", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            if (controls.projectorOn) "On" else "Off",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        Switch(checked = controls.projectorOn, onCheckedChange = onProjectorToggle)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Brightness", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("${controls.brightness}%", style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = controls.brightness.toFloat(),
                        onValueChange = { onBrightnessChange(it.roundToInt()) },
                        valueRange = 0f..RoomControls.MAX_BRIGHTNESS.toFloat(),
                        enabled = controls.projectorOn,
                    )
                    if (!controls.projectorOn) {
                        Text(
                            "Turn the projector on to change its brightness",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            SectionHeader("Room temperature")
            ControlRow(DeviceControl.Readout("Room now", roomTemperature))
            ControlRow(
                control = DeviceControl.Stepper("Target", "${controls.targetTemperature}°C"),
                onStep = onTemperatureStep,
            )
            val limitHit = when {
                controls.atTemperatureLimit(1) -> "Highest target is ${RoomControls.MAX_TARGET}°C"
                controls.atTemperatureLimit(-1) -> "Lowest target is ${RoomControls.MIN_TARGET}°C"
                else -> null
            }
            if (limitHit != null) {
                Text(
                    limitHit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}
