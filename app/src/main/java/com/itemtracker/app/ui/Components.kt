package com.itemtracker.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Show a titled card that groups related rows
 *
 * @param title the heading, or null for none
 * @param content the rows
 */
@Composable
fun Section(title: String?, content: @Composable () -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            title?.let { text -> Text(text, style = MaterialTheme.typography.titleMedium) }
            content()
        }
    }
}

/**
 * Show a labeled number stepper
 *
 * @param value the current number
 * @param label the label
 * @param description a short explanation under the label
 * @param minimum the smallest allowed number
 * @param maximum the largest allowed number
 * @param onChange called with the new number
 */
@Composable
fun QuantityRow(
    value: Int,
    label: String = "Order quantity",
    description: String = "Units per order, such as 3 for a 3-pack",
    minimum: Int = 1,
    maximum: Int = Int.MAX_VALUE,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FilledTonalIconButton(
            onClick = { onChange(value - 1) },
            enabled = value > minimum,
            modifier = Modifier.semantics { contentDescription = "Decrease $label" },
        ) { Text("−", style = MaterialTheme.typography.titleMedium) }
        Text(
            "$value",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.Center,
        )
        FilledTonalIconButton(
            onClick = { onChange(value + 1) },
            enabled = value < maximum,
            modifier = Modifier.semantics { contentDescription = "Increase $label" },
        ) { Text("+", style = MaterialTheme.typography.titleMedium) }
    }
}
