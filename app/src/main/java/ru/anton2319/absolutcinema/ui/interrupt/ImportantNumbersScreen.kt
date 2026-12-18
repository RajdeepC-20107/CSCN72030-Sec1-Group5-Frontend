package ru.anton2319.absolutcinema.ui.interrupt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.anton2319.absolutcinema.model.ImportantNumber
import ru.anton2319.absolutcinema.ui.components.CinemaTopBar
import ru.anton2319.absolutcinema.ui.components.OutlinedPanel
import ru.anton2319.absolutcinema.ui.components.SectionHeader
import ru.anton2319.absolutcinema.ui.components.inset

/**
 * The list of numbers that may interrupt the playback (US-12).
 * [onAdd] returns an error message to show, or null when the number was added.
 */
@Composable
fun ImportantNumbersScreen(
    numbers: List<ImportantNumber>,
    onBack: () -> Unit,
    onAdd: (number: String, label: String) -> String?,
    onRemove: (number: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, topBar = { CinemaTopBar("Important numbers", onBack) }) { padding ->
        LazyColumn(contentPadding = padding.inset(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(
                    "A call from one of these numbers interrupts the playback, unless No Interrupt is on.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (numbers.isEmpty()) {
                item {
                    Text(
                        "No numbers yet. Add one below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(numbers, key = { it.number }) { entry ->
                OutlinedPanel(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                entry.number,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onRemove(entry.number) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remove ${entry.label}")
                        }
                    }
                }
            }
            item {
                AddNumberForm(onAdd)
            }
        }
    }
}

@Composable
private fun AddNumberForm(onAdd: (number: String, label: String) -> String?) {
    var number by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Add a number")
        OutlinedTextField(
            value = number,
            onValueChange = {
                number = it
                error = null
            },
            label = { Text("Phone number") },
            singleLine = true,
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Name (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                val message = onAdd(number, label)
                if (message == null) {
                    number = ""
                    label = ""
                } else {
                    error = message
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Add number") }
    }
}
