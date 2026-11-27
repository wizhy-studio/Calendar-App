package `in`.wizhy.calendar.ui.screens.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.ui.components.WizhyEmptyState
import `in`.wizhy.calendar.ui.components.WizhyLoadingState
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import `in`.wizhy.calendar.viewmodel.DeviceCalendarUiState

@Composable
fun DeviceCalendarScreen(
    uiState: DeviceCalendarUiState,
    onEnableIntegration: (Boolean) -> Unit,
    onToggleDeviceCalendar: (Long) -> Unit,
    onPermissionResult: () -> Unit,
    onBackClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current

    val readPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onEnableIntegration(true)
        }
        onPermissionResult()
    }

    Scaffold(
        topBar = {
            WizhySectionTopBar(
                title = "Device calendars",
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = spacing.screen, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            item {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Text(
                                    text = "Show device calendars",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Switch(
                                checked = uiState.isIntegrationEnabled && uiState.hasReadPermission,
                                onCheckedChange = { wantEnabled ->
                                    if (wantEnabled && !uiState.hasReadPermission) {
                                        readPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                    } else {
                                        onEnableIntegration(wantEnabled)
                                    }
                                },
                            )
                        }
                        Text(
                            text = "Wizhy Calendar can display events from calendars already on your device " +
                                "(such as Google Calendar or Exchange). Your event data stays on your device " +
                                "and is never uploaded to any server. Local Wizhy calendars always work offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (!uiState.hasReadPermission) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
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
                                text = "Calendar permission not granted",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Grant read-only calendar access to view your device calendars alongside Wizhy calendars.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { readPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                            ) {
                                Text("Allow calendar access")
                            }
                        }
                    }
                }
            } else if (uiState.isIntegrationEnabled) {
                if (uiState.isLoading) {
                    item {
                        Box(modifier = Modifier.height(180.dp)) {
                            WizhyLoadingState(message = "Loading device calendars…")
                        }
                    }
                } else if (uiState.deviceCalendars.isEmpty()) {
                    item {
                        Box(modifier = Modifier.height(220.dp)) {
                            WizhyEmptyState(
                                icon = Icons.Rounded.PhoneAndroid,
                                title = "No device calendars found",
                                subtitle = "No external calendar accounts were detected on this device.",
                            )
                        }
                    }
                } else {
                    items(uiState.deviceCalendars, key = { it.id }) { cal ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(cal.colorInt)),
                                )
                                Spacer(modifier = Modifier.width(spacing.md))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cal.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = cal.accountName + if (cal.isReadOnly) " • Read-only" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (cal.isReadOnly) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Read-only",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(end = 4.dp),
                                    )
                                }
                                Switch(
                                    checked = cal.id in uiState.enabledCalendarIds,
                                    onCheckedChange = { onToggleDeviceCalendar(cal.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
