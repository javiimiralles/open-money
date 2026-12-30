# Open Money

<img width="3840" height="2880" alt="image" src="https://github.com/user-attachments/assets/3828b038-c736-48e7-b784-8c2b6550ce35" />

App personal de finanzas (uso personal, no comercial). App Android nativa 100% local: sin backend, sin cuentas de usuario, sin nube y sin datos de mercado. Todos tus datos viven en SQLite dentro del móvil.

## En qué consiste

Open Money sirve para llevar el control del dinero del día a día:

- **Panel principal**: patrimonio neto en EUR, cuentas con su saldo y últimos movimientos, con acciones rápidas para registrar ingresos, gastos, inversiones y transferencias.
- **Cuentas**: nombre libre + identificador opcional, divisa (EUR por defecto), saldo inicial, color personalizable y marca de cuenta principal.
- **Movimientos**: ingresos, gastos, inversiones y transferencias entre cuentas propias. Lista agrupada por día con total diario, scroll infinito, filtros combinados y búsqueda en notas, con resumen de resultados y suma neta.
- **Transferencias**: una sola entidad con dos patas (origen/destino) y soporte multidivisa con tasa de cambio editable.
- **Categorías**: catálogo base en español (32 categorías: 6 ingresos, 20 gastos, 6 inversiones) con iconos de Material Icons. CRUD completo.
- **Multidivisa**: cuentas en cualquier divisa, EUR como moneda base fija. Tipos de cambio manuales contra EUR. Todos los agregados se convierten a EUR.
- **Pagos recurrentes**: reglas de ingreso/gasto/transferencia (semanal, mensual con `anchor_day`, anual o cada N días). Se procesan al abrir la app o volver a primer plano (catch-up idempotente) con aviso y opción de deshacer el lote.
- **Estadísticas**: balance neto por periodo (mes / 6 meses / año / rango personalizado), barras mensuales y desglose por categoría (donut) dibujados con Compose `Canvas`, todo en EUR.
- **Copia de seguridad**: exportar copia completa en JSON, importar copia en JSON (compatible con copias anteriores de Expo v1–v12, validada en memoria antes de escribir) y exportar movimientos a CSV.
- **Datos de prueba** (solo builds debug): generar un dataset ficticio o borrar todos los datos desde Ajustes.

## Arquitectura y stack

- **Android nativo**: Kotlin + Jetpack Compose + Material 3 (`minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`).
- **Navegación**: Navigation Compose con rutas tipadas (`@Serializable`).
- **Base de datos**: SQLite local vía **SQLDelight** (`open-money.db`, foreign keys habilitadas).
- **Iconos**: `material-icons-extended` (R8 habilitado en release para descartar iconos no usados).
- **Tipografía**: Poppins SemiBold y Inter Light/Regular/SemiBold empaquetadas en `res/font/`.
- **Tests**: JUnit 4 + SQLDelight JDBC in-memory SQLite (`sqlite-driver`).
- **Compatibilidad de backups**: `BACKUP_SCHEMA_VERSION = 12` (formato `backupVersion: 1`, `app: "open-money"`).

## Estructura del proyecto

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/javiimiralles/openmoney/
│       │   │   ├── data/        # db (DatabaseFactory, SeedCategories), model, repository
│       │   │   ├── domain/      # Utilidades puras, BackupFormat, CsvExporter, RecurringEngine, DevDataGenerator
│       │   │   ├── platform/    # FileShareHelper (FileProvider + SAF)
│       │   │   └── ui/          # theme, icons, components, navigation, screens
│       │   ├── res/             # Fuentes, iconos de app, splash, file_paths.xml
│       │   └── sqldelight/      # Esquema y queries SQL (Account, Category, Transaction, RecurringRule, ExchangeRate, Setting)
│       └── test/                # Tests unitarios JVM (dominio, repositorios, tema e iconos)
├── gradle/libs.versions.toml    # Catálogo de versiones
├── .specifications/             # Especificación funcional
└── DESIGN.md                    # Sistema de diseño
```

## Requisitos

- JDK 17 o superior
- Android Studio o Android SDK (`platforms;android-35`, `build-tools;35.0.0`) configurado en `ANDROID_HOME` / `local.properties`

## Comandos principales (Windows / PowerShell)

```powershell
# Ejecutar todos los tests unitarios JVM
.\gradlew.bat testDebugUnitTest

# Compilar APK debug
.\gradlew.bat assembleDebug

# Análisis lint debug
.\gradlew.bat lintDebug
```

El APK debug generado queda en `app\build\outputs\apk\debug\app-debug.apk`.
