---
name: Open Money — Galería Monocroma
description: Quiet, zero-shadow architectural personal finance ledger for native Android in pure gallery white and true OLED carbon.
colors:
  canvas-light: "#ffffff"
  surface-subtle-light: "#f4f4f5"
  surface-elevated-light: "#fafafa"
  border-light: "#e4e4e7"
  border-subtle-light: "#f0f0f2"
  ink-light: "#09090b"
  text-secondary-light: "#52525b"
  text-muted-light: "#5e5e66"
  positive-light: "#15803d"
  positive-subtle-light: "#dcfce7"
  negative-light: "#b91c1c"
  negative-subtle-light: "#fee2e2"
  investment-light: "#2563eb"
  investment-subtle-light: "#dbeafe"
  warning-light: "#b45309"
  warning-subtle-light: "#fef3c7"
  canvas-dark: "#09090b"
  surface-subtle-dark: "#18181b"
  surface-elevated-dark: "#111113"
  border-dark: "#27272a"
  border-subtle-dark: "#1f1f23"
  ink-dark: "#fafafa"
  text-secondary-dark: "#a1a1aa"
  text-muted-dark: "#8e8e98"
  positive-dark: "#4ade80"
  positive-subtle-dark: "#052e16"
  negative-dark: "#f87171"
  negative-subtle-dark: "#450a0a"
  investment-dark: "#60a5fa"
  investment-subtle-dark: "#172554"
  warning-dark: "#fbbf24"
  warning-subtle-dark: "#451a03"
typography:
  display-amount:
    fontFamily: "Inter, sans-serif"
    fontSize: "40sp"
    fontWeight: 600
    lineHeight: 1.1
    letterSpacing: "-1.2sp"
    fontFeature: "tnum"
  display-amount-cents:
    fontFamily: "Inter, sans-serif"
    fontSize: "24sp"
    fontWeight: 500
    lineHeight: 1.17
    letterSpacing: "-0.5sp"
    fontFeature: "tnum"
  headline-amount:
    fontFamily: "Inter, sans-serif"
    fontSize: "30sp"
    fontWeight: 600
    lineHeight: 1.2
    letterSpacing: "-0.8sp"
    fontFeature: "tnum"
  screen-title:
    fontFamily: "Inter, sans-serif"
    fontSize: "22sp"
    fontWeight: 600
    lineHeight: 1.27
    letterSpacing: "-0.4sp"
  top-bar-title:
    fontFamily: "Inter, sans-serif"
    fontSize: "16sp"
    fontWeight: 600
    lineHeight: 1.38
    letterSpacing: "-0.2sp"
  section-title:
    fontFamily: "Inter, sans-serif"
    fontSize: "14sp"
    fontWeight: 600
    lineHeight: 1.43
    letterSpacing: "-0.1sp"
  body-md:
    fontFamily: "Inter, sans-serif"
    fontSize: "15sp"
    fontWeight: 400
    lineHeight: 1.47
  amount-md:
    fontFamily: "Inter, sans-serif"
    fontSize: "15sp"
    fontWeight: 600
    lineHeight: 1.47
    letterSpacing: "-0.2sp"
    fontFeature: "tnum"
  body-sm:
    fontFamily: "Inter, sans-serif"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: 1.46
  caption:
    fontFamily: "Inter, sans-serif"
    fontSize: "12sp"
    fontWeight: 400
    lineHeight: 1.33
  axis-label:
    fontFamily: "Inter, sans-serif"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: 1.27
    fontFeature: "tnum"
rounded:
  none: "0dp"
  xs: "6dp"
  sm: "10dp"
  md: "12dp"
  lg: "14dp"
  xl: "18dp"
  pill: "9999dp"
spacing:
  xxs: "2dp"
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  screen: "20dp"
  xl: "24dp"
  xxl: "32dp"
  xxxl: "48dp"
components:
  button-primary:
    backgroundColor: "{colors.ink-light}"
    textColor: "{colors.canvas-light}"
    typography: "{typography.body-md}"
    rounded: "{rounded.md}"
    padding: "12dp 16dp"
    height: "48dp"
  button-secondary:
    backgroundColor: "{colors.surface-subtle-light}"
    textColor: "{colors.ink-light}"
    typography: "{typography.body-md}"
    rounded: "{rounded.md}"
    padding: "12dp 16dp"
    height: "48dp"
  button-destructive:
    backgroundColor: "{colors.negative-subtle-light}"
    textColor: "{colors.negative-light}"
    typography: "{typography.body-md}"
    rounded: "{rounded.md}"
    padding: "12dp 16dp"
    height: "48dp"
  input-field:
    backgroundColor: "{colors.surface-subtle-light}"
    textColor: "{colors.ink-light}"
    typography: "{typography.body-md}"
    rounded: "{rounded.md}"
    padding: "8dp 12dp"
    height: "48dp"
  tonal-group:
    backgroundColor: "{colors.surface-subtle-light}"
    rounded: "{rounded.lg}"
    padding: "0dp"
  quick-action-primary:
    backgroundColor: "{colors.ink-light}"
    textColor: "{colors.canvas-light}"
    rounded: "{rounded.md}"
    padding: "10dp 4dp"
    height: "56dp"
  nav-pill-active:
    backgroundColor: "{colors.ink-light}"
    textColor: "{colors.canvas-light}"
    rounded: "{rounded.pill}"
---

# Design System: Open Money — Galería Monocroma

## Overview

**Creative North Star: "Galería Monocroma"**

Open Money treats personal finances with the calm precision of a contemporary gallery index paired with architectural accounting. Every screen strips away decorative chrome—no drop shadows, no pastel card clouds, no avatar mascots—so net worth, account balances, and daily movements command the viewport through pure contrast, tabular numeric alignment, and hairline structure.

The system is built natively for Android (Kotlin, Jetpack Compose, Material 3) with full first-class parity between **Pure Gallery Light** and **True OLED Carbon Dark**, adapting automatically to the system appearance and scaling cleanly across Android font sizes.

**Key Characteristics:**
- Pure monochrome architecture (`#ffffff` / `#09090b`) where semantic color appears strictly for cashflow meaning, data series, and subtle user-picked account markers.
- Zero drop shadows across the entire application; hierarchy comes from flat tonal grouping (`#f4f4f5` / `#18181b`) and crisp `1dp` hairline dividers.
- Single disciplined sans-serif family (**Inter** 400/500/600/700) with mandatory tabular lining numerals (`tnum`) on every currency figure.
- Native Material 3 navigation (`NavigationBar` on compact screens, `NavigationRail` at `600dp+`), bottom sheets for filters and pickers, and `48dp` minimum touch targets.

## Colors

A strictly neutral architectural palette with high-contrast ink, muted zinc hierarchy, and restrained semantic tones verified above WCAG AA (`4.5:1`) on both primary canvas and subtle tonal surfaces.

### Primary & Neutral (Light / Dark)
- **Gallery Canvas** (`#ffffff` light / `#09090b` dark): Primary screen ground and continuous hairline-ruled ledger rows.
- **Ash / Zinc Tonal Surface** (`#f4f4f5` light / `#18181b` dark): Flat grouped containers (accounts sheet, settings groups, net balance breakdown, text fields, icon tiles, segmented tracks).
- **Elevated Chrome Surface** (`#fafafa` light / `#111113` dark): Navigation bar/rail, daily ledger group headers, and modal dialogs.
- **Hairline Border** (`#e4e4e7` light / `#27272a` dark): `1dp` structural dividers separating major sections, top/bottom bars, and input edges.
- **Subtle Row Hairline** (`#f0f0f2` light / `#1f1f23` dark): `1dp` inset dividers between continuous movement rows and chart gridlines.
- **Primary Ink** (`#09090b` light / `#fafafa` dark): Primary headlines, currency amounts, primary CTA fills, active navigation pill, and expense figures.
- **Secondary Text** (`#52525b` light / `#a1a1aa` dark): Section actions, field labels, notes preview, and transfer amounts.
- **Muted Text** (`#5e5e66` light / `#8e8e98` dark): Captions, currency decimals, dates, placeholders, and inactive navigation items (`>= 5.4:1` on tonal surfaces in both themes).

### Semantic Cashflow & States (Light / Dark)
- **Positive Emerald** (`#15803d` / `#4ade80`, subtle `#dcfce7` / `#052e16`): Income amounts, positive net totals, active recurring status dots, and income chart series.
- **Negative Crimson** (`#b91c1c` / `#f87171`, subtle `#fee2e2` / `#450a0a`): Negative net totals, validation errors, and destructive actions (`>= 5.2:1` on subtle red and tonal zinc).
- **Investment Cobalt** (`#2563eb` / `#60a5fa`, subtle `#dbeafe` / `#172554`): Investment movements and investment chart series.
- **Warning Amber** (`#b45309` / `#fbbf24`, subtle `#fef3c7` / `#451a03`): Missing manual FX rate notices (`1:1` fallback warnings).

### User Account & Chart Colors
- **Account Indicator Palette (`ACCOUNT_COLORS`)**: `#18181b`, `#2563eb`, `#16a34a`, `#0d9488`, `#7c3aed`, `#d97706`, `#dc2626`, `#64748b`. Legacy saved hex values remain supported and render as `10dp` dots and proportional bar segments rather than full-bleed colored cards.
- **Category Donut Series (`CHART_COLORS`)**: Light/dark adaptive 8-color architectural sequence starting with ink (`#18181b` / `#e4e4e7`), followed by cobalt, emerald, amber, violet, teal, crimson, and slate.

### Named Rules
- **The Monochrome Expense Rule.** Ordinary daily expenses render in primary ink (`#09090b` / `#fafafa`) rather than red; crimson is reserved exclusively for negative net periods, errors, and destructive actions so the ledger stays calm.
- **The Dot-Not-Flood Rule.** User-selected account colors express through `10dp` circular dots and the `5dp` proportional allocation bar beneath net worth, never by flooding entire card backgrounds with bright hues.

## Typography

**Single Family:** Self-hosted **Inter** (`inter_regular.ttf` 400, `inter_medium.ttf` 500, `inter_semibold.ttf` 600, `inter_bold.ttf` 700 in `app/src/main/res/font/`). One neutral grotesque keeps every screen unified across headings, controls, and dense financial figures.

### Hierarchy
- **Display Amount** (600, `40sp` / `44sp`, `-1.2sp` tracking, `tnum`): Integer portion of EUR net worth on the Panel hero.
- **Display Amount Cents** (500, `24sp` / `28sp`, `-0.5sp` tracking, `tnum`, muted ink): Decimal and currency portion of net worth for split-scale scanning.
- **Headline Amount** (600, `30sp` / `36sp`, `-0.8sp` tracking, `tnum`): Period net balance on Stats and hero numeric input on New Movement.
- **Screen Title** (600, `22sp` / `28sp`, `-0.4sp` tracking): Top-level destination titles (`Movimientos`, `Estadísticas`, `Ajustes`).
- **Top Bar Title** (600, `16sp` / `22sp`, `-0.2sp` tracking): App title (`Open Money`), secondary screen bars, bottom-sheet headers, and dialogs.
- **Section Title** (600, `14sp` / `20sp`, `-0.1sp` tracking): Section headers (`Cuentas`, `Últimos movimientos`, `Balance neto`).
- **Body Medium / Amount Medium** (400–600, `15sp` / `22sp`, `tnum` on amounts): Ledger row titles, account names, form inputs, and right-aligned currency columns.
- **Body Small & Caption** (400–600, `12sp`–`13sp`): Metadata subtitles, dates, segmented labels, and uppercase tracked settings group headers (`0.8sp` tracking).
- **Navigation Labels** (400–600, `11sp` / `14sp`, `-0.2sp` tracking, single line): Compact bottom-bar labels engineered to stay untruncated at `1.3x` Android font scale.

### Named Rules
- **The Tabular Right-Rail Rule.** Every monetary figure, percentage, date input, and chart axis uses `fontFeatureSettings = "tnum"` and right-aligns cleanly against the `20dp` trailing margin.

## Layout

- **Screen horizontal gutter:** `20dp` (`Spacing.screen`) across all top-level and secondary screens.
- **Vertical rhythm:** `4dp` base grid (`2`, `4`, `8`, `12`, `16`, `20`, `24`, `32`, `48dp`), with `16dp`–`24dp` separating major sections and `1dp` hairlines anchoring section transitions.
- **Responsive shell:** Compact widths (`< 600dp`) use a bottom Material 3 `NavigationBar`; expanded widths (`>= 600dp`) automatically switch to a leading `NavigationRail` separated by a `1dp` `VerticalDivider`.
- **Edge-to-edge:** `MainActivity` applies dynamic `SystemBarStyle` insets matching `isSystemInDarkTheme()`, while secondary `TopAppBar` instances pass zero extra window insets so parent `Scaffold` insets are never doubled.
- **Touch targets:** All interactive controls enforce `>= 48dp` minimum touch height/width (`Privacy`, `+`, `SegmentedControl` items, `SectionHeader` actions, `OpenMoneyButton`, form fields, and `RecurringNotice` controls).

## Elevation & Depth

**Zero Drop Shadows.** Every surface in Open Money uses `0dp` shadow elevation. Depth and visual separation are communicated strictly through three flat tiers:

1. **Canvas tier** (`#ffffff` / `#09090b`): Full-bleed page ground and continuous ledger rows.
2. **Tonal tier** (`#f4f4f5` / `#18181b`): Grouped sheets (accounts, settings, net breakdown), inputs, icon tiles, and secondary action tiles.
3. **Structural hairline** (`1dp`, `#e4e4e7` / `#27272a`): Crisp boundaries on navigation chrome, major sections, and focused/selected borders (`1.5dp` ink).

### Named Rules
- **The Zero-Shadow Rule.** Never add `shadowElevation` to cards, transaction rows, or buttons; rely on tonal fills and `1dp` hairlines so light and OLED dark themes remain equally crisp.

## Shapes

Restrained architectural corners replace heavy pill-like card radii:
- **Icon tiles & inner badges:** `10dp` (`Radii.sm`)
- **Buttons, text fields, quick-action tiles, account picker cards, segmented tracks:** `12dp` (`Radii.md`)
- **Grouped tonal containers (accounts sheet, settings groups, hero amount input):** `14dp` (`Radii.lg`)
- **Pills & indicators (active navigation pill, allocation bar, account color dots, filter chips):** `9999dp` (`Radii.pill`)

## Components

- **Primary / Secondary / Tertiary / Destructive Buttons (`OpenMoneyButton`):** Quiet architectural blocks (`48dp` min height, `12dp` radius, `0dp` elevation). Primary fills with ink/onInk; Secondary uses subtle tonal fill; Tertiary uses transparent fill with `1dp` hairline border; Destructive uses subtle crimson tint with high-contrast crimson text. Loading renders an inline `18dp` spinner; disabled reduces alpha to `45%`.
- **Quick Actions (`QuickActions`):** 4-column labeled grid (`Gasto`, `Ingreso`, `Inversión`, `Transf.`), `56dp` min height, `12dp` radius. `Gasto` takes the single primary ink fill; the other three sit on subtle tonal tiles so the fastest daily action leads immediately.
- **Account Allocation Bar (`DashboardScreen`):** Signature `5dp` pill bar beneath EUR net worth proportional to positive-balance accounts in their user colors (`2dp` gaps), accompanied by a quiet caption when negative-balance accounts also exist.
- **Grouped Accounts Sheet (`AccountListRow`) & Account Picker (`AccountCardScroller`):** On Panel, accounts live in a single flat tonal container (`14dp` radius) separated by `1dp` inset hairlines with `10dp` color dots and right-aligned tabular balances. On Transaction Form, a full-bleed horizontal scroller (`152dp` width, `20dp` horizontal content padding) ensures the 3rd card visibly peeks, with a `1.5dp` ink border and check badge on selection.
- **Continuous Ledger Row (`TransactionRow`):** Borderless full-width row on canvas (`60dp` min height) with a `38dp` tonal icon tile (`10dp` radius) showing the category Material Icon, category/transfer title, account + date + recurring metadata, optional note line, right-aligned tabular amount, and `1dp` inset hairline divider.
- **Segmented Control (`SegmentedControl`):** Tonal `12dp` track (`3dp` inset padding) with `48dp` min height segments and solid ink/onInk active pill (`10dp` radius).
- **Text, Date & Bottom-Sheet Select Fields (`OpenMoneyTextField`, `DateField`, `SelectField`):** Uniform `48dp` tonal inputs (`12dp` radius) with `1dp` border (`1.5dp` ink on focus, crimson on error). `SelectField` opens a native Material 3 `ModalBottomSheet` with hairline-ruled options and checkmark selection.
- **Charts (`MonthlyBarsChart`, `CategoryDonutChart`):** Compose `Canvas` charts with clean rounded Y-axis ticks (`niceAxisCeiling`), subtle horizontal hairlines, and a `204dp` slim-ring (`18dp` stroke) category donut with tabular center total and hairline legend.
- **Navigation & Notices (`OpenMoneyNavHost`, `RecurringNotice`):** Material 3 `NavigationBar` / `NavigationRail` on elevated chrome with `1dp` border, monochrome ink active pill, `180ms` fade-through transitions, and bottom-anchored inverse-ink undoable recurring notice banner.

## Do's and Don'ts

### Do:
- **Do** design and verify every screen in both pure white (`#ffffff`) light mode and true OLED carbon (`#09090b`) dark mode, plus `1.3x` Android font scaling.
- **Do** apply `fontFeatureSettings = "tnum"` to all currency values, totals, percentages, and chart labels, anchored cleanly to the trailing edge.
- **Do** keep all interactive targets at `48dp` minimum and place list-level `+` actions in the header or `TopAppBar` so floating buttons never obscure right-aligned amounts.
- **Do** express user account colors via `10dp` dots and the `5dp` proportional allocation bar, preserving full hex backup compatibility.
- **Do** use native Material 3 `ModalBottomSheet`, `DatePickerDialog`, `Switch`, `AlertDialog`, and `NavigationBar`/`NavigationRail`.

### Don't:
- **Don't** add drop shadows (`shadowElevation > 0dp`) or nested floating card stacks around individual transaction rows.
- **Don't** flood full account cards with bright background fills or scatter decorative accent colors outside cashflow meaning and chart series.
- **Don't** use `FontWeight.Light` (300) for body copy, mix display fonts like Poppins, or ship unlabeled icon-only action buttons.
- **Don't** reintroduce the legacy avatar/greeting headers or obscure top bars with floating notices.
