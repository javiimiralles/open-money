package com.javiimiralles.openmoney.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.javiimiralles.openmoney.BuildConfig
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onManageRecurring: () -> Unit,
    onManageCategories: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackupUri: (android.net.Uri) -> Unit,
    onExportCsv: () -> Unit,
    onSeedDevData: () -> Unit,
    onClearDevData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var showImportConfirm by remember { mutableStateOf(false) }
    var showSeedConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportBackupUri(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text(text = "Pagos recurrentes", style = typography.displayXs, color = colors.ink)
        OpenMoneyCard {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Text(
                    text = "Crea reglas periódicas de ingresos, gastos o transferencias. Se aplican automáticamente al abrir la app y puedes deshacer el último lote.",
                    style = typography.bodyMd,
                    color = colors.graphite,
                )
                OpenMoneyButton(
                    label = "Gestionar pagos recurrentes",
                    variant = ButtonVariant.Secondary,
                    onClick = onManageRecurring,
                )
            }
        }

        Text(text = "Categorías", style = typography.displayXs, color = colors.ink)
        OpenMoneyCard {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Text(
                    text = "Crea, edita y elimina tus categorías para clasificar los movimientos como prefieras.",
                    style = typography.bodyMd,
                    color = colors.graphite,
                )
                OpenMoneyButton(
                    label = "Gestionar categorías",
                    variant = ButtonVariant.Secondary,
                    onClick = onManageCategories,
                )
            }
        }

        Text(text = "Copia de seguridad y exportación", style = typography.displayXs, color = colors.ink)
        OpenMoneyCard {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Text(
                    text = "Exporta una copia completa de tus datos en JSON para guardarla fuera del móvil, o impórtala para restaurar la app. También puedes exportar tus movimientos a CSV.",
                    style = typography.bodyMd,
                    color = colors.graphite,
                )
                OpenMoneyButton(
                    label = "Exportar copia (JSON)",
                    loading = uiState.backupBusy == BackupBusyAction.EXPORT_JSON,
                    enabled = uiState.backupBusy == null,
                    onClick = onExportBackup,
                )
                OpenMoneyButton(
                    label = "Importar copia (JSON)",
                    variant = ButtonVariant.Tertiary,
                    loading = uiState.backupBusy == BackupBusyAction.IMPORT_JSON,
                    enabled = uiState.backupBusy == null,
                    onClick = { showImportConfirm = true },
                )
                OpenMoneyButton(
                    label = "Exportar movimientos (CSV)",
                    variant = ButtonVariant.Secondary,
                    loading = uiState.backupBusy == BackupBusyAction.EXPORT_CSV,
                    enabled = uiState.backupBusy == null,
                    onClick = onExportCsv,
                )
                if (uiState.backupMessage != null) {
                    Text(text = uiState.backupMessage, style = typography.bodySm, color = colors.positiveDeep)
                }
                if (uiState.backupError != null) {
                    Text(text = uiState.backupError, style = typography.bodySm, color = colors.negativeDarkest)
                }
            }
        }

        if (BuildConfig.DEBUG) {
            Text(text = "Datos de prueba", style = typography.displayXs, color = colors.ink)
            OpenMoneyCard {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                    Text(
                        text = "Genera un año de movimientos, cuentas y reglas de ejemplo para probar la app. Solo visible en desarrollo: «Generar» borra primero los datos actuales y «Borrar» lo deja todo como recién instalado.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                    OpenMoneyButton(
                        label = "Generar datos de prueba",
                        loading = uiState.devBusy == DevDataBusyAction.SEED,
                        enabled = uiState.devBusy == null,
                        onClick = { showSeedConfirm = true },
                    )
                    OpenMoneyButton(
                        label = "Borrar todos los datos",
                        variant = ButtonVariant.Tertiary,
                        loading = uiState.devBusy == DevDataBusyAction.CLEAR,
                        enabled = uiState.devBusy == null,
                        onClick = { showClearConfirm = true },
                    )
                    if (uiState.devMessage != null) {
                        Text(text = uiState.devMessage, style = typography.bodySm, color = colors.positiveDeep)
                    }
                    if (uiState.devError != null) {
                        Text(text = uiState.devError, style = typography.bodySm, color = colors.negativeDarkest)
                    }
                }
            }
        }
    }

    if (showImportConfirm) {
        AlertDialog(
            onDismissRequest = { showImportConfirm = false },
            title = { Text("Importar copia de seguridad") },
            text = { Text("Se reemplazarán todos los datos actuales por los del fichero. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showImportConfirm = false
                        openDocumentLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                ) {
                    Text("Reemplazar datos", color = colors.negativeDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportConfirm = false }) {
                    Text("Cancelar", color = colors.ink)
                }
            },
        )
    }

    if (showSeedConfirm) {
        AlertDialog(
            onDismissRequest = { showSeedConfirm = false },
            title = { Text("Generar datos de prueba") },
            text = { Text("Se borrarán los datos actuales y se crearán cuentas, movimientos y reglas de ejemplo para probar la app.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSeedConfirm = false
                        onSeedDevData()
                    },
                ) {
                    Text("Generar datos", color = colors.negativeDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSeedConfirm = false }) {
                    Text("Cancelar", color = colors.ink)
                }
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Borrar todos los datos") },
            text = { Text("Se eliminarán todas las cuentas, movimientos, reglas y tasas de cambio. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirm = false
                        onClearDevData()
                    },
                ) {
                    Text("Borrar todo", color = colors.negativeDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancelar", color = colors.ink)
                }
            },
        )
    }
}
