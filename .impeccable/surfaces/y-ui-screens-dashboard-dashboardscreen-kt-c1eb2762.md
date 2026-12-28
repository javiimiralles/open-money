---
version: 1
slug: "y-ui-screens-dashboard-dashboardscreen-kt-c1eb2762"
primary_target: "app/src/main/java/com/javiimiralles/openmoney/ui/screens/dashboard/DashboardScreen.kt"
related_targets: ["app/src/main/java/com/javiimiralles/openmoney/ui/theme/Theme.kt","app/src/main/java/com/javiimiralles/openmoney/ui/navigation/OpenMoneyNavHost.kt"]
---

# Surface Brief — Open Money Android App

- **Scope:** Full native Android app (`app/src/main/java/com/javiimiralles/openmoney/ui/theme/`, `ui/components/`, `ui/navigation/`, `ui/screens/`)
- **Mode:** operate
- **Audience:** Personal single user on Android managing daily finances in Spanish, on the move and at home, in light and dark system themes.
- **Job:** Check net worth and multi-currency account balances at a glance (with quick privacy masking), record movements in seconds, search/filter daily transaction history, inspect monthly/category EUR statistics, and manage accounts, categories, recurring rules, and local backups.
- **Constraints:** Native Android Kotlin + Jetpack Compose + Material 3; 100% local SQLite; Spanish UI copy, English code; `material-icons-extended`; preserve customizable account colors, privacy toggle, all existing features and unit tests; first-class light and dark themes; edge-to-edge insets; 48dp touch targets; `sp` font scaling verified at 1.3x; remove legacy Maikel avatar and greeting.

## Direction contract

- **THESIS:** Galería Monocroma — a quiet, zero-shadow architectural finance ledger in pure gallery white and true OLED carbon where tabular numerals, hairline rules, and flat tonal zoning carry the entire hierarchy, refusing the category rut of drop-shadowed floating card stacks, unlabeled icon bubbles, and garish full-bleed pastel account cards.
- **OWN-WORLD:** Pure gallery white `#FFFFFF` + pale ash `#F4F4F5` (light) and true OLED carbon `#09090B` + zinc `#18181B` (dark); 1dp hairline rules `#E4E4E7` / `#27272A`; ink `#09090B` / `#FAFAFA` with muted zinc secondary text `#71717A` / `#A1A1AA`; single disciplined sans (`Inter` 400/500/600 with `tnum` tabular numerals on every currency amount); restrained semantic emerald (`#15803D` / `#4ADE80`), crimson (`#DC2626` / `#F87171`), and investment blue (`#2563EB` / `#60A5FA`) reserved strictly for cashflow direction and chart series; user account colors expressed via crisp indicator dots and a proportional net-worth allocation bar.
- **STORY:** On launch the user reads their EUR net worth (or masks it in one tap), sees every account's balance and share cleanly distinguished by its user color, scans recent movements with right-aligned tabular amounts and category icons, and logs a new expense, income, investment, or transfer in one tap — across light and dark mode with calm precision.
- **FIRST VIEWPORT:** Minimal 56dp top bar (`Open Money` + 48dp privacy icon button), hairline-bounded net worth header in split-scale tabular typography (`40sp` integer + `24sp` muted decimals) above a 5dp proportional account color bar and 4 labeled action tiles (`Gasto` primary ink fill, `Ingreso`, `Inversión`, `Transf.` tonal), followed by a flat tonal grouped accounts container (color dots, primary star badge, right-aligned balances, `+ Añadir` header action) and a continuous hairline-ruled recent movements list above a Material 3 NavigationBar with monochrome pill indicator.
- **FORM:** Galería Monocroma (grounded candidate #6 of 7), `seed:39524ca2c2687f1a`. Raised with strict right-rail tabular alignment (`ikeda-datamatics`), unmistakable active-state clarity (`aww2-zoo-gardens-guide-map`), weight/value-driven hierarchy (`rw-timetable-slide-rack`), right-margin numeric anchoring (`vernacular-ephemera-cassette-j-card`), and compact vertical scan density (`pop-culture-shelf-doujin-event-catalog`).
- **FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
