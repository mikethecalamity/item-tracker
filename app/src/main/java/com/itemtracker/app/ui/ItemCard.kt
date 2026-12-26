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
        StatusLine(
            orderText = estimate?.takeIf { it.daysUntilOrder <= settings.headsUpDays }?.let { due ->
                if (due.daysUntilOrder <= 0) "Order now" else "Order ${Calc.shortDate(due.orderDate, today)}"
            },
            warnings = warnings,
            onWarning = onWarning,
        )
        Box(
            Modifier.fillMaxWidth().height(104.dp).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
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
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)) {
            DurationLabel(item)
            Text(
                (item.activeStart?.let { start -> "Since ${Calc.shortDate(start, today)}" } ?: "Not in use") +
                    // Single-unit orders have nothing to count down
                    if (item.quantity > 1) " · ${item.unitsLeft} left" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // The second line is only needed at large text sizes
                maxLines = 2,
            )
        }
        Row(Modifier.fillMaxWidth().padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                estimate?.let { UnitLeftBar(Calc.fractionLeft(item, it, today)) }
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
    }
}

/** Show what needs attention, keeping its height when there is nothing so tiles line up */
@Composable
private fun StatusLine(orderText: String?, warnings: List<String>, onWarning: (List<String>) -> Unit) {
    val hasWarning = warnings.isNotEmpty()
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = hasWarning) { onWarning(warnings) }
            .heightIn(min = 36.dp)
            .padding(horizontal = 12.dp),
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
            orderText ?: if (hasWarning) "Check schedule" else "",
            style = MaterialTheme.typography.labelMedium,
            color = if (orderText != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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

/** Show the real average, or the subscription frequency in gray for reference */
@Composable
private fun DurationLabel(item: Item) {
    val average = Calc.averageDays(item)
    Text(
        average?.let(Calc::roundedLabel) ?: Calc.frequency(item.subscription)?.label ?: "—",
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
        color = if (average != null) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}
