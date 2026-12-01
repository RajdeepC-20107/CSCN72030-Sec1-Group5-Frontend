package ru.anton2319.absolutcinema.ui.lights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.LightsSettings
import ru.anton2319.absolutcinema.ui.components.CinemaTopBar
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel
import ru.anton2319.absolutcinema.ui.components.SectionHeader
import ru.anton2319.absolutcinema.ui.components.inset
import kotlin.math.roundToInt

/**
 * The lights level and the automatic lights (US-9). The slider sets the level
 * by hand and always shows its number (UR-005). The show switch and the
 * movement button let you check the automatic rules.
 */
@Composable
fun LightsScreen(
    settings: LightsSettings,
    onBack: () -> Unit,
    onLevelChange: (Int) -> Unit,
    onShowToggle: (Boolean) -> Unit,
    onMovement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, topBar = { CinemaTopBar("Lights", onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding.inset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "The lights dim to ${LightsSettings.DIM_LEVEL}% when the show starts and rise to " +
                    "${LightsSettings.MOTION_LEVEL}% when someone moves. A level you set here holds " +
                    "until the next of those. When the show ends they go back to where they were.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Light level", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text("${settings.level}%", style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = settings.level.toFloat(),
                        onValueChange = { onLevelChange(it.roundToInt()) },
                        valueRange = 0f..LightsSettings.FULL.toFloat(),
                    )
                }
            }

            SectionHeader("Try it")
            OutlinedPanel(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Show", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        if (settings.showPlaying) "Playing" else "Stopped",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                    Switch(checked = settings.showPlaying, onCheckedChange = onShowToggle)
                }
            }
            OutlinedButton(
                onClick = onMovement,
                enabled = settings.showPlaying,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Someone moves") }
            if (!settings.showPlaying) {
                Text(
                    "Start the show to try the movement rule",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}
