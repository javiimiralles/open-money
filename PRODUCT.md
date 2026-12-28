# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

A single personal user managing their own day-to-day money on an Android phone, in Spanish. Primary moments are quick, often one-handed entry of expenses, income, investments, or transfers right after paying, paired with at-a-glance checks of net worth and account balances throughout the day (in both bright daylight and low-light environments), plus occasional deeper filtering of transaction history and monthly stats review.

## Product Purpose

Open Money is a 100% local, non-commercial personal finance app that gives complete, private control over accounts, multi-currency balances, daily movements, recurring payments, and spending analytics without accounts, cloud sync, or third-party bank connections. Success means recording a movement takes seconds with zero friction, net worth and account balances are immediately legible on launch, and every screen remains calm, fast, and trustworthy.

## Positioning

A private, zero-cloud, zero-noise personal ledger on Android: all data lives exclusively in an on-device SQLite database with portable JSON backups and CSV exports, EUR as the unified reporting currency with manual FX rates, and idempotent foreground catch-up for recurring payments.

## Operating Context

- Used on an Android smartphone (`minSdk = 26`, `targetSdk = 35`) across daylight and night conditions; follows system light/dark appearance automatically as first-class schemes.
- Frequent short sessions (5–20 seconds) to log a payment or check balances in public or on the move, where balance privacy masking matters.
- Periodic review sessions to search/filter transactions by type, account, category, or date range, inspect monthly comparisons and category breakdowns in EUR, manage categories and recurring rules, and export/import JSON backups or CSV files.

## Capabilities and Constraints

- **Native Android stack**: Kotlin, Jetpack Compose, Material 3, single-activity (`MainActivity`), type-safe Navigation Compose, SQLDelight (`open-money.db`).
- **Four top-level destinations**: Panel (Dashboard), Movimientos (Transactions), Estadísticas (Stats), Ajustes (Settings); plus secondary form/management flows for Accounts, Transactions, Categories, and Recurring Rules.
- **Core features to preserve**:
  - Net worth summary in EUR with quick privacy toggle to mask/unmask balances.
  - Multi-currency accounts with customizable user-picked colors, optional identifier, primary account flag, and EUR equivalents (with missing-rate warnings).
  - Four transaction types: income, expense, investment, and two-legged transfer (with editable FX rate for cross-currency transfers).
  - Quick actions from the main surface to log income, expense, investment, or transfer.
  - Infinite-scroll transactions grouped by day with daily totals, search in notes, combined filters (type, account, category, date range), and filtered summary.
  - Stats in EUR: net balance, monthly comparative bars, and expenses-by-category donut chart drawn in Compose `Canvas`, each with period picker (month, 6 months, year, custom range).
  - Foreground recurring payment catch-up with undoable batch notice.
  - JSON backup export/import (`BACKUP_SCHEMA_VERSION = 12` compatibility) and CSV export; debug-only seed/clear tools.
- **Technical & repo constraints**:
  - All UI copy in **Spanish**; all code identifiers and comments in **English**.
  - Icons from `material-icons-extended` mapped by string keys for backup compatibility (no custom SVG assets).
  - No backend, no cloud, no market data, no user authentication.
  - Honor Android edge-to-edge window insets, system Back gesture, system font scaling (`sp`), and 48×48 dp minimum touch targets.

## Brand Commitments

- Name: **Open Money** (personal, private, non-commercial).
- Language & tone: concise, direct, everyday Spanish; functional and understated rather than promotional or gamified.
- User-customizable account colors must remain supported and clearly represented.
- Quick balance masking (privacy toggle) must remain immediately accessible on the main screen.
- The legacy "Maikel" avatar and time-of-day greeting are not commitments and may be removed to prioritize clarity and minimalism.
- User brief direction constraint: radical redesign toward a minimalist finance-app aesthetic with full creative freedom.

## Evidence on Hand

- Existing Android codebase (`app/src/main/java/com/javiimiralles/openmoney/`), 32 seeded Spanish categories (`SeedCategories.kt`), and debug dataset generator (`DevDataGenerator.kt`) providing realistic 1-year financial activity for live verification on Android emulator/device.
- No marketing imagery, no external brand photography, and no third-party bank logos (and none should be fabricated).

## Product Principles

1. **Speed to log, clarity at a glance**: checking total net worth or recording a movement must take minimum taps and zero cognitive friction.
2. **Privacy by default and on demand**: 100% local ownership of financial data, reinforced by one-tap balance masking when checking balances in public.
3. **Calm precision over visual noise**: numbers, currencies, dates, and account distinctions carry the hierarchy; chrome and decoration stay out of the way.
4. **Native Android honesty**: predictable Material 3 navigation, gestures, adaptive light/dark appearance, and readable scaling across system font sizes.

## Accessibility & Inclusion

- First-class light and dark themes following the Android system setting.
- Contrast ≥ 4.5:1 for body text and labels, ≥ 3:1 for large numbers/icons, including dynamically chosen account colors.
- Full support for Android system font scaling (`sp` units, verified at `font_scale = 1.3`) and 48×48 dp minimum touch targets.
