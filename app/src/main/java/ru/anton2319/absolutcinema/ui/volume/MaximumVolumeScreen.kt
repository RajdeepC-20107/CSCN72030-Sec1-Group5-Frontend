package ru.anton2319.absolutcinema.ui.volume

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.DeviceControl
import ru.anton2319.absolutcinema.model.VolumeSettings
import ru.anton2319.absolutcinema.model.atMaximum
import ru.anton2319.absolutcinema.ui.components.CinemaTopBar
import ru.anton2319.absolutcinema.ui.components.ControlRow
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel
import ru.anton2319.absolutcinema.ui.components.SectionHeader
import ru.anton2319.absolutcinema.ui.components.inset
import kotlin.math.roundToInt

/**
 * Sets the highest volume the speakers may ever reach (US-4).
 * The slider always shows its number (UR-005). The volume row below it lets
 * you check that a louder request is held at the maximum.
 */
@Composable
fun MaximumVolumeScreen(
    settings: VolumeSettings,
    onBack: () -> Unit,
    onMaxVolumeChange: (Int) -> Unit,
    onVolumeStep: (delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, topBar = { CinemaTopBar("Maximum volume", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding.inset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "The speakers never go louder than the maximum, whatever asks for it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Maximum volume",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text("${settings.maxVolume}%", style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = settings.maxVolume.toFloat(),
                        onValueChange = { onMaxVolumeChange(it.roundToInt()) },
                        valueRange = 0f..VolumeSettings.LIMIT.toFloat(),
                    )
                }
            }

            SectionHeader("Try it")
            ControlRow(
                control = DeviceControl.Stepper("Volume", "${settings.volume}%"),
                onStep = onVolumeStep,
            )
            if (settings.atMaximum) {
                Text(
                    "Held at the maximum of ${settings.maxVolume}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}
