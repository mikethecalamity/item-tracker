package com.itemtracker.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itemtracker.app.Calc
import com.itemtracker.app.ImageUtil
import com.itemtracker.app.Item
import com.itemtracker.app.Settings
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Show one item tile with its status, picture or name, average, in-use state and how much of the unit is left
 *
 * @param item the [Item] to show
 * @param settings the [Settings] to use
 * @param onTap called when the tile is tapped
 * @param onLongPress called when the tile is long-pressed
 * @param onHistory called when the history button is tapped
 * @param onWarning called with the warnings when the warning status is tapped
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemCard(
    item: Item,
    settings: Settings,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onHistory: () -> Unit,
    onWarning: (List<String>) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val today = LocalDate.now()
    val warnings = Calc.warnings(item, settings, today)
    val estimate = Calc.estimate(item, settings, today)
    val borderColor = when {
        warnings.isNotEmpty() -> MaterialTheme.colorScheme.error
        item.isActive -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (warnings.isNotEmpty() || item.isActive) 2.dp else 1.dp
    val bitmap = remember(item.imageBase64) { item.imageBase64?.let { ImageUtil.toImageBitmap(it) } }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(borderWidth, borderColor, shape)
            .combinedClickable(onClick = onTap, onLongClick = onLongPress),
    ) {
        Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp).height(104.dp)) {
            val orderText = estimate?.takeIf { it.daysUntilOrder <= settings.headsUpDays }?.let { due ->
                // Left out even across New Year: the label is small, and the date is at most the heads-up days away
                if (due.daysUntilOrder <= 0) "Order now" else "Order ${Calc.shortDate(due.orderDate, due.orderDate)}"
            }
            val hasAlert = orderText != null || warnings.isNotEmpty()
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp)).background(Color.White),
                )
            }
            else {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = if (hasAlert) 2 else 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Center).padding(top = if (hasAlert) 32.dp else 0.dp),
                )
            }
            if (hasAlert) AlertLabel(orderText, warnings, onWarning)
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                DurationLabel(item)
                Text(
                    (item.activeStart?.let { start -> "Since ${Calc.shortDate(start, today)}" } ?: "Not in use") +
                        // Single-unit orders have nothing to count down; the no-break space keeps "2 left" on one line
                        if (item.quantity > 1) " · ${item.unitsLeft}\u00A0left" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // The extra lines are only needed at large text sizes
                    maxLines = 3,
                )
            }
            IconButton(onClick = onHistory, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Filled.Menu,
                    contentDescription = "Details and history",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Keeps its height without a bar so tiles line up
        Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp).height(4.dp)) {
            estimate?.let { UnitLeftBar(Calc.fractionLeft(item, it, today)) }
        }
    }
}

/** Show what needs attention over the corner of the picture */
@Composable
private fun AlertLabel(orderText: String?, warnings: List<String>, onWarning: (List<String>) -> Unit) {
    val hasWarning = warnings.isNotEmpty()
    // Taller than the label it shows, so the warning is easy to tap
    Box(Modifier.clickable(enabled = hasWarning) { onWarning(warnings) }.heightIn(min = 48.dp).padding(4.dp)) {
        Row(
            Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (hasWarning) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = "Subscription warning",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            Text(
                orderText ?: "Check schedule",
                style = MaterialTheme.typography.labelMedium,
                color = if (orderText != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Show how much of the unit in use is left, draining as its expected run-out gets closer */
@Composable
private fun UnitLeftBar(fraction: Float) {
    val shape = RoundedCornerShape(2.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .semantics { contentDescription = "About ${(fraction * 100).roundToInt()}% left" },
    ) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(shape).background(MaterialTheme.colorScheme.primary))
    }
}

/** Show the real average, or the subscription frequency in gray italics until there is one */
@Composable
private fun DurationLabel(item: Item) {
    val average = Calc.averageDays(item)?.let(Calc::roundedLabel)
    val planned = Calc.frequency(item.subscription)?.label.takeIf { average == null }
    Text(
        average ?: planned ?: "—",
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
        fontStyle = if (planned != null) FontStyle.Italic else null,
        color = if (average != null) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
        // At large text sizes the number and its unit need a line each
        maxLines = 2,
        modifier = if (planned == null) Modifier
        else Modifier.semantics { contentDescription = "$planned, from the subscription" },
    )
}
