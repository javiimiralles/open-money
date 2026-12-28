package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatRelativeDaysEs
import com.javiimiralles.openmoney.domain.todayIso
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing
import java.time.LocalDate
import java.time.temporal.ChronoUnit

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
    showDivider: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val accountMeta = if (rule.type == RecurringRuleType.TRANSFER) {
        "${rule.accountName} → ${rule.destinationAccountName ?: "?"}"
    } else {
        rule.accountName + (rule.categoryName?.let { " · $it" }.orEmpty())
    }
    val amountColor = when (rule.type) {
        RecurringRuleType.INCOME -> colors.positive
        RecurringRuleType.EXPENSE -> colors.ink
        RecurringRuleType.TRANSFER -> colors.textSecondary
    }
    val formattedAmount = when (rule.type) {
        RecurringRuleType.INCOME -> "+${formatMoney(rule.amount, rule.currency)}"
        RecurringRuleType.EXPENSE -> formatMoney(-rule.amount, rule.currency)
        RecurringRuleType.TRANSFER -> formatMoney(rule.amount, rule.currency)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 72.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.screen, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (rule.active) 1f else 0.55f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (rule.active) colors.positive else colors.textMuted),
                    )
                    Text(
                        text = accountMeta,
                        style = typography.bodyMdMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val daysTag = runCatching {
                    val days = ChronoUnit.DAYS.between(
                        LocalDate.parse(todayIso()),
                        LocalDate.parse(rule.nextExecution),
                    ).toInt()
                    formatRelativeDaysEs(days)
                }.getOrNull()
                val scheduleText = buildString {
                    append(typeLabel(rule.type))
                    append(" · ")
                    append(frequencyLabel(rule))
                    append(" · Próx. ")
                    append(formatDateEs(rule.nextExecution))
                    if (rule.active && daysTag != null) {
                        append(" (")
                        append(daysTag)
                        append(")")
                    }
                }
                Text(
                    text = scheduleText,
                    style = typography.caption,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!rule.notes.isNullOrBlank()) {
                    Text(
                        text = rule.notes,
                        style = typography.caption,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = formattedAmount,
                    style = typography.amountMd,
                    color = if (rule.active) amountColor else colors.textMuted,
                    maxLines = 1,
                )
                Switch(
                    checked = rule.active,
                    onCheckedChange = { onToggleActive() },
                    modifier = Modifier.semantics {
                        contentDescription = if (rule.active) "Pausar regla" else "Reanudar regla"
                    },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.ink,
                        checkedThumbColor = colors.onInk,
                        uncheckedTrackColor = colors.surfaceSubtle,
                        uncheckedBorderColor = colors.border,
                        uncheckedThumbColor = colors.textMuted,
                    ),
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
