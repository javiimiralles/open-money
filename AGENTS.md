# AGENTS.md — Open Money

Personal (non-commercial) finance app: a 100% local native Android app. No backend, no cloud, no market data.

## Agreed architecture (do not change without asking the owner)
- **Mobile app**: Native Android with **Kotlin + Jetpack Compose + Material 3**, single-activity (`MainActivity`) with type-safe Navigation Compose.
- **Local database**: 100% local SQLite via **SQLDelight** (`open-money.db`). No user accounts or cloud storage.
- **Icons**: Material Icons (`material-icons-extended`), mapped by string keys for backup compatibility. No custom SVG assets.
- **Recurring payments**: processed when the app opens / returns to foreground (idempotent catch-up via `ProcessLifecycleOwner`), not in the background.

## Conventions
- **Languages**:
  - Spec and UI: **Spanish**.
  - **Code: English** (identifiers, function/component names, and any string or message that lives in code).
  - **Comments: minimal and English-only.** Prefer self-documenting code; only comment non-obvious "why" decisions.
  - Commit messages: **English** (consistent with existing history).
- **Code quality**:
  - Reuse existing functions, composables, ViewModels, repositories, and types whenever possible; extract shared logic instead of duplicating it.
  - Small, focused, single-responsibility functions and composables; favor composition over duplication.
  - Keep composables presentational and business logic separated (ViewModels / repositories / domain utils).
- **Build & tests**: Gradle Wrapper (`.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`).
- Single branch `main`; personal project, no PRs or releases.

## Styles
- Follow the visual design system defined in **`DESIGN.md`** (colors, typography, spacing, components, sizing tokens), implemented under `app/src/main/java/com/javiimiralles/openmoney/ui/theme/`.

## Gotchas
- Everything runs on-device in SQLite; there is no backend or cloud of any kind.
- Foreign keys must be enabled explicitly (`setForeignKeyConstraintsEnabled(true)` in `AndroidSqliteDriver.Callback`, `foreign_keys=true` property in `JdbcSqliteDriver` tests).
- `BACKUP_SCHEMA_VERSION` stays at `12` independently of SQLDelight's `Schema.version` so legacy Expo JSON backups import cleanly.
- Avoid `ON CONFLICT DO UPDATE` in `.sq` files for SQLite 3.19 (API 26) compatibility; use `INSERT OR REPLACE`.
- Do not reference `sqlite_sequence` inside `.sq` files.
