package `in`.wizhy.calendar

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.main.WizhyAppShell
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.DeviceCalendarShellScreen
import `in`.wizhy.calendar.ui.screens.EventCreateShellScreen
import `in`.wizhy.calendar.ui.screens.ImportExportShellScreen
import `in`.wizhy.calendar.ui.screens.SearchShellScreen
import `in`.wizhy.calendar.ui.theme.ThemeMode
import `in`.wizhy.calendar.viewmodel.AppShellUiState
import java.time.LocalDate

@Composable
fun MainNavigation(
    uiState: AppShellUiState,
    onTabSelected: (BottomNavTab) -> Unit,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val backStack = rememberNavBackStack(MainShell)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<MainShell> {
                WizhyAppShell(
                    uiState = uiState,
                    onTabSelected = onTabSelected,
                    onViewModeChange = onViewModeChange,
                    onDateSelected = onDateSelected,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onTodayClick = onTodayClick,
                    onThemeModeChange = onThemeModeChange,
                    onNavigate = { route ->
                        if (route is NavKey) {
                            backStack.add(route)
                        }
                    },
                )
            }
            entry<SearchRoute> {
                SearchShellScreen(onBackClick = { backStack.removeLastOrNull() })
            }
            entry<EventCreateRoute> {
                EventCreateShellScreen(onBackClick = { backStack.removeLastOrNull() })
            }
            entry<DeviceCalendarRoute> {
                DeviceCalendarShellScreen(onBackClick = { backStack.removeLastOrNull() })
            }
            entry<ImportExportRoute> {
                ImportExportShellScreen(onBackClick = { backStack.removeLastOrNull() })
            }
        },
    )
}
