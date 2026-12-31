package com.techbyte.cashapp.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techbyte.cashapp.domain.LedgerItem
import com.techbyte.cashapp.ui.components.AppDatePickerDialog
import com.techbyte.cashapp.ui.components.EmptyState
import com.techbyte.cashapp.ui.components.MonthFilterBar
import com.techbyte.cashapp.ui.components.StatusChip
import com.techbyte.cashapp.ui.components.SummaryCard
import com.techbyte.cashapp.ui.components.TwoColumn
import com.techbyte.cashapp.ui.theme.ExpenseRed
import com.techbyte.cashapp.ui.theme.IncomeGreen
import com.techbyte.cashapp.ui.theme.PendingOrange
import com.techbyte.cashapp.util.Formatters

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pickStart by remember { mutableStateOf(false) }
    var pickEnd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Available balance is all-time and does not change with month filters.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        item {
            SummaryCard(
                title = "Available balance",
                value = Formatters.money(state.balances.availableBalanceCents),
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            SummaryCard(
                title = "Projected balance",
                value = Formatters.money(state.balances.projectedBalanceCents),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.filterMode == FilterMode.MONTH,
                    onClick = viewModel::showMonthFilter,
                    label = { Text("Monthly") }
                )
                FilterChip(
                    selected = state.filterMode == FilterMode.CUSTOM,
                    onClick = viewModel::showCustomFilter,
                    label = { Text("Custom dates") }
                )
            }
        }
        item {
            if (state.filterMode == FilterMode.MONTH) {
                MonthFilterBar(
                    label = Formatters.month(state.yearMonth),
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth
                )
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { pickStart = true }) {
                        Text("From ${Formatters.date(state.customStart.toEpochDay())}")
                    }
                    TextButton(onClick = { pickEnd = true }) {
                        Text("To ${Formatters.date(state.customEnd.toEpochDay())}")
                    }
                }
            }
        }
        item {
            TwoColumn(
                left = {
                    SummaryCard("Period income", Formatters.money(state.period.incomeCents), IncomeGreen, Modifier.fillMaxWidth())
                },
                right = {
                    SummaryCard("Period expenses", Formatters.money(state.period.expenseCents), ExpenseRed, Modifier.fillMaxWidth())
                }
            )
        }
        item {
            TwoColumn(
                left = {
                    SummaryCard("Pending income", Formatters.money(state.balances.pendingIncomeCents), PendingOrange, Modifier.fillMaxWidth())
                },
                right = {
                    SummaryCard("Pending expenses", Formatters.money(state.balances.pendingExpenseCents), PendingOrange, Modifier.fillMaxWidth())
                }
            )
        }
        item {
            Text("Recent transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (state.recent.isEmpty()) {
            item { EmptyState("No transactions in this period.") }
        } else {
            items(state.recent, key = { item ->
                when (item) {
                    is LedgerItem.IncomeItem -> "i-${item.id}"
                    is LedgerItem.ExpenseItem -> "e-${item.id}"
                }
            }) { item ->
                RecentRow(item)
            }
        }
    }

    if (pickStart) {
        AppDatePickerDialog(
            initial = state.customStart,
            onDismiss = { pickStart = false },
            onConfirm = {
                viewModel.setCustomStart(it)
                pickStart = false
            }
        )
    }
    if (pickEnd) {
        AppDatePickerDialog(
            initial = state.customEnd,
            onDismiss = { pickEnd = false },
            onConfirm = {
                viewModel.setCustomEnd(it)
                pickEnd = false
            }
        )
    }
}

@Composable
private fun RecentRow(item: LedgerItem) {
    val isIncome = item is LedgerItem.IncomeItem
    val amountColor = when {
        item.pending -> PendingOrange
        isIncome -> IncomeGreen
        else -> ExpenseRed
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.title, fontWeight = FontWeight.Medium)
            Text(
                "${if (isIncome) "Income" else "Expense"} · ${Formatters.date(item.dateEpochDay)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            StatusChip(
                pending = item.pending,
                pendingLabel = "Pending",
                doneLabel = if (isIncome) "Received" else "Paid"
            )
        }
        Text(
            (if (isIncome) "+" else "-") + Formatters.money(item.amountCents),
            color = amountColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
