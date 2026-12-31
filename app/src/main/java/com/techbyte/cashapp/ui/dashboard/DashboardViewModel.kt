package com.techbyte.cashapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbyte.cashapp.data.repo.FinanceRepository
import com.techbyte.cashapp.domain.BalanceSnapshot
import com.techbyte.cashapp.domain.DateRange
import com.techbyte.cashapp.domain.FinanceCalculator
import com.techbyte.cashapp.domain.LedgerItem
import com.techbyte.cashapp.domain.PeriodTotals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

enum class FilterMode { MONTH, CUSTOM }

data class DashboardUiState(
    val balances: BalanceSnapshot = BalanceSnapshot(0, 0, 0, 0, 0, 0),
    val period: PeriodTotals = PeriodTotals(0, 0, 0, 0),
    val recent: List<LedgerItem> = emptyList(),
    val filterMode: FilterMode = FilterMode.MONTH,
    val yearMonth: YearMonth = YearMonth.now(),
    val customStart: LocalDate = YearMonth.now().atDay(1),
    val customEnd: LocalDate = LocalDate.now()
)

class DashboardViewModel(repository: FinanceRepository) : ViewModel() {
    private val filterMode = MutableStateFlow(FilterMode.MONTH)
    private val yearMonth = MutableStateFlow(YearMonth.now())
    private val customStart = MutableStateFlow(YearMonth.now().atDay(1))
    private val customEnd = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.incomeFlow,
        repository.expenseFlow,
        filterMode,
        yearMonth,
        combine(customStart, customEnd) { start, end -> start to end }
    ) { incomes, expenses, mode, month, custom ->
        val range = when (mode) {
            FilterMode.MONTH -> DateRange(month.atDay(1).toEpochDay(), month.atEndOfMonth().toEpochDay())
            FilterMode.CUSTOM -> {
                val start = minOf(custom.first, custom.second)
                val end = maxOf(custom.first, custom.second)
                DateRange(start.toEpochDay(), end.toEpochDay())
            }
        }
        DashboardUiState(
            balances = FinanceCalculator.snapshot(incomes, expenses),
            period = FinanceCalculator.periodTotals(incomes, expenses, range),
            recent = FinanceCalculator.recent(incomes, expenses, range),
            filterMode = mode,
            yearMonth = month,
            customStart = custom.first,
            customEnd = custom.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun showMonthFilter() {
        filterMode.value = FilterMode.MONTH
    }

    fun showCustomFilter() {
        filterMode.value = FilterMode.CUSTOM
    }

    fun previousMonth() {
        yearMonth.value = yearMonth.value.minusMonths(1)
        filterMode.value = FilterMode.MONTH
    }

    fun nextMonth() {
        yearMonth.value = yearMonth.value.plusMonths(1)
        filterMode.value = FilterMode.MONTH
    }

    fun setCustomStart(date: LocalDate) {
        customStart.value = date
        filterMode.value = FilterMode.CUSTOM
    }

    fun setCustomEnd(date: LocalDate) {
        customEnd.value = date
        filterMode.value = FilterMode.CUSTOM
    }
}
