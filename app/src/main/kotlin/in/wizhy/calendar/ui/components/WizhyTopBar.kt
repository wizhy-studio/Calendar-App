package `in`.wizhy.calendar.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

enum class CalendarViewMode(val label: String) {
    MONTH("Month"),
    WEEK("Week"),
    DAY("Day"),
}

/**
 * Top bar for the main Calendar tab with view switcher, Today shortcut, and Search action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizhyCalendarTopBar(
    title: String,
    viewMode: CalendarViewMode,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onTodayClick: () -> Unit,
    onSearchClick: () -> Unit,
) {
    var showViewMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            IconButton(onClick = onTodayClick) {
                Icon(
                    imageVector = Icons.Rounded.Today,
                    contentDescription = "Jump to today",
                )
            }
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search events",
                )
            }
            IconButton(onClick = { showViewMenu = true }) {
                val icon = when (viewMode) {
                    CalendarViewMode.MONTH -> Icons.Rounded.CalendarViewMonth
                    CalendarViewMode.WEEK -> Icons.Rounded.CalendarViewWeek
                    CalendarViewMode.DAY -> Icons.Rounded.CalendarViewDay
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Switch calendar view (${viewMode.label})",
                )
            }
            DropdownMenu(
                expanded = showViewMenu,
                onDismissRequest = { showViewMenu = false },
            ) {
                CalendarViewMode.entries.forEach { mode ->
                    val icon = when (mode) {
                        CalendarViewMode.MONTH -> Icons.Rounded.CalendarViewMonth
                        CalendarViewMode.WEEK -> Icons.Rounded.CalendarViewWeek
                        CalendarViewMode.DAY -> Icons.Rounded.CalendarViewDay
                    }
                    DropdownMenuItem(
                        text = { Text(mode.label) },
                        leadingIcon = {
                            Icon(imageVector = icon, contentDescription = null)
                        },
                        onClick = {
                            onViewModeChange(mode)
                            showViewMenu = false
                        },
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

/**
 * Inline segmented view selector for wide screens or sub-header placement.
 */
@Composable
fun CalendarViewSegmentedSelector(
    viewMode: CalendarViewMode,
    onViewModeChange: (CalendarViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        CalendarViewMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = viewMode == mode,
                onClick = { onViewModeChange(mode) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = CalendarViewMode.entries.size,
                ),
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Standard top app bar for secondary tabs and sub-screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizhySectionTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back",
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}
