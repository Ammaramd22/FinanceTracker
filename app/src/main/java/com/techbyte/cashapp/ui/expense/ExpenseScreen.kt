package com.techbyte.cashapp.ui.expense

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techbyte.cashapp.domain.Category
import com.techbyte.cashapp.domain.Expense
import com.techbyte.cashapp.domain.ExpenseStatus
import com.techbyte.cashapp.ui.components.AppDatePickerDialog
import com.techbyte.cashapp.ui.components.ConfirmDialog
import com.techbyte.cashapp.ui.components.EmptyState
import com.techbyte.cashapp.ui.components.MonthFilterBar
import com.techbyte.cashapp.ui.components.StatusChip
import com.techbyte.cashapp.ui.theme.ExpenseRed
import com.techbyte.cashapp.ui.theme.PendingOrange
import com.techbyte.cashapp.util.Formatters
import java.time.LocalDate

@Composable
fun ExpenseScreen(viewModel: ExpenseViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editor by remember { mutableStateOf<Expense?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Expense?>(null) }
    var manageCategories by remember { mutableStateOf(false) }
    var customStart by remember { mutableStateOf(false) }
    var customEnd by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var pendingEnd by remember { mutableStateOf(LocalDate.now()) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add expense")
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
            Text("Expenses", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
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
                        "All expenses"
                    },
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            Row {
                TextButton(onClick = viewModel::showAll) { Text("All") }
                TextButton(onClick = { customStart = true }) { Text("Custom dates") }
                TextButton(onClick = { manageCategories = true }) { Text("Categories") }
            }
            if (state.items.isEmpty()) {
                EmptyState("No expense records for this filter.")
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(state.items, key = { it.id }) { expense ->
                        ExpenseRow(
                            expense = expense,
                            onEdit = { editor = expense },
                            onDelete = { deleting = expense },
                            onToggle = { viewModel.toggleStatus(expense) }
                        )
                    }
                }
            }
        }
    }

    if (creating || editor != null) {
        ExpenseEditorDialog(
            initial = editor,
            categories = state.categories,
            onDismiss = {
                creating = false
                editor = null
            },
            onSave = { id, title, cents, categoryId, day, note, status ->
                viewModel.save(id, title, cents, categoryId, day, note, status)
                creating = false
                editor = null
            }
        )
    }
    deleting?.let { expense ->
        ConfirmDialog(
            title = "Delete expense",
            message = "Delete \"${expense.title}\"? This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.delete(expense)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
    if (manageCategories) {
        CategoryManagerDialog(
            categories = state.categories,
            onAdd = viewModel::addCategory,
            onDelete = viewModel::deleteCategory,
            onDismiss = { manageCategories = false }
        )
    }
    if (customStart) {
        AppDatePickerDialog(pendingStart, { customStart = false }) {
            pendingStart = it
            customStart = false
            customEnd = true
        }
    }
    if (customEnd) {
        AppDatePickerDialog(pendingEnd, { customEnd = false }) {
            pendingEnd = it
            customEnd = false
            viewModel.setCustomRange(pendingStart, pendingEnd)
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    val pending = expense.status == ExpenseStatus.PENDING
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(expense.title, fontWeight = FontWeight.Medium)
                Text(
                    "${expense.categoryName} · ${Formatters.date(expense.dateEpochDay)}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (expense.note.isNotBlank()) {
                    Text(expense.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Text(
                Formatters.money(expense.amountCents),
                color = if (pending) PendingOrange else ExpenseRed,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusChip(pending, "Pending", "Paid")
            TextButton(onClick = onToggle) { Text(if (pending) "Mark paid" else "Mark pending") }
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseEditorDialog(
    initial: Expense?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Long, String, Long, Long, Long, String, ExpenseStatus) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var amount by remember { mutableStateOf(initial?.let { Formatters.centsToInput(it.amountCents) }.orEmpty()) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }
    var date by remember { mutableStateOf(initial?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now()) }
    var status by remember { mutableStateOf(initial?.status ?: ExpenseStatus.PAID) }
    var categoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: 0L) }
    var expanded by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val selectedName = categories.firstOrNull { it.id == categoryId }?.name ?: "Select category"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add expense" else "Edit expense") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount (LKR)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    categoryId = category.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                TextButton(onClick = { pickDate = true }) { Text("Date: ${Formatters.date(date.toEpochDay())}") }
                OutlinedTextField(note, { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = status == ExpenseStatus.PAID, onClick = { status = ExpenseStatus.PAID })
                    Text("Paid")
                    RadioButton(selected = status == ExpenseStatus.PENDING, onClick = { status = ExpenseStatus.PENDING })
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
                    categoryId == 0L -> error = "Select a category"
                    else -> onSave(initial?.id ?: 0L, title, cents, categoryId, date.toEpochDay(), note, status)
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

@Composable
private fun CategoryManagerDialog(
    categories: List<Category>,
    onAdd: (String) -> Unit,
    onDelete: (Category) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Expense categories") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("New category") }, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = {
                    onAdd(name)
                    name = ""
                }) { Text("Add category") }
                categories.forEach { category ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(category.name)
                        TextButton(onClick = { onDelete(category) }) { Text("Delete") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}
