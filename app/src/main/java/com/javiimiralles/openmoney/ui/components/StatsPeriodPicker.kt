package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun StatsPeriodPicker(
    options: List<SegmentedOption<StatsPeriod>>,
    period: StatsPeriod,
    onPeriodChange: (StatsPeriod) -> Unit,
    customRange: StatsPeriodRange,
    onCustomRangeChange: (StatsPeriodRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SegmentedControl(
            options = options,
            value = period,
            onChange = onPeriodChange,
        )
        if (period == StatsPeriod.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                DateField(
                    label = "Desde",
                    value = customRange.fromDate,
                    clearable = false,
                    onChange = { iso ->
                        if (iso != null) onCustomRangeChange(customRange.copy(fromDate = iso))
                    },
                    modifier = Modifier.weight(1f),
                )
                DateField(
                    label = "Hasta",
                    value = customRange.toDate,
                    clearable = false,
                    onChange = { iso ->
                        if (iso != null) onCustomRangeChange(customRange.copy(toDate = iso))
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
