package com.javiimiralles.openmoney.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiimiralles.openmoney.BuildConfig
import com.javiimiralles.openmoney.data.model.AppearanceMode
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.SegmentedControl
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val APPEARANCE_OPTIONS = listOf(
    SegmentedOption(AppearanceMode.SYSTEM.label, AppearanceMode.SYSTEM),
    SegmentedOption(AppearanceMode.LIGHT.label, AppearanceMode.LIGHT),
    SegmentedOption(AppearanceMode.DARK.label, AppearanceMode.DARK),
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onManageRecurring: () -> Unit,
    onManageBudgets: () -> Unit,
    onManageGoals: () -> Unit,
    onManageCategories: () -> Unit,
    onManageExchangeRates: () -> Unit,
    onAppearanceModeChange: (AppearanceMode) -> Unit,
    onBalancesHiddenChange: (Boolean) -> Unit,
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
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screen)
            .padding(top = Spacing.md, bottom = Spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Text(
            text = "Ajustes",
            style = typography.screenTitle,
            color = colors.ink,
        )

        SettingsGroup(title = "ORGANIZACIÓN") {
            SettingsActionRow(
                icon = Icons.Rounded.Repeat,
                title = "Pagos recurrentes",
                subtitle = "Reglas periódicas aplicadas al abrir la app",
                onClick = onManageRecurring,
                showChevron = true,
                showDivider = true,
            )
            SettingsActionRow(
                icon = Icons.Rounded.PieChart,
                title = "Presupuestos",
                subtitle = "Límites de gasto mensual por categoría",
                onClick = onManageBudgets,
                showChevron = true,
                showDivider = true,
            )
            SettingsActionRow(
                icon = Icons.Rounded.Savings,
                title = "Metas de ahorro",
                subtitle = "Objetivos de ahorro y seguimiento de progreso",
                onClick = onManageGoals,
                showChevron = true,
                showDivider = true,
            )
            SettingsActionRow(
                icon = Icons.Rounded.Category,
                title = "Categorías",
                subtitle = "Clasificación e iconos de movimientos",
                onClick = onManageCategories,
                showChevron = true,
                showDivider = true,
            )
            SettingsActionRow(
                icon = Icons.Rounded.CurrencyExchange,
                title = "Tipos de cambio",
                subtitle = "Tasas manuales contra EUR",
                onClick = onManageExchangeRates,
                showChevron = true,
                showDivider = false,
            )
        }

        SettingsGroup(title = "APARIENCIA Y PRIVACIDAD") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text("Tema", style = typography.bodyMdMedium, color = colors.ink)
                SegmentedControl(
                    options = APPEARANCE_OPTIONS,
                    value = uiState.appearanceMode,
                    onChange = onAppearanceModeChange,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = Spacing.lg),
                thickness = Hairline.width,
                color = colors.border,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 60.dp)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    Text("Ocultar saldos", style = typography.bodyMdMedium, color = colors.ink)
                    Text(
                        "Enmascara los importes en Panel y detalle de cuenta",
                        style = typography.caption,
                        color = colors.textMuted,
                    )
                }
                Switch(
                    checked = uiState.balancesHidden,
                    onCheckedChange = onBalancesHiddenChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.ink,
                        checkedThumbColor = colors.onInk,
                        uncheckedTrackColor = colors.canvas,
                        uncheckedBorderColor = colors.border,
                        uncheckedThumbColor = colors.textMuted,
                    ),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SettingsGroup(title = "COPIA DE SEGURIDAD Y EXPORTACIÓN") {
                SettingsActionRow(
                    icon = Icons.Rounded.FileUpload,
                    title = "Exportar copia (JSON)",
                    subtitle = "Guarda todos tus datos fuera del móvil",
                    loading = uiState.backupBusy == BackupBusyAction.EXPORT_JSON,
                    enabled = uiState.backupBusy == null,
                    onClick = onExportBackup,
                    showDivider = true,
                )
                SettingsActionRow(
                    icon = Icons.Rounded.FileDownload,
                    title = "Importar copia (JSON)",
                    subtitle = "Restaura un fichero y reemplaza los datos actuales",
                    loading = uiState.backupBusy == BackupBusyAction.IMPORT_JSON,
                    enabled = uiState.backupBusy == null,
                    onClick = { showImportConfirm = true },
                    showDivider = true,
                )
                SettingsActionRow(
                    icon = Icons.Rounded.TableChart,
                    title = "Exportar movimientos (CSV)",
                    subtitle = "Hoja de cálculo con tu historial",
                    loading = uiState.backupBusy == BackupBusyAction.EXPORT_CSV,
                    enabled = uiState.backupBusy == null,
                    onClick = onExportCsv,
                    showDivider = false,
                )
            }
            if (uiState.backupMessage != null) {
                FeedbackBanner(text = uiState.backupMessage, isError = false)
            }
            if (uiState.backupError != null) {
                FeedbackBanner(text = uiState.backupError, isError = true)
            }
        }

        if (BuildConfig.DEBUG) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SettingsGroup(title = "DESARROLLO") {
                    SettingsActionRow(
                        icon = Icons.Rounded.Science,
                        title = "Generar datos de prueba",
                        subtitle = "Crea un año de ejemplo borrando lo actual",
                        loading = uiState.devBusy == DevDataBusyAction.SEED,
                        enabled = uiState.devBusy == null,
                        onClick = { showSeedConfirm = true },
                        showDivider = true,
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        title = "Borrar todos los datos",
                        subtitle = "Deja la aplicación como recién instalada",
                        destructive = true,
                        loading = uiState.devBusy == DevDataBusyAction.CLEAR,
                        enabled = uiState.devBusy == null,
                        onClick = { showClearConfirm = true },
                        showDivider = false,
                    )
                }
                if (uiState.devMessage != null) {
                    FeedbackBanner(text = uiState.devMessage, isError = false)
                }
                if (uiState.devError != null) {
                    FeedbackBanner(text = uiState.devError, isError = true)
                }
            }
        }
    }

    if (showImportConfirm) {
        ConfirmDialog(
            title = "Importar copia de seguridad",
            body = "Se reemplazarán todos los datos actuales por los del fichero. Esta acción no se puede deshacer.",
            confirmLabel = "Reemplazar datos",
            onConfirm = {
                showImportConfirm = false
                openDocumentLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onDismiss = { showImportConfirm = false },
        )
    }

    if (showSeedConfirm) {
        ConfirmDialog(
            title = "Generar datos de prueba",
            body = "Se borrarán los datos actuales y se crearán cuentas, movimientos y reglas de ejemplo para probar la app.",
            confirmLabel = "Generar datos",
            onConfirm = {
                showSeedConfirm = false
                onSeedDevData()
            },
            onDismiss = { showSeedConfirm = false },
        )
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "Borrar todos los datos",
            body = "Se eliminarán todas las cuentas, movimientos, reglas y tasas de cambio. Esta acción no se puede deshacer.",
            confirmLabel = "Borrar todo",
            onConfirm = {
                showClearConfirm = false
                onClearDevData()
            },
            onDismiss = { showClearConfirm = false },
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = title,
            style = typography.captionStrong.copy(letterSpacing = 0.8.sp),
            color = colors.textMuted,
            modifier = Modifier.padding(horizontal = Spacing.xs),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radii.lg),
            color = colors.surfaceSubtle,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showChevron: Boolean = false,
    destructive: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    showDivider: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val titleColor = if (destructive) colors.negative else colors.ink
    val iconTint = if (destructive) colors.negative else colors.ink

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .alpha(if (enabled || loading) 1f else 0.5f)
                .clickable(enabled = enabled && !loading, onClick = onClick)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(Radii.sm))
                    .background(if (destructive) colors.negativeSubtle else colors.canvas),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(text = title, style = typography.bodyMdMedium, color = titleColor)
                Text(text = subtitle, style = typography.caption, color = colors.textMuted)
            }
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.ink,
                )
            } else if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = Spacing.lg),
                thickness = Hairline.width,
                color = colors.border,
            )
        }
    }
}

@Composable
private fun FeedbackBanner(text: String, isError: Boolean) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    OpenMoneyCard(
        variant = CardVariant.Tonal,
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
    ) {
        Text(
            text = text,
            style = typography.captionMedium,
            color = if (isError) colors.negative else colors.positive,
        )
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        titleContentColor = colors.ink,
        textContentColor = colors.textSecondary,
        title = { Text(title, style = typography.topBarTitle) },
        text = { Text(body, style = typography.bodySm) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, style = typography.bodySmStrong, color = colors.negative)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", style = typography.bodySmMedium, color = colors.textSecondary)
            }
        },
    )
}
