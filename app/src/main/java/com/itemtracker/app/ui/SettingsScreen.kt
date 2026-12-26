package com.itemtracker.app.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itemtracker.app.BuildConfig
import com.itemtracker.app.MainViewModel
import com.itemtracker.app.Reminders
import com.itemtracker.app.Settings
import com.itemtracker.app.ThemeMode
import com.itemtracker.app.Updater
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Show the ordering, sync and CSV settings
 *
 * @param viewModel the [MainViewModel] to use
 * @param onBack called to return to the main screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var confirmRestore by remember { mutableStateOf(false) }
    var confirmUnlink by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun setAlerts(newSettings: Settings) {
        viewModel.updateSettings(newSettings)
        val wantsAlerts = newSettings.deliveryAlerts || newSettings.runOutAlerts
        if (wantsAlerts && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Reminders.canNotify(context)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() } }

    val createSync = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) viewModel.createSyncFile(uri)
    }
    val openSync = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.linkSyncFile(uri)
    }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportCsv(uri)
    }
    val importCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingImport = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Section("Ordering") {
                QuantityRow(
                    label = "Order day",
                    description = "Day of the month. Shorter months use their last day.",
                    value = settings.orderDay, minimum = 1, maximum = 31,
                ) { viewModel.updateSettings(settings.copy(orderDay = it)) }
                QuantityRow(
                    label = "Days without",
                    description = "Wait for the next order day if an item runs out this close to it",
                    value = settings.graceDays, minimum = 0, maximum = 30,
                ) { viewModel.updateSettings(settings.copy(graceDays = it)) }
                QuantityRow(
                    label = "Heads-up days",
                    description = "How early to remind you to order. Allow time before Amazon's cutoff for changes.",
                    value = settings.headsUpDays, minimum = 0, maximum = 60,
                ) { viewModel.updateSettings(settings.copy(headsUpDays = it)) }
            }

            Section("Appearance") {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().selectable(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.updateSettings(settings.copy(themeMode = mode)) },
                            role = Role.RadioButton,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = settings.themeMode == mode, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Section("Notifications") {
                Text(
                    "One summary a day around 9 AM, only when something needs attention",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SwitchSetting(
                    label = "Delivery alerts",
                    description = "What to skip or add before the next order day. " +
                        "Needs a subscription and last delivery date.",
                    checked = settings.deliveryAlerts,
                ) { checked -> setAlerts(settings.copy(deliveryAlerts = checked)) }
                SwitchSetting(
                    label = "Did you run out?",
                    description = "Asks about items a week past their expected run-out",
                    checked = settings.runOutAlerts,
                ) { checked -> setAlerts(settings.copy(runOutAlerts = checked)) }
                if ((settings.deliveryAlerts || settings.runOutAlerts) && !Reminders.canNotify(context)) {
                    Text(
                        "Notifications are turned off in Android settings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(contentPadding = PaddingValues(0.dp), onClick = {
                        context.startActivity(
                            Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    }) { Text("Open notification settings") }
                }
            }

            Section("Google Drive sync") {
                Text(
                    "Keeps your data in a Drive file. Needs the Google Drive app: choose Drive in the file picker. " +
                        "To share with a partner, choose the same file on both phones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (settings.syncUri == null) {
                    OutlinedButton(
                        onClick = { createSync.launch("subscription-tracker-sync.json") },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Create a new sync file")
                    }
                    OutlinedButton(onClick = { openSync.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Use an existing sync file")
                    }
                }
                else {
                    Text(
                        "Linked to: " + Uri.parse(settings.syncUri).lastPathSegment.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    syncStatus?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    Row {
                        OutlinedButton(onClick = { scope.launch { viewModel.syncNow() } }) { Text("Sync now") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { openSync.launch(arrayOf("*/*")) }) { Text("Change file") }
                    }
                    TextButton(onClick = { confirmUnlink = true }, contentPadding = PaddingValues(0.dp)) {
                        Text("Stop syncing")
                    }
                }
            }

            Section("Export and import") {
                OutlinedButton(
                    onClick = { exportCsv.launch("subscription-tracker-${LocalDate.now()}.csv") },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Export CSV") }
                OutlinedButton(
                    onClick = { importCsv.launch(arrayOf("*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Import CSV and replace all data") }
                Text(
                    "One row per past use. Pictures stay with items that keep the same name.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (viewModel.hasBackup()) {
                    TextButton(onClick = { confirmRestore = true }, contentPadding = PaddingValues(0.dp)) {
                        Text("Undo the last import")
                    }
                }
            }

            UpdateSection(updateState, onCheck = viewModel::checkForUpdate, onInstall = viewModel::installUpdate)
        }
    }

    pendingImport?.let { uri ->
        ConfirmDialog(
            title = "Replace all data?",
            text = "Everything in the app will be replaced with the CSV's contents. " +
                "A backup of your current data is saved first.",
            confirmLabel = "Import",
            destructive = true,
            onDismiss = { pendingImport = null },
            onConfirm = { viewModel.importCsv(uri); pendingImport = null },
        )
    }
    if (confirmRestore) ConfirmDialog(
        title = "Restore backup?",
        text = "Your current data will be replaced with the backup made before the last import.",
        confirmLabel = "Restore",
        destructive = true,
        onDismiss = { confirmRestore = false },
        onConfirm = { viewModel.restoreLatestBackup(); confirmRestore = false },
    )
    if (confirmUnlink) ConfirmDialog(
        title = "Stop syncing?",
        text = "Your data stays on this phone and the file stays in Drive. You can link it again any time.",
        confirmLabel = "Stop syncing",
        onDismiss = { confirmUnlink = false },
        onConfirm = { viewModel.stopSync()
            confirmUnlink = false },
    )
}

@Composable
private fun UpdateSection(
    state: MainViewModel.UpdateState,
    onCheck: () -> Unit,
    onInstall: (Updater.Release) -> Unit,
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Version ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        when (state) {
            MainViewModel.UpdateState.Idle -> TextButton(onClick = onCheck) { Text("Check for updates") }
            MainViewModel.UpdateState.Checking -> Text("Checking…", style = MaterialTheme.typography.bodySmall)
            MainViewModel.UpdateState.UpToDate -> TextButton(onClick = onCheck) { Text("Up to date. Check again") }
            is MainViewModel.UpdateState.Available -> Button(onClick = { onInstall(state.release) }) {
                Text("Update to ${state.release.version}")
            }
            MainViewModel.UpdateState.Downloading -> Text("Downloading…", style = MaterialTheme.typography.bodySmall)
            MainViewModel.UpdateState.NeedsPermission -> {
                Text(
                    "Allow \"Install unknown apps\" for Subscription Tracker, then come back and check again.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onCheck) { Text("Check for updates") }
            }
            is MainViewModel.UpdateState.Failed -> {
                Text(state.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onCheck) { Text("Try again") }
            }
        }
    }
}

@Composable
private fun SwitchSetting(label: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
