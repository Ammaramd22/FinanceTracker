package com.techbyte.cashapp.ui.income

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techbyte.cashapp.domain.Income
import com.techbyte.cashapp.domain.IncomeStatus
import com.techbyte.cashapp.ui.components.AppDatePickerDialog
import com.techbyte.cashapp.ui.components.ConfirmDialog
import com.techbyte.cashapp.ui.components.EmptyState
import com.techbyte.cashapp.ui.components.MonthFilterBar
import com.techbyte.cashapp.ui.components.StatusChip
import com.techbyte.cashapp.ui.theme.IncomeGreen
import com.techbyte.cashapp.ui.theme.PendingOrange
import com.techbyte.cashapp.util.Formatters
import java.time.LocalDate

@Composable
fun IncomeScreen(viewModel: IncomeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editor by remember { mutableStateOf<Income?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Income?>(null) }
    var customStart by remember { mutableStateOf(false) }
    var customEnd by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var pendingEnd by remember { mutableStateOf(LocalDate.now()) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add income")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text("Income", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            val month = state.yearMonth
            if (month != null && state.customRange == null) {
                MonthFilterBar(
                    label = Formatters.month(month),
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth
                )
            } else {
                Text(
                    if (state.customRange != null) {
                        "Custom: ${Formatters.date(state.customRange!!.startEpochDay)} – ${Formatters.date(state.customRange!!.endEpochDay)}"
                    } else {
                        "All income"
                    },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Row {
                TextButton(onClick = viewModel::showAll) { Text("All") }
                TextButton(onClick = { customStart = true }) { Text("Custom dates") }
            }
            if (state.items.isEmpty()) {
                EmptyState("No income records for this filter.")
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(state.items, key = { it.id }) { income ->
                        IncomeRow(
                            income = income,
                            onEdit = { editor = income },
                            onDelete = { deleting = income },
                            onToggle = { viewModel.toggleStatus(income) }
                        )
                    }
                }
            }
        }
    }

    if (creating || editor != null) {
        IncomeEditorDialog(
            initial = editor,
            onDismiss = {
                creating = false
                editor = null
            },
            onSave = { id, title, cents, day, note, status ->
                viewModel.save(id, title, cents, day, note, status)
                creating = false
                editor = null
            }
        )
    }
    deleting?.let { income ->
        ConfirmDialog(
            title = "Delete income",
            message = "Delete \"${income.title}\"? This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.delete(income)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
    if (customStart) {
        AppDatePickerDialog(
            initial = pendingStart,
            onDismiss = { customStart = false },
            onConfirm = {
                pendingStart = it
                customStart = false
                customEnd = true
            }
        )
    }
    if (customEnd) {
        AppDatePickerDialog(
            initial = pendingEnd,
            onDismiss = { customEnd = false },
            onConfirm = {
                pendingEnd = it
                customEnd = false
                viewModel.setCustomRange(pendingStart, pendingEnd)
            }
        )
    }
}

@Composable
private fun IncomeRow(
    income: Income,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    val pending = income.status == IncomeStatus.PENDING
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(income.title, fontWeight = FontWeight.Medium)
                Text(Formatters.date(income.dateEpochDay), style = MaterialTheme.typography.bodySmall)
                if (income.note.isNotBlank()) {
                    Text(income.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Text(
                Formatters.money(income.amountCents),
                color = if (pending) PendingOrange else IncomeGreen,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusChip(pending, "Pending", "Received")
            TextButton(onClick = onToggle) { Text(if (pending) "Mark received" else "Mark pending") }
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}

@Composable
private fun IncomeEditorDialog(
    initial: Income?,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long, Long, String, IncomeStatus) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var amount by remember { mutableStateOf(initial?.let { Formatters.centsToInput(it.amountCents) }.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var date by remember { mutableStateOf(initial?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now()) }
    var status by remember { mutableStateOf(initial?.status ?: IncomeStatus.RECEIVED) }
    var pickDate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add income" else "Edit income") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount (LKR)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { pickDate = true }) { Text("Date: ${Formatters.date(date.toEpochDay())}") }
                OutlinedTextField(note, { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = status == IncomeStatus.RECEIVED, onClick = { status = IncomeStatus.RECEIVED })
                    Text("Received")
                    RadioButton(selected = status == IncomeStatus.PENDING, onClick = { status = IncomeStatus.PENDING })
                    Text("Pending")
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = Formatters.parseAmountToCents(amount)
                when {
                    title.isBlank() -> error = "Title is required"
                    cents == null -> error = "Enter a valid amount"
                    else -> onSave(initial?.id ?: 0L, title, cents, date.toEpochDay(), note, status)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
    if (pickDate) {
        AppDatePickerDialog(date, { pickDate = false }) {
            date = it
            pickDate = false
        }
    }
}
