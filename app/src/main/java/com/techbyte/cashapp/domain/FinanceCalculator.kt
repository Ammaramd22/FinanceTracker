package com.techbyte.cashapp.domain

object FinanceCalculator {

    fun snapshot(incomes: List<Income>, expenses: List<Expense>): BalanceSnapshot {
        val received = incomes.filter { it.status == IncomeStatus.RECEIVED }.sumOf { it.amountCents }
        val paid = expenses.filter { it.status == ExpenseStatus.PAID }.sumOf { it.amountCents }
        val pendingIncome = incomes.filter { it.status == IncomeStatus.PENDING }.sumOf { it.amountCents }
        val pendingExpense = expenses.filter { it.status == ExpenseStatus.PENDING }.sumOf { it.amountCents }
        val available = received - paid
        return BalanceSnapshot(
            availableBalanceCents = available,
            projectedBalanceCents = available + pendingIncome - pendingExpense,
            receivedIncomeCents = received,
            paidExpenseCents = paid,
            pendingIncomeCents = pendingIncome,
            pendingExpenseCents = pendingExpense
        )
    }

    fun periodTotals(
        incomes: List<Income>,
        expenses: List<Expense>,
        range: DateRange
    ): PeriodTotals {
        val inRangeIncomes = incomes.filter { it.dateEpochDay in range.startEpochDay..range.endEpochDay }
        val inRangeExpenses = expenses.filter { it.dateEpochDay in range.startEpochDay..range.endEpochDay }
        return PeriodTotals(
            incomeCents = inRangeIncomes.filter { it.status == IncomeStatus.RECEIVED }.sumOf { it.amountCents },
            expenseCents = inRangeExpenses.filter { it.status == ExpenseStatus.PAID }.sumOf { it.amountCents },
            pendingIncomeCents = inRangeIncomes.filter { it.status == IncomeStatus.PENDING }.sumOf { it.amountCents },
            pendingExpenseCents = inRangeExpenses.filter { it.status == ExpenseStatus.PENDING }.sumOf { it.amountCents }
        )
    }

    fun recent(
        incomes: List<Income>,
        expenses: List<Expense>,
        range: DateRange?,
        limit: Int = 8
    ): List<LedgerItem> {
        val incomeItems = incomes
            .filter { range == null || it.dateEpochDay in range.startEpochDay..range.endEpochDay }
            .map { LedgerItem.IncomeItem(it) }
        val expenseItems = expenses
            .filter { range == null || it.dateEpochDay in range.startEpochDay..range.endEpochDay }
            .map { LedgerItem.ExpenseItem(it) }
        return (incomeItems + expenseItems)
            .sortedWith(compareByDescending<LedgerItem> { it.dateEpochDay }.thenByDescending { it.id })
            .take(limit)
    }
}
