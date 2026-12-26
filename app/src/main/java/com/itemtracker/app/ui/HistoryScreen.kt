package com.itemtracker.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itemtracker.app.Calc
import com.itemtracker.app.ImageUtil
import com.itemtracker.app.Item
import com.itemtracker.app.MainViewModel
import com.itemtracker.app.Settings
import com.itemtracker.app.UsageEntry
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Show the details, estimate and editable history of one item
 *
 * @param viewModel the [MainViewModel] to use
 * @param itemId the id of the item to show
 * @param onBack called to return to the main screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: MainViewModel, itemId: String, onBack: () -> Unit) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val item = data.items.firstOrNull { it.id == itemId && !it.deleted }
    if (item == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val context = LocalContext.current

    var editDetails by remember { mutableStateOf(false) }
    var editEntry by remember { mutableStateOf<UsageEntry?>(null) }
    var addEntry by remember { mutableStateOf(false) }
    var deleteEntry by remember { mutableStateOf<UsageEntry?>(null) }
    var confirmCancel by remember { mutableStateOf(false) }
    var confirmDelivery by remember { mutableStateOf(false) }
    var confirmDeleteItem by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { editDetails = true }) { Text("Edit") }
                    IconButton(onClick = { confirmDeleteItem = true }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { CurrentUseCard(item, settings, onCancelCurrent = { confirmCancel = true }) }

            if (item.amazonUrl != null) {
                item {
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.amazonUrl)))
                            }
                            catch (e: Exception) { /* no browser */ }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Reorder on Amazon")
                    }
                }
            }

            item { SupplyCard(item, onDeliveryArrived = { confirmDelivery = true }) }

            item {
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("History", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { addEntry = true }, contentPadding = PaddingValues(0.dp)) {
                        Text("Add past use")
                    }
                }
                if (item.liveHistory.isNotEmpty()) {
                    Text(
                        "Tap an entry to edit it, swipe left to delete it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            val history = item.liveHistory
            if (history.isEmpty()) {
                item {
                    Text(
                        "No finished uses yet. Tap the item on the main screen when you start one, " +
                            "and again when it runs out.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(history, key = UsageEntry::id) { entry ->
                SwipeEntryRow(
                    entry = entry,
                    item = item,
                    onClick = { editEntry = entry },
                    onRequestDelete = { deleteEntry = entry },
                )
            }
        }
    }

    if (editDetails) EditDetailsDialog(viewModel, item, onDismiss = { editDetails = false }) { details ->
        viewModel.updateItem(item.id, details)
        editDetails = false
    }

    if (addEntry) EntryDialog(
        title = "Add past use",
        initialStart = LocalDate.now().minusDays(28),
        initialEnd = LocalDate.now(),
        item = item,
        initialSize = null,
        onDismiss = { addEntry = false },
    ) { start, end, size ->
        viewModel.addEntry(item.id, start, end, size)
        addEntry = false
    }

    editEntry?.let { entry ->
        EntryDialog(
            title = "Edit use",
            initialStart = entry.start,
            initialEnd = entry.end,
            item = item,
            initialSize = entry.size,
            onDismiss = { editEntry = null },
        ) { start, end, size ->
            viewModel.updateEntry(item.id, entry.copy(start = start, end = end, size = size))
            editEntry = null
        }
    }

    if (confirmDelivery) ConfirmDialog(
        title = "Delivery arrived?",
        text = "Adds ${item.quantity} to units left (${item.unitsLeft} → ${item.unitsLeft + item.quantity}) " +
            "and sets the last delivery to today.",
        confirmLabel = "Add",
        onDismiss = { confirmDelivery = false },
        onConfirm = {
            viewModel.deliveryArrived(item.id)
            confirmDelivery = false
        },
    )

    deleteEntry?.let { entry ->
        ConfirmDialog(
            title = "Delete this use?",
            text = "${Calc.longDate(entry.start)} → ${Calc.longDate(entry.end)} will be removed from the average.",
            confirmLabel = "Delete",
            destructive = true,
            onDismiss = { deleteEntry = null },
            onConfirm = { viewModel.deleteEntry(item.id, entry.id); deleteEntry = null },
        )
    }

    if (confirmDeleteItem) ConfirmDialog(
        title = "Delete ${item.name}?",
        text = "This removes the item and all of its history.",
        confirmLabel = "Delete",
        destructive = true,
        onDismiss = { confirmDeleteItem = false },
        onConfirm = {
            confirmDeleteItem = false
            viewModel.deleteItem(item.id)
        },
    )

    if (confirmCancel) ConfirmDialog(
        title = "Cancel current use?",
        text = "Use this if you started it by mistake. Nothing is added to the history.",
        confirmLabel = "Cancel use",
        destructive = true,
        onDismiss = { confirmCancel = false },
        onConfirm = { viewModel.cancelCurrent(item.id); confirmCancel = false },
    )
}

/** Show when to order first, then the dates and warnings behind it */
@Composable
private fun CurrentUseCard(item: Item, settings: Settings, onCancelCurrent: () -> Unit) {
    val today = LocalDate.now()
    val estimate = Calc.estimate(item, settings, today)
    val bitmap = remember(item.imageBase64) { item.imageBase64?.let { ImageUtil.toImageBitmap(it) } }
    Section(title = null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f)) {
                when {
                    estimate != null -> Headline(
                        label = "Order by",
                        value = Calc.longDate(estimate.orderDate),
                        detail = when {
                            estimate.daysUntilOrder < 0 -> "Overdue"
                            estimate.daysUntilOrder == 0L -> "Today"
                            estimate.daysUntilOrder == 1L -> "Tomorrow"
                            else -> "In ${estimate.daysUntilOrder} days"
                        },
                        highlight = estimate.daysUntilOrder <= settings.headsUpDays,
                    )
                    item.isActive -> Headline("Order by", "—", "Shows after the first finished use")
                    else -> Headline("Status", "Not in use", "Tap it on the main screen to start one")
                }
            }
            if (bitmap != null) {
                Image(
                    bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(Color.White),
                )
            }
        }
        Calc.warnings(item, settings, today).forEach { warning -> WarningRow(warning) }
        item.activeStart?.let { start ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LabeledValue(
                "In use since",
                Calc.longDate(start) +
                    (item.activeSize?.let { amount -> " (${Calc.sizeLabel(amount, item.sizeUnit)})" } ?: ""),
            )
            LabeledValue("This unit runs out", estimate?.let { Calc.longDate(it.unitRunOut) } ?: "—")
            if (item.unitsLeft > 1) {
                LabeledValue("All units run out", estimate?.let { Calc.longDate(it.runOut) } ?: "—")
            }
            TextButton(onClick = onCancelCurrent, contentPadding = PaddingValues(0.dp)) {
                Text("Started by mistake? Cancel this use")
            }
        }
    }
}

/** Show how long units and orders last, what is on hand and when more arrives */
@Composable
private fun SupplyCard(item: Item, onDeliveryArrived: () -> Unit) {
    val perUnit = Calc.averageDaysPerUnit(item)
    val usualSize = item.sizeAmount?.let { amount -> " (${Calc.sizeLabel(amount, item.sizeUnit)})" }.orEmpty()
    Section("How long it lasts") {
        LabeledValue(
            "One unit$usualSize",
            perUnit?.let { days -> "${Calc.roundedLabel(days)} (%.1f days)".format(days) } ?: "—",
        )
        if (item.quantity > 1) {
            LabeledValue("An order of ${item.quantity}", Calc.averageLabel(item))
        }
        LabeledValue("Units left", item.unitsLeft.toString())
        Calc.frequency(item.subscription)?.let { subscription ->
            LabeledValue("Subscription", "Every ${subscription.label}")
        }
        Calc.nextDelivery(item)?.let { next -> LabeledValue("Next delivery", Calc.longDate(next)) }
        OutlinedButton(onClick = onDeliveryArrived, modifier = Modifier.fillMaxWidth()) { Text("Delivery arrived") }
    }
}

@Composable
private fun Headline(label: String, value: String, detail: String, highlight: Boolean = false) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.headlineSmall)
    Text(
        detail,
        style = MaterialTheme.typography.bodyMedium,
        color = if (highlight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun WarningRow(warning: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = "Subscription warning",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
        )
        Text(warning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeEntryRow(entry: UsageEntry, item: Item, onClick: () -> Unit, onRequestDelete: () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onRequestDelete()
            // Always snap back; the confirmation dialog does the actual delete
            false
        },
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        val days = Calc.daysBetween(entry.start, entry.end)
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).clickable(onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("${Calc.longDate(entry.start)} → ${Calc.longDate(entry.end)}")
                Text(
                    Calc.daysLabel(days) +
                        (entry.size?.let { amount -> " · " + Calc.sizeLabel(amount, item.sizeUnit) } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(Calc.roundedLabel(days.toDouble()), fontWeight = FontWeight.Medium)
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun EditDetailsDialog(
    viewModel: MainViewModel,
    item: Item,
    onDismiss: () -> Unit,
    onSave: (MainViewModel.ItemDetails) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var image by remember { mutableStateOf(item.imageBase64) }
    var imageBusy by remember { mutableStateOf(false) }
    var imageStatus by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf(item.name) }
    var link by remember { mutableStateOf(item.amazonUrl.orEmpty()) }
    var quantity by remember { mutableIntStateOf(item.quantity) }
    var unitsLeft by remember { mutableIntStateOf(item.unitsLeft) }
    var sizeText by remember { mutableStateOf(amountText(item.sizeAmount)) }
    var sizeUnit by remember { mutableStateOf(item.sizeUnit ?: Calc.ITEM_UNIT) }
    var subscription by remember { mutableStateOf(item.subscription) }
    var lastDelivery by remember { mutableStateOf(item.lastDelivery) }
    var pickingDelivery by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit item") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Short name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    link,
                    { link = it },
                    label = { Text("Amazon link") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                PictureRow(viewModel, image, onChange = { image = it }, onError = { imageStatus = it })
                if (link.isNotBlank()) {
                    TextButton(enabled = !imageBusy, contentPadding = PaddingValues(0.dp), onClick = {
                        imageBusy = true
                        imageStatus = null
                        scope.launch {
                            val fetched = viewModel.fetchAmazon(link.trim())?.imageBase64
                            imageBusy = false
                            if (fetched == null) {
                                imageStatus = "Could not get a picture from Amazon"
                                return@launch
                            }
                            image = fetched
                        }
                    }) { Text(if (imageBusy) "Getting picture…" else "Get picture from Amazon") }
                }
                imageStatus?.let { text ->
                    Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                QuantityRow(quantity) { quantity = it }
                QuantityRow(
                    unitsLeft,
                    label = "Units left",
                    description = "On hand, including the one in use",
                    minimum = 0,
                ) { unitsLeft = it }
                SizePicker(
                    amountText = sizeText,
                    unit = sizeUnit,
                    onAmountChange = { text -> sizeText = text },
                    onUnitChange = { unit -> sizeUnit = unit },
                )
                FrequencyPicker(subscription) { subscription = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Last delivery", Modifier.weight(1f))
                    OutlinedButton(onClick = { pickingDelivery = true }) {
                        Text(lastDelivery?.let(Calc::longDate) ?: "Set date")
                    }
                }
                if (lastDelivery != null) {
                    TextButton(onClick = { lastDelivery = null }, contentPadding = PaddingValues(0.dp)) {
                        Text("Clear last delivery")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val amazonUrl = link.ifBlank { null }
                    val sizeAmount = sizeText.toDoubleOrNull()?.takeIf { amount -> amount > 0 }
                    val unit = sizeAmount?.let { sizeUnit.ifBlank { Calc.ITEM_UNIT } }
                    onSave(
                        MainViewModel.ItemDetails(
                            name, amazonUrl, quantity, unitsLeft, sizeAmount, unit, subscription, lastDelivery, image,
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

    if (pickingDelivery) {
        DatePick(
            title = "Last delivery",
            initial = lastDelivery ?: LocalDate.now(),
            onDismiss = { pickingDelivery = false },
            onPick = { date ->
                lastDelivery = date
                pickingDelivery = false
            },
        )
    }
}

/**
 * Show the usual size of one unit: an amount and a unit picked from common units or typed in under "Other"
 *
 * @param amountText the amount as typed; blank means sizes are not tracked
 * @param unit the unit
 * @param onAmountChange called with the new amount text
 * @param onUnitChange called with the new unit
 */
@Composable
private fun SizePicker(
    amountText: String,
    unit: String,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var otherSelected by remember { mutableStateOf(unit !in Calc.SIZE_UNITS) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = amountText,
                onValueChange = onAmountChange,
                label = { Text("Size of one") },
                placeholder = { Text("e.g. 7.5") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(if (otherSelected) "Other" else unit)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    Calc.SIZE_UNITS.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            otherSelected = false
                            onUnitChange(option)
                            expanded = false
                        })
                    }
                    DropdownMenuItem(text = { Text("Other…") }, onClick = {
                        otherSelected = true
                        onUnitChange(unit.takeIf { current -> current !in Calc.SIZE_UNITS }.orEmpty())
                        expanded = false
                    })
                }
            }
        }
        if (otherSelected) {
            OutlinedTextField(
                value = unit,
                onValueChange = { text -> onUnitChange(text) },
                label = { Text("Unit name") },
                placeholder = { Text("e.g. pods, rolls, servings") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            "Optional, so a different size still counts fairly",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Show the subscription frequency with a menu of every frequency, plus "None" */
@Composable
private fun FrequencyPicker(selected: String?, onSelect: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Subscription", Modifier.weight(1f))
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(selected?.let { label -> "Every $label" } ?: "None") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(text = { Text("None") }, onClick = {
                    onSelect(null)
                    expanded = false
                })
                Calc.FREQUENCIES.forEach { frequency ->
                    DropdownMenuItem(text = { Text("Every ${frequency.label}") }, onClick = {
                        onSelect(frequency.label)
                        expanded = false
                    })
                }
            }
        }
    }
}

/** Show an amount without a trailing ".0", or blank for no amount */
private fun amountText(amount: Double?): String = amount?.let { value -> Calc.sizeLabel(value, null) }.orEmpty()

/** Date being picked in the entry dialog */
private enum class DateField { START, END }

@Composable
private fun EntryDialog(
    title: String,
    initialStart: LocalDate,
    initialEnd: LocalDate,
    item: Item,
    initialSize: Double?,
    onDismiss: () -> Unit,
    onSave: (LocalDate, LocalDate, Double?) -> Unit,
) {
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    var picking by remember { mutableStateOf<DateField?>(null) }
    val usual = item.sizeAmount
    var sizeText by remember { mutableStateOf(amountText(initialSize ?: usual)) }
    val size = sizeText.toDoubleOrNull()?.takeIf { amount -> amount > 0 }
    val valid = !end.isBefore(start) && (usual == null || size != null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Started", Modifier.weight(1f))
                    OutlinedButton(onClick = { picking = DateField.START }) { Text(Calc.longDate(start)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ran out", Modifier.weight(1f))
                    OutlinedButton(onClick = { picking = DateField.END }) { Text(Calc.longDate(end)) }
                }
                if (usual != null) {
                    OutlinedTextField(
                        value = sizeText,
                        onValueChange = { text -> sizeText = text },
                        label = { Text("Size (${item.sizeUnit.orEmpty()})") },
                        supportingText = { Text("Usually ${Calc.sizeLabel(usual, item.sizeUnit)}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val days = Calc.daysBetween(start, end)
                val datesValid = !end.isBefore(start)
                Text(
                    if (datesValid) "${Calc.daysLabel(days)} → ${Calc.roundedLabel(days.toDouble())}"
                    else "End date is before the start date",
                    color = if (datesValid) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onSave(start, end, size?.takeIf { amount -> amount != usual }) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

    when (picking) {
        null -> Unit
        DateField.START -> DatePick(
            title = "Started on",
            initial = start,
            maxDate = LocalDate.now(),
            onDismiss = { picking = null },
            onPick = { start = it; picking = null },
        )
        DateField.END -> DatePick(
            title = "Ran out on",
            initial = end,
            minDate = start,
            maxDate = LocalDate.now(),
            onDismiss = { picking = null },
            onPick = { end = it; picking = null },
        )
    }
}
