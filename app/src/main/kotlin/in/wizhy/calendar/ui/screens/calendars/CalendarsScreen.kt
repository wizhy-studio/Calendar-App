package `in`.wizhy.calendar.ui.screens.calendars

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.components.WizhyConfirmDialog
import `in`.wizhy.calendar.ui.components.WizhyLoadingState
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.viewmodel.CalendarWithCount
import `in`.wizhy.calendar.viewmodel.CalendarsUiState

@Composable
fun CalendarsScreen(
    uiState: CalendarsUiState,
    onToggleVisibility: (WizhyCalendar) -> Unit,
    onCreateCalendar: (String, EventColor) -> Unit,
    onUpdateCalendar: (WizhyCalendar, String, EventColor) -> Unit,
    onDeleteCalendar: (WizhyCalendar) -> Unit,
    onOpenDeviceIntegration: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingCalendar by remember { mutableStateOf<WizhyCalendar?>(null) }
    var deletingItem by remember { mutableStateOf<CalendarWithCount?>(null) }

    if (uiState.isLoading) {
        WizhyLoadingState(modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.screen, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Local calendars",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New calendar")
                }
            }
        }

        if (uiState.errorMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onClearError) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }

        items(uiState.calendars, key = { it.calendar.id }) { item ->
            val cal = item.calendar
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(cal.color.accentColor(isDark)),
                    )
                    Spacer(modifier = Modifier.width(spacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${item.eventCount} event${if (item.eventCount == 1) "" else "s"}" +
                                if (cal.isDefault) " • Default" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { editingCalendar = cal }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${cal.name}",
                        )
                    }
                    if (uiState.calendars.size > 1) {
                        IconButton(onClick = { deletingItem = item }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete ${cal.name}",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Switch(
                        checked = cal.isVisible,
                        onCheckedChange = { onToggleVisibility(cal) },
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Device integration",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDeviceIntegration),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(spacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Device calendars",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Optionally view events from calendars on your device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CalendarEditorDialog(
            title = "New calendar",
            initialName = "",
            initialColor = EventColor.TEAL,
            onConfirm = { name, color ->
                onCreateCalendar(name, color)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }

    editingCalendar?.let { cal ->
        CalendarEditorDialog(
            title = "Edit calendar",
            initialName = cal.name,
            initialColor = cal.color,
            onConfirm = { name, color ->
                onUpdateCalendar(cal, name, color)
                editingCalendar = null
            },
            onDismiss = { editingCalendar = null },
        )
    }

    deletingItem?.let { item ->
        WizhyConfirmDialog(
            title = "Delete \"${item.calendar.name}\"?",
            message = "This will permanently delete \"${item.calendar.name}\" and its ${item.eventCount} " +
                "event${if (item.eventCount == 1) "" else "s"} from Wizhy Calendar. External device calendars are not affected.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteCalendar(item.calendar)
                deletingItem = null
            },
            onDismiss = { deletingItem = null },
        )
    }
}

@Composable
private fun CalendarEditorDialog(
    title: String,
    initialName: String,
    initialColor: EventColor,
    onConfirm: (String, EventColor) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    var name by remember { mutableStateOf(initialName) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Calendar name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    EventColor.entries.forEach { candidate ->
                        val selected = color == candidate
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(candidate.accentColor(isDark))
                                .then(
                                    if (selected) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { color = candidate },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, color) },
                enabled = name.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
