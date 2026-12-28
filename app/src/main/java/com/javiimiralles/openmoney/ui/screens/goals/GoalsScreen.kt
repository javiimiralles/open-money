package com.javiimiralles.openmoney.ui.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.GoalProgressItem
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyProgressBar
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SegmentedControl
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import kotlin.math.roundToInt

private val GOAL_TABS = listOf(
    SegmentedOption(GoalsFilterTab.ACTIVE.label, GoalsFilterTab.ACTIVE),
    SegmentedOption(GoalsFilterTab.COMPLETED.label, GoalsFilterTab.COMPLETED),
)

private val CONTRIBUTE_MODES = listOf(
    SegmentedOption("+ Aportar", true),
    SegmentedOption("− Retirar", false),
)

private val QUICK_AMOUNTS = listOf("50", "100", "250", "500")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    uiState: GoalsUiState,
    onTabChange: (GoalsFilterTab) -> Unit,
    onGoalClick: (Long) -> Unit,
    onAddGoal: () -> Unit,
    onTransferClick: () -> Unit,
    onAdjustGoal: (GoalProgressItem, String, Boolean, () -> Unit) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var contributingGoal by remember { mutableStateOf<GoalProgressItem?>(null) }

    val displayed = if (uiState.tab == GoalsFilterTab.ACTIVE) {
        uiState.activeItems
    } else {
        uiState.completedItems
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                if (uiState.summary.totalTargetEur > 0.0) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                                    Text("Ahorro acumulado · EUR", style = typography.caption, color = colors.textMuted)
                                    Text(
                                        text = formatMoney(uiState.summary.totalSavedEur, "EUR"),
                                        style = typography.headlineAmount,
                                        color = colors.ink,
                                    )
                                }
                                Text(
                                    text = "de ${formatMoney(uiState.summary.totalTargetEur, "EUR")}",
                                    style = typography.captionMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.textSecondary,
                                )
                            }
                            OpenMoneyProgressBar(
                                progress = uiState.summary.overallProgress.toFloat(),
                                height = 8.dp,
                                fillColor = if (uiState.summary.overallProgress >= 1.0) colors.positive else colors.ink,
                            )
                        }
                    }
                }
                SegmentedControl(
                    options = GOAL_TABS,
                    value = uiState.tab,
                    onChange = onTabChange,
                )
            }
        }

        if (displayed.isEmpty() && !uiState.loading) {
            item(key = "empty") {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = if (uiState.tab == GoalsFilterTab.ACTIVE) {
                                "No tienes metas de ahorro activas. Crea un objetivo para seguir tu progreso."
                            } else {
                                "Aún no has completado ni archivado ninguna meta."
                            },
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                    if (uiState.tab == GoalsFilterTab.ACTIVE) {
                        OpenMoneyButton(label = "Nueva meta", onClick = onAddGoal)
                    }
                }
            }
        } else {
            itemsIndexed(displayed, key = { _, item -> item.goal.id }) { index, item ->
                GoalListRow(
                    item = item,
                    onClick = { onGoalClick(item.goal.id) },
                    onPrimaryAction = {
                        if (item.isLinkedAccount) {
                            onTransferClick()
                        } else {
                            onClearError()
                            contributingGoal = item
                        }
                    },
                    showDivider = index < displayed.lastIndex,
                )
            }
        }
    }

    contributingGoal?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var isDeposit by remember { mutableStateOf(true) }
        var amountText by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { contributingGoal = null },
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
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(item.goal.name, style = typography.topBarTitle, color = colors.ink)
                    Text(
                        text = "${formatMoney(item.currentEur, "EUR")} de ${formatMoney(item.targetEur, "EUR")}",
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textMuted,
                    )
                }
                SegmentedControl(
                    options = CONTRIBUTE_MODES,
                    value = isDeposit,
                    onChange = { isDeposit = it },
                )
                OpenMoneyTextField(
                    label = "Importe (EUR)",
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        onClearError()
                    },
                    placeholder = "0,00",
                    keyboardType = KeyboardType.Decimal,
                    error = uiState.contributionError,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    QUICK_AMOUNTS.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(Radii.md))
                                .background(colors.surfaceSubtle)
                                .border(Hairline.width, colors.border, RoundedCornerShape(Radii.md))
                                .clickable {
                                    amountText = preset
                                    onClearError()
                                }
                                .padding(vertical = Spacing.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${if (isDeposit) "+" else "−"}$preset €",
                                style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                                color = colors.ink,
                            )
                        }
                    }
                }
                OpenMoneyButton(
                    label = if (isDeposit) "Registrar aportación" else "Registrar retirada",
                    loading = uiState.updating,
                    onClick = {
                        onAdjustGoal(item, amountText, isDeposit) { contributingGoal = null }
                    },
                )
            }
        }
    }
}

@Composable
private fun GoalListRow(
    item: GoalProgressItem,
    onClick: () -> Unit,
    onPrimaryAction: () -> Unit,
    showDivider: Boolean,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val accent = item.goal.color?.let(::parseComposeColor) ?: colors.ink
    val barColor = if (item.isCompleted) colors.positive else accent

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(Radii.sm))
                        .background(colors.surfaceSubtle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = resolveCategoryIcon(item.goal.icon ?: "piggy-bank"),
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accent),
                        )
                        Text(
                            text = item.goal.name,
                            style = typography.bodyMdMedium,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val subtitle = buildString {
                        if (item.isLinkedAccount && item.goal.linkedAccountName != null) {
                            append("Vinculada · ${item.goal.linkedAccountName}")
                        } else {
                            append("Seguimiento manual")
                        }
                        if (!item.goal.targetDate.isNullOrBlank()) {
                            append(" · ${formatDateEs(item.goal.targetDate)}")
                        }
                    }
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(
                        text = formatMoney(item.currentEur, "EUR"),
                        style = typography.amountSm,
                        color = if (item.isCompleted) colors.positive else colors.ink,
                    )
                    Text(
                        text = "de ${formatMoney(item.targetEur, "EUR")}",
                        style = typography.axisLabel,
                        color = colors.textMuted,
                    )
                }
            }

            OpenMoneyProgressBar(
                progress = item.progress.toFloat(),
                height = 7.dp,
                fillColor = barColor,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val paceText = when {
                    item.isCompleted -> "¡Meta alcanzada!"
                    item.requiredMonthlyEur != null -> "Necesitas ${formatMoney(item.requiredMonthlyEur, "EUR")}/mes"
                    else -> "Faltan ${formatMoney(item.remainingEur, "EUR")}"
                }
                Text(
                    text = "${(item.progress * 100.0).roundToInt()} % · $paceText",
                    style = typography.caption.copy(fontFeatureSettings = "tnum"),
                    color = if (item.isCompleted) colors.positive else colors.textSecondary,
                )
            }

            if (!item.isCompleted && !item.goal.archived) {
                OpenMoneyButton(
                    label = if (item.isLinkedAccount) "Transferir a esta cuenta" else "Aportar / Retirar",
                    variant = ButtonVariant.Secondary,
                    onClick = onPrimaryAction,
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = Spacing.screen),
                thickness = Hairline.width,
                color = colors.borderSubtle,
            )
        }
    }
}
