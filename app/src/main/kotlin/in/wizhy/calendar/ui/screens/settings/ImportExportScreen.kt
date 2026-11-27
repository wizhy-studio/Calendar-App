package `in`.wizhy.calendar.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.repository.CalendarRepository
import `in`.wizhy.calendar.domain.repository.EventRepository
import `in`.wizhy.calendar.ics.IcsCodec
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.widget.WizhyWidgetReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ImportExportScreen(
    eventRepository: EventRepository,
    calendarRepository: CalendarRepository,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val spacing = LocalWizhySpacing.current
    val scope = rememberCoroutineScope()

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingImportEvents by remember { mutableStateOf<List<CalendarEvent>?>(null) }
    var pendingSkippedCount by remember { mutableStateOf(0) }
    var pendingDuplicateCount by remember { mutableStateOf(0) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (content.isNullOrBlank()) {
                    statusMessage = "The selected file is empty or unreadable."
                    return@launch
                }
                val defaultCal = calendarRepository.ensureDefaultCalendar()
                val parsed = IcsCodec.parse(content, targetCalendarId = defaultCal.id)
                val existing = eventRepository.getAllEvents()
                val existingKeys = existing.map { it.title to it.timing }.toSet()
                val unique = parsed.events.filterNot { (it.title to it.timing) in existingKeys }

                pendingImportEvents = unique
                pendingSkippedCount = parsed.skippedCount
                pendingDuplicateCount = parsed.events.size - unique.size
                statusMessage = null
            } catch (_: Exception) {
                statusMessage = "Unable to parse the selected .ics file."
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/calendar"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val events = eventRepository.getAllEvents()
                val ics = IcsCodec.export(events)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(ics)
                    }
                }
                statusMessage = "Exported ${events.size} event${if (events.size == 1) "" else "s"} successfully."
            } catch (_: Exception) {
                statusMessage = "Failed to export .ics file."
            }
        }
    }

    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Import & export",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.screen, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = "Import iCalendar (.ics)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Import events from another calendar app without granting broad storage access. Duplicate events are skipped automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { importLauncher.launch(arrayOf("text/calendar", "*/*")) },
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text("Choose .ics file")
                    }
                }
            }

            pendingImportEvents?.let { toImport ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Text(
                            text = "Import preview",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "Ready to import ${toImport.size} new event(s). " +
                                "$pendingDuplicateCount duplicate(s) and $pendingSkippedCount unsupported item(s) will be skipped.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            OutlinedButton(
                                onClick = { pendingImportEvents = null },
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                enabled = toImport.isNotEmpty(),
                                onClick = {
                                    scope.launch {
                                        for (event in toImport) {
                                            eventRepository.createEvent(event)
                                        }
                                        WizhyWidgetReceiver.notifyDataChanged(context)
                                        statusMessage = "Imported ${toImport.size} event(s) into Personal calendar."
                                        pendingImportEvents = null
                                    }
                                },
                            ) {
                                Text("Import")
                            }
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = "Export iCalendar (.ics)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Save all your local Wizhy Calendar events as a standard .ics file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = { exportLauncher.launch("wizhy_calendar_export.ics") },
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Text("Export .ics file")
                    }
                }
            }

            statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
