package ru.anton2319.absolutcinema.ui.interrupt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.InterruptBanner
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel

/**
 * The INTERRUPT banner (US-8, US-13). It names the reason in words as well as colour (UR-004):
 * a call from an important number, or the devices that lost power or disconnected.
 */
@Composable
fun InterruptBannerCard(banner: InterruptBanner, modifier: Modifier = Modifier) {
    OutlinedPanel(modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.error) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Outlined.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "INTERRUPT",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                banner.reasons.forEach { reason ->
                    Text(reason, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    banner.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
