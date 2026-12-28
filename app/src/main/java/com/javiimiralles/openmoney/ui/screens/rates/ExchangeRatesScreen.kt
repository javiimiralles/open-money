package com.javiimiralles.openmoney.ui.screens.rates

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatRate
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeRatesScreen(
    uiState: ExchangeRatesUiState,
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    onSaveRate: (String, String, () -> Unit) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var editingItem by remember { mutableStateOf<ExchangeRateItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "intro") {
            Text(
                text = "Tasas manuales contra EUR usadas para calcular patrimonio neto, presupuestos y estadísticas.",
                style = typography.bodySm,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg),
            )
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
        }

        if (uiState.items.isEmpty() && !uiState.loading) {
            item(key = "empty") {
                Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "No tienes tasas guardadas todavía. Pulsa + para añadir una divisa.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.items, key = { _, item -> item.currency }) { index, item ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 64.dp)
                            .clickable {
                                onClearError()
                                editingItem = item
                            }
                            .padding(horizontal = Spacing.screen, vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            ) {
                                Text(item.currency, style = typography.bodyMdStrong, color = colors.ink)
                                if (item.rateToEur == null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(Radii.pill))
                                            .background(colors.warningSubtle)
                                            .padding(horizontal = Spacing.sm, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = "Sin tasa · 1:1",
                                            style = typography.axisLabel,
                                            color = colors.warning,
                                        )
                                    }
                                }
                            }
                            val subtitle = item.fetchedAt?.take(10)?.let { "Actualizado el ${formatDateEs(it)}" }
                                ?: "Usada en una de tus cuentas"
                            Text(subtitle, style = typography.caption, color = colors.textMuted)
                        }
                        Text(
                            text = item.rateToEur?.let { "1 ${item.currency} = ${formatRate(it)} EUR" } ?: "Configurar",
                            style = typography.amountSm,
                            color = if (item.rateToEur == null) colors.warning else colors.ink,
                        )
                    }
                    if (index < uiState.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Spacing.screen),
                            thickness = Hairline.width,
                            color = colors.borderSubtle,
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet && uiState.availableToAdd.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var currency by remember { mutableStateOf(uiState.availableToAdd.first()) }
        var rateText by remember { mutableStateOf("") }
        RateEditorSheet(
            title = "Añadir divisa",
            currency = currency,
            selectableCurrencies = uiState.availableToAdd,
            onCurrencyChange = { currency = it },
            rateText = rateText,
            onRateTextChange = {
                rateText = it
                onClearError()
            },
            error = uiState.error,
            saving = uiState.saving,
            onDismiss = onDismissAddSheet,
            onSave = { onSaveRate(currency, rateText, onDismissAddSheet) },
            sheetState = sheetState,
        )
    }

    editingItem?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var rateText by remember(item.currency) {
            mutableStateOf(item.rateToEur?.let(::formatRate).orEmpty())
        }
        RateEditorSheet(
            title = "Tasa ${item.currency} → EUR",
            currency = item.currency,
            selectableCurrencies = null,
            onCurrencyChange = {},
            rateText = rateText,
            onRateTextChange = {
                rateText = it
                onClearError()
            },
            error = uiState.error,
            saving = uiState.saving,
            onDismiss = { editingItem = null },
            onSave = { onSaveRate(item.currency, rateText) { editingItem = null } },
            sheetState = sheetState,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RateEditorSheet(
    title: String,
    currency: String,
    selectableCurrencies: List<String>?,
    onCurrencyChange: (String) -> Unit,
    rateText: String,
    onRateTextChange: (String) -> Unit,
    error: String?,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    sheetState: androidx.compose.material3.SheetState,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val parsed = parseAmount(rateText)?.takeIf { it > 0.0 }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.canvas,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.screen)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Text(title, style = typography.topBarTitle, color = colors.ink)
            if (selectableCurrencies != null) {
                SelectField(
                    label = "Divisa",
                    value = currency,
                    options = selectableCurrencies.map { SelectOption(it, it) },
                    onChange = onCurrencyChange,
                )
            }
            OpenMoneyTextField(
                label = "Valor de 1 $currency en EUR",
                value = rateText,
                onValueChange = onRateTextChange,
                placeholder = "0,92",
                keyboardType = KeyboardType.Decimal,
                error = error,
            )
            if (parsed != null) {
                OpenMoneyCard(
                    variant = CardVariant.Tonal,
                    contentPadding = PaddingValues(Spacing.md),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        Text(
                            text = "100 $currency = ${formatMoney(100.0 * parsed, "EUR")}",
                            style = typography.amountSm,
                            color = colors.ink,
                        )
                        Text(
                            text = "1 EUR = ${formatRate(1.0 / parsed)} $currency",
                            style = typography.caption.copy(fontFeatureSettings = "tnum"),
                            color = colors.textMuted,
                        )
                    }
                }
            }
            OpenMoneyButton(label = "Guardar tasa", loading = saving, onClick = onSave)
        }
    }
}
