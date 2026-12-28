package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private fun typeLabel(type: RecurringRuleType): String = when (type) {
    RecurringRuleType.INCOME -> "Ingreso"
    RecurringRuleType.EXPENSE -> "Gasto"
    RecurringRuleType.TRANSFER -> "Transferencia"
}

private fun frequencyLabel(rule: RecurringRuleWithDetails): String = when (rule.frequency) {
    RecurrenceFrequency.WEEKLY -> "Semanal"
    RecurrenceFrequency.MONTHLY -> "Mensual"
    RecurrenceFrequency.YEARLY -> "Anual"
    RecurrenceFrequency.EVERY_N_DAYS -> "Cada ${rule.intervalDays ?: "?"} días"
}

@Composable
fun RecurringRuleRow(
    rule: RecurringRuleWithDetails,
    onClick: () -> Unit,
    onToggleActive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val shape = RoundedCornerShape(Radii.xl)
    val accountMeta = if (rule.type == RecurringRuleType.TRANSFER) {
        "${rule.accountName} → ${rule.destinationAccountName ?: "?"}"
    } else {
        rule.accountName + (rule.categoryName?.let { " · $it" }.orEmpty())
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.white,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = typeLabel(rule.type),
                    style = typography.bodySmStrong,
                    color = colors.graphite,
                )
                Text(
                    text = formatMoney(rule.amount, rule.currency),
                    style = typography.bodyMdStrong,
                    color = colors.ink,
                )
                Text(
                    text = "${frequencyLabel(rule)} · Próxima: ${formatDateEs(rule.nextExecution)}",
                    style = typography.bodySm,
                    color = colors.graphite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = accountMeta,
                    style = typography.bodySm,
                    color = colors.graphite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!rule.notes.isNullOrBlank()) {
                    Text(
                        text = rule.notes,
                        style = typography.caption.copy(fontStyle = FontStyle.Italic),
                        color = colors.slate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.pill))
                        .background(if (rule.active) colors.infoBannerBg else colors.paper)
                        .then(
                            if (rule.active) {
                                Modifier
                            } else {
                                Modifier.border(1.dp, colors.slate, RoundedCornerShape(Radii.pill))
                            },
                        )
                        .padding(vertical = Spacing.xs, horizontal = Spacing.md),
                ) {
                    Text(
                        text = if (rule.active) "Activa" else "Pausada",
                        style = typography.captionStrong,
                        color = if (rule.active) colors.positiveDeep else colors.graphite,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.pill))
                        .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                        .clickable(onClick = onToggleActive)
                        .semantics {
                            contentDescription = if (rule.active) "Pausar regla" else "Reanudar regla"
                        }
                        .padding(vertical = Spacing.xs, horizontal = Spacing.md),
                ) {
                    Text(
                        text = if (rule.active) "Pausar" else "Reanudar",
                        style = typography.captionStrong,
                        color = colors.ink,
                    )
                }
            }
        }
    }
}
