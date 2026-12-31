package com.techbyte.cashapp.ui.income

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbyte.cashapp.data.repo.FinanceRepository
import com.techbyte.cashapp.domain.DateRange
import com.techbyte.cashapp.domain.Income
import com.techbyte.cashapp.domain.IncomeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class IncomeUiState(
    val items: List<Income> = emptyList(),
    val yearMonth: YearMonth? = YearMonth.now(),
    val customRange: DateRange? = null
)

class IncomeViewModel(private val repository: FinanceRepository) : ViewModel() {
    private val yearMonth = MutableStateFlow<YearMonth?>(YearMonth.now())
    private val customRange = MutableStateFlow<DateRange?>(null)

    val uiState: StateFlow<IncomeUiState> = combine(
        repository.incomeFlow,
        yearMonth,
        customRange
    ) { incomes, month, custom ->
        val filtered = incomes.filter { income ->
            when {
                custom != null -> income.dateEpochDay in custom.startEpochDay..custom.endEpochDay
                month != null -> {
                    val start = month.atDay(1).toEpochDay()
                    val end = month.atEndOfMonth().toEpochDay()
                    income.dateEpochDay in start..end
                }
                else -> true
            }
        }
        IncomeUiState(filtered, month, custom)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IncomeUiState())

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
        dateEpochDay: Long,
        note: String,
        status: IncomeStatus
    ) {
        viewModelScope.launch {
            val income = Income(id, title.trim(), amountCents, dateEpochDay, note.trim(), status)
            if (id == 0L) repository.addIncome(income) else repository.updateIncome(income)
        }
    }

    fun delete(income: Income) {
        viewModelScope.launch { repository.deleteIncome(income) }
    }

    fun toggleStatus(income: Income) {
        viewModelScope.launch {
            val next = if (income.status == IncomeStatus.PENDING) IncomeStatus.RECEIVED else IncomeStatus.PENDING
            repository.updateIncome(income.copy(status = next))
        }
    }
}
