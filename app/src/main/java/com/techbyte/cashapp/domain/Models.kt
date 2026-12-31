package com.techbyte.cashapp.domain

enum class IncomeStatus { PENDING, RECEIVED }

enum class ExpenseStatus { PENDING, PAID }

data class Income(
    val id: Long = 0,
    val title: String,
    val amountCents: Long,
    val dateEpochDay: Long,
    val note: String,
    val status: IncomeStatus
)

data class Expense(
    val id: Long = 0,
    val title: String,
    val amountCents: Long,
    val categoryId: Long,
    val categoryName: String = "",
    val dateEpochDay: Long,
    val note: String,
    val status: ExpenseStatus
)

data class Category(
    val id: Long = 0,
    val name: String
)

data class Note(
    val id: Long = 0,
    val title: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class DateRange(
    val startEpochDay: Long,
    val endEpochDay: Long
)

data class BalanceSnapshot(
    val availableBalanceCents: Long,
    val projectedBalanceCents: Long,
    val receivedIncomeCents: Long,
    val paidExpenseCents: Long,
    val pendingIncomeCents: Long,
    val pendingExpenseCents: Long
)

data class PeriodTotals(
    val incomeCents: Long,
    val expenseCents: Long,
    val pendingIncomeCents: Long,
    val pendingExpenseCents: Long
)

sealed class LedgerItem {
    abstract val id: Long
    abstract val title: String
    abstract val amountCents: Long
    abstract val dateEpochDay: Long
    abstract val pending: Boolean

    data class IncomeItem(val income: Income) : LedgerItem() {
        override val id = income.id
        override val title = income.title
        override val amountCents = income.amountCents
        override val dateEpochDay = income.dateEpochDay
        override val pending = income.status == IncomeStatus.PENDING
    }

    data class ExpenseItem(val expense: Expense) : LedgerItem() {
        override val id = expense.id
        override val title = expense.title
        override val amountCents = expense.amountCents
        override val dateEpochDay = expense.dateEpochDay
        override val pending = expense.status == ExpenseStatus.PENDING
    }
}
