# Wizhy Calendar — Design System

**Version:** 1.0  
**Date:** 2026-11-28  
**Status:** Proposal — to be implemented in Phase 2

---

## 1. Design Philosophy

Wizhy Calendar's visual language is **premium, minimal, and calm**. It prioritizes clarity and usability over decoration. The design should feel like a trusted tool — polished but never noisy.

**Core principles:**

- **Whitespace is deliberate.** The calendar grid is not crowded.
- **Typography leads.** Information hierarchy is built through type weight, size, and color — not excessive decoration.
- **Color is purposeful.** Color communicates meaning (selected date, today, event categories) — not ornamentation.
- **Motion is subtle.** Transitions are smooth and meaningful, never distracting.
- **Dark mode is first-class.** Not an afterthought. Every component must look equally polished in both themes.

---

## 2. Color System

### 2.1 Semantic Design Tokens

All colors are defined as **design tokens** mapped to Material 3 color roles.

#### Primary Accent: Indigo / Blue-Violet

The primary brand color is a rich indigo that sits between blue and violet — distinctive, professional, and calm.

| Token | Light Mode | Dark Mode | Usage |
|---|---|---|---|
| `primary` | `#4F46E5` (Indigo 600) | `#818CF8` (Indigo 400) | FAB, selected date, primary actions |
| `onPrimary` | `#FFFFFF` | `#1E1B4B` | Text/icons on primary |
| `primaryContainer` | `#E0E7FF` (Indigo 100) | `#312E81` (Indigo 900) | Today highlight, chips |
| `onPrimaryContainer` | `#1E1B4B` | `#C7D2FE` | Text on primary container |

#### Neutral Foundation

| Token | Light Mode | Dark Mode | Usage |
|---|---|---|---|
| `background` | `#F8F9FA` | `#0F0F14` | App background |
| `surface` | `#FFFFFF` | `#1A1A24` | Cards, bottom sheets |
| `surfaceVariant` | `#F1F2F7` | `#252535` | Calendar grid cell backgrounds |
| `outline` | `#C8CACD` | `#44475A` | Grid lines, dividers |
| `outlineVariant` | `#E8E9ED` | `#2E3047` | Subtle separators |

#### Text Colors

| Token | Light Mode | Dark Mode | Usage |
|---|---|---|---|
| `onBackground` | `#0F0F14` | `#F0F0F8` | Primary text |
| `onSurface` | `#1A1A24` | `#E8E8F4` | Body text |
| `onSurfaceVariant` | `#64657A` | `#9899B0` | Secondary / muted text |

#### Semantic

| Token | Light Mode | Dark Mode | Usage |
|---|---|---|---|
| `error` | `#DC2626` | `#F87171` | Validation errors |
| `onError` | `#FFFFFF` | `#450A0A` | Text on error |
| `errorContainer` | `#FEE2E2` | `#7F1D1D` | Error message backgrounds |

---

### 2.2 Event Colors

Six predefined event color categories. Each has light and dark mode variants.

| Key | Name | Light chip | Dark chip | Light text | Dark text |
|---|---|---|---|---|---|
| `BLUE` | Blue | `#DBEAFE` | `#1E3A5F` | `#1D4ED8` | `#93C5FD` |
| `PURPLE` | Purple | `#EDE9FE` | `#2D1B4E` | `#7C3AED` | `#C4B5FD` |
| `TEAL` | Teal | `#CCFBF1` | `#0D3330` | `#0D9488` | `#5EEAD4` |
| `AMBER` | Amber | `#FEF3C7` | `#451A03` | `#D97706` | `#FCD34D` |
| `ROSE` | Rose | `#FFE4E6` | `#4C0519` | `#E11D48` | `#FDA4AF` |
| `GREEN` | Green | `#DCFCE7` | `#052E16` | `#16A34A` | `#86EFAC` |

---

## 3. Typography

Using **Material 3 typography scale** with the system font (Roboto on most Android devices). Font scaling respects the system accessibility setting.

| Role | Weight | Size | Line height | Usage |
|---|---|---|---|---|
| `displaySmall` | 300 | 36sp | 44sp | Large month/year headers |
| `headlineMedium` | 400 | 28sp | 36sp | Screen titles |
| `headlineSmall` | 400 | 24sp | 32sp | Section headers |
| `titleLarge` | 500 | 22sp | 28sp | Event titles in detail view |
| `titleMedium` | 500 | 16sp | 24sp | Calendar name, event titles in list |
| `titleSmall` | 500 | 14sp | 20sp | Day numbers (selected/today) |
| `bodyLarge` | 400 | 16sp | 24sp | Event descriptions |
| `bodyMedium` | 400 | 14sp | 20sp | Event times, secondary info |
| `bodySmall` | 400 | 12sp | 16sp | Event indicators in month cells |
| `labelLarge` | 500 | 14sp | 20sp | Navigation labels, buttons |
| `labelMedium` | 500 | 12sp | 16sp | Chips, tags |
| `labelSmall` | 500 | 11sp | 16sp | Calendar abbreviations (Mon, Tue…) |

---

## 4. Spacing System

Based on a **4dp grid**.

| Token | Value | Usage |
|---|---|---|
| `spacing.xs` | 4dp | Minimum internal padding |
| `spacing.sm` | 8dp | Tight element spacing |
| `spacing.md` | 12dp | Standard element spacing |
| `spacing.lg` | 16dp | Screen edge padding, card padding |
| `spacing.xl` | 24dp | Section separation |
| `spacing.xxl` | 32dp | Large section breaks |
| `spacing.screen` | 16dp | Horizontal screen margin |

---

## 5. Shape System

Material 3 shape scale (rounded corners):

| Token | Radius | Usage |
|---|---|---|
| `shape.extraSmall` | 4dp | Small tags, chips |
| `shape.small` | 8dp | Event blocks in week/day view |
| `shape.medium` | 12dp | Cards, event detail containers |
| `shape.large` | 16dp | Bottom sheets, dialogs |
| `shape.extraLarge` | 28dp | FAB, full-screen sheet top corners |
| `shape.full` | 50% | Circular day cells, avatars |

---

## 6. Elevation and Shadows

Minimal shadow usage. Elevation communicates surface layering, not decoration.

| Component | Elevation |
|---|---|
| Screen background | 0dp |
| Cards | 1dp (Material 3 tonal elevation) |
| Bottom navigation | 2dp |
| FAB | 6dp |
| Bottom sheet | 8dp |
| Dialog | 16dp |

---

## 7. Component Specifications

### 7.1 Month Calendar Grid

```
┌─────────────────────────────────────────────────┐
│  November 2026                        < Today > │  ← Month header + nav
├──────────────────────────────────────────────── │
│  Mon  Tue  Wed  Thu  Fri  Sat  Sun              │  ← Day-of-week header (labelSmall)
│                                                  │
│   30   01   02   03   04   05   06               │
│                  ●                               │  ← Event dot indicator
│   07   08   09   10   11   12   13               │
│            [28]                                  │  ← Selected date (primaryContainer)
│   14   15   16   17   18   19   20               │
│       ●              ●●                          │
│   21   22   23   24   25   26   27               │
│   28   29   30                                   │
└─────────────────────────────────────────────────┘
```

**Day cell anatomy:**
- Today: circular badge in `primaryContainer` / `primary` text
- Selected: circular badge in `primary` / `onPrimary` text
- Other month: `onSurfaceVariant` at 40% alpha
- Event indicators: up to 3 colored dots; "+" label for more
- Touch target: minimum 48×48dp (cells naturally this size or larger)

### 7.2 Event Block (Week/Day View)

- Rounded rectangle (`shape.small`)
- Background: `EventColor.chipColor` (soft pastel)
- Left border accent: 3dp, `EventColor.textColor` (saturated)
- Title: `labelMedium`, `EventColor.textColor`
- Time: `labelSmall`, `EventColor.textColor` at 80% alpha
- Minimum height: 24dp (represents 15-minute blocks)

### 7.3 FAB (Create Event)

- Material 3 `ExtendedFloatingActionButton` on main screens
- Collapses to `FloatingActionButton` on scroll down
- Color: `primary`
- Icon: `+` / Add icon

### 7.4 Bottom Navigation

- 4 items: Calendar, Agenda, Calendars, Settings
- Material 3 `NavigationBar`
- Selected indicator: `primaryContainer`
- Selected icon+label: `onPrimaryContainer`

### 7.5 Event Detail Sheet

- Material 3 `ModalBottomSheet` for quick preview; full screen for editing
- Surface color: `surface`
- Corner: `shape.extraLarge` on top corners

---

## 8. Motion and Animation

| Interaction | Animation |
|---|---|
| Screen transition | Shared element + fade (Navigation Compose default) |
| Month navigation (prev/next) | Horizontal slide, 300ms, `EaseInOut` |
| View switching (Month→Week) | Crossfade, 250ms |
| FAB expand/collapse | Material 3 `AnimatedVisibility` |
| Event creation sheet | Bottom sheet slide up, spring physics |
| Day cell selection | Scale + color pulse, 150ms |
| Event deletion | Swipe to dismiss + fade |

---

## 9. Iconography

Using **Material Symbols** (Rounded variant) throughout.

Key icons:

| Icon | Usage |
|---|---|
| `add` | FAB create event |
| `calendar_month` | Calendar tab |
| `view_agenda` | Agenda tab |
| `event` | Individual event |
| `notifications` | Reminders |
| `repeat` | Recurring |
| `location_on` | Location |
| `edit` | Edit action |
| `delete` | Delete action |
| `search` | Search |
| `settings` | Settings |
| `arrow_back` | Back navigation |
| `chevron_left` / `chevron_right` | Month navigation |
| `today` | Today shortcut |
| `palette` | Color selection |
| `check_circle` | Confirmation |
| `warning` | Error / warning state |

---

## 10. Empty States

Each empty state includes:
- A centered illustration (simple SVG/vector, not a photograph)
- A short title
- A supporting sentence
- An optional call-to-action button

| Screen | Empty title | Supporting text |
|---|---|---|
| Agenda | "Nothing scheduled" | "Tap + to create your first event." |
| Search results | "No results found" | "Try a different keyword." |
| Calendar list | "No calendars" | "Create a calendar to get started." |
| Day view | "Free day" | "No events scheduled for this day." |

---

## 11. Accessibility

- Minimum contrast ratio: 4.5:1 for body text, 3:1 for large text (WCAG AA).
- All interactive elements have semantic content descriptions.
- Event colors are **never** the sole indicator of event meaning (shape and position provide additional context).
- Touch targets: minimum 48×48dp with appropriate padding.
- Focus order: logical, top-to-bottom, left-to-right.
- TalkBack: tested in Phase 9.

---

*Design system is finalized in Phase 2 and updated throughout development.*
