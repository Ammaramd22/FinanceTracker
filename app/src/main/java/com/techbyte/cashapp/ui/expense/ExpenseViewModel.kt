package com.techbyte.cashapp.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbyte.cashapp.data.repo.FinanceRepository
import com.techbyte.cashapp.domain.Category
import com.techbyte.cashapp.domain.DateRange
import com.techbyte.cashapp.domain.Expense
import com.techbyte.cashapp.domain.ExpenseStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class ExpenseUiState(
    val items: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val yearMonth: YearMonth? = YearMonth.now(),
    val customRange: DateRange? = null,
    val message: String? = null
)

class ExpenseViewModel(private val repository: FinanceRepository) : ViewModel() {
    private val yearMonth = MutableStateFlow<YearMonth?>(YearMonth.now())
    private val customRange = MutableStateFlow<DateRange?>(null)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExpenseUiState> = combine(
        repository.expenseFlow,
        repository.categoryFlow,
        yearMonth,
        customRange,
        message
    ) { expenses, categories, month, custom, msg ->
        val filtered = expenses.filter { expense ->
            when {
                custom != null -> expense.dateEpochDay in custom.startEpochDay..custom.endEpochDay
                month != null -> {
                    val start = month.atDay(1).toEpochDay()
                    val end = month.atEndOfMonth().toEpochDay()
                    expense.dateEpochDay in start..end
                }
                else -> true
            }
        }
        ExpenseUiState(filtered, categories, month, custom, msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())

    fun previousMonth() {
        customRange.value = null
        yearMonth.value = (yearMonth.value ?: YearMonth.now()).minusMonths(1)
    }

    fun nextMonth() {
        customRange.value = null
        yearMonth.value = (yearMonth.value ?: YearMonth.now()).plusMonths(1)
    }

    fun showAll() {
        yearMonth.value = null
        customRange.value = null
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        val from = minOf(start, end)
        val to = maxOf(start, end)
        yearMonth.value = null
        customRange.value = DateRange(from.toEpochDay(), to.toEpochDay())
    }

    fun save(
        id: Long,
        title: String,
        amountCents: Long,
        categoryId: Long,
        dateEpochDay: Long,
        note: String,
        status: ExpenseStatus
    ) {
        viewModelScope.launch {
            val expense = Expense(
                id = id,
                title = title.trim(),
                amountCents = amountCents,
                categoryId = categoryId,
                dateEpochDay = dateEpochDay,
                note = note.trim(),
                status = status
            )
            if (id == 0L) repository.addExpense(expense) else repository.updateExpense(expense)
        }
    }

    fun delete(expense: Expense) {
        viewModelScope.launch { repository.deleteExpense(expense) }
    }

    fun toggleStatus(expense: Expense) {
        viewModelScope.launch {
            val next = if (expense.status == ExpenseStatus.PENDING) ExpenseStatus.PAID else ExpenseStatus.PENDING
            repository.updateExpense(expense.copy(status = next))
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.addCategory(name).onFailure { message.value = it.message }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category).onFailure { message.value = it.message }
        }
    }

    fun clearMessage() {
        message.value = null
    }
}
