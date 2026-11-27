package `in`.wizhy.calendar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wizhy Calendar 4dp-grid spacing tokens.
 */
@Immutable
data class WizhySpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val screen: Dp = 16.dp,
    val minTouchTarget: Dp = 48.dp,
)

val LocalWizhySpacing = staticCompositionLocalOf { WizhySpacing() }
