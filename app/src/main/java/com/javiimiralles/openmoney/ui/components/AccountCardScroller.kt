package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.ui.theme.Spacing

val ACCOUNT_CARD_WIDTH = 152.dp

@Composable
fun AccountCardScroller(
    accounts: List<AccountListItem>,
    onAccountClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    selectedId: Long? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onAddAccount: (() -> Unit)? = null,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm + 2.dp),
    ) {
        items(accounts, key = { it.id }) { account ->
            AccountCard(
                account = account,
                onClick = { onAccountClick(account.id) },
                hidden = hidden,
                selected = account.id == selectedId,
                modifier = Modifier.width(ACCOUNT_CARD_WIDTH),
            )
        }
        if (onAddAccount != null) {
            item(key = "add-account") {
                AddAccountCard(
                    onClick = onAddAccount,
                    modifier = Modifier.width(ACCOUNT_CARD_WIDTH),
                )
            }
        }
    }
}
