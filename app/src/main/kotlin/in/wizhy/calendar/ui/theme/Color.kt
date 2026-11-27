package `in`.wizhy.calendar.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Accent — Indigo / Blue-Violet
val IndigoPrimaryLight = Color(0xFF4F46E5)
val IndigoOnPrimaryLight = Color(0xFFFFFFFF)
val IndigoPrimaryContainerLight = Color(0xFFE0E7FF)
val IndigoOnPrimaryContainerLight = Color(0xFF1E1B4B)

val IndigoPrimaryDark = Color(0xFF818CF8)
val IndigoOnPrimaryDark = Color(0xFF1E1B4B)
val IndigoPrimaryContainerDark = Color(0xFF312E81)
val IndigoOnPrimaryContainerDark = Color(0xFFC7D2FE)

// Secondary / Tertiary supporting tones
val IndigoSecondaryLight = Color(0xFF5B5BD6)
val IndigoOnSecondaryLight = Color(0xFFFFFFFF)
val IndigoSecondaryContainerLight = Color(0xFFEEEEFC)
val IndigoOnSecondaryContainerLight = Color(0xFF1A194D)

val IndigoSecondaryDark = Color(0xFFA5B4FC)
val IndigoOnSecondaryDark = Color(0xFF1E1B4B)
val IndigoSecondaryContainerDark = Color(0xFF28265E)
val IndigoOnSecondaryContainerDark = Color(0xFFE0E7FF)

// Neutral Foundation
val BackgroundLight = Color(0xFFF8F9FA)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F2F7)
val OutlineLight = Color(0xFFC8CACD)
val OutlineVariantLight = Color(0xFFE8E9ED)

val BackgroundDark = Color(0xFF0F0F14)
val SurfaceDark = Color(0xFF1A1A24)
val SurfaceVariantDark = Color(0xFF252535)
val OutlineDark = Color(0xFF44475A)
val OutlineVariantDark = Color(0xFF2E3047)

// Text Colors
val OnBackgroundLight = Color(0xFF0F0F14)
val OnSurfaceLight = Color(0xFF1A1A24)
val OnSurfaceVariantLight = Color(0xFF64657A)

val OnBackgroundDark = Color(0xFFF0F0F8)
val OnSurfaceDark = Color(0xFFE8E8F4)
val OnSurfaceVariantDark = Color(0xFF9899B0)

// Semantic Colors
val ErrorLight = Color(0xFFDC2626)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF7F1D1D)

val ErrorDark = Color(0xFFF87171)
val OnErrorDark = Color(0xFF450A0A)
val ErrorContainerDark = Color(0xFF7F1D1D)
val OnErrorContainerDark = Color(0xFFFEE2E2)

/**
 * Six predefined event color categories matching docs/DESIGN_SYSTEM.md.
 * Each category provides soft pastel chip backgrounds and high-contrast accent/text colors
 * for both light and dark themes.
 */
enum class EventColor(
    val displayName: String,
    val lightChip: Color,
    val darkChip: Color,
    val lightAccent: Color,
    val darkAccent: Color,
) {
    BLUE(
        displayName = "Blue",
        lightChip = Color(0xFFDBEAFE),
        darkChip = Color(0xFF1E3A5F),
        lightAccent = Color(0xFF1D4ED8),
        darkAccent = Color(0xFF93C5FD),
    ),
    PURPLE(
        displayName = "Purple",
        lightChip = Color(0xFFEDE9FE),
        darkChip = Color(0xFF2D1B4E),
        lightAccent = Color(0xFF7C3AED),
        darkAccent = Color(0xFFC4B5FD),
    ),
    TEAL(
        displayName = "Teal",
        lightChip = Color(0xFFCCFBF1),
        darkChip = Color(0xFF0D3330),
        lightAccent = Color(0xFF0D9488),
        darkAccent = Color(0xFF5EEAD4),
    ),
    AMBER(
        displayName = "Amber",
        lightChip = Color(0xFFFEF3C7),
        darkChip = Color(0xFF451A03),
        lightAccent = Color(0xFFD97706),
        darkAccent = Color(0xFFFCD34D),
    ),
    ROSE(
        displayName = "Rose",
        lightChip = Color(0xFFFFE4E6),
        darkChip = Color(0xFF4C0519),
        lightAccent = Color(0xFFE11D48),
        darkAccent = Color(0xFFFDA4AF),
    ),
    GREEN(
        displayName = "Green",
        lightChip = Color(0xFFDCFCE7),
        darkChip = Color(0xFF052E16),
        lightAccent = Color(0xFF16A34A),
        darkAccent = Color(0xFF86EFAC),
    );

    fun chipColor(isDark: Boolean): Color = if (isDark) darkChip else lightChip

    fun accentColor(isDark: Boolean): Color = if (isDark) darkAccent else lightAccent
}
