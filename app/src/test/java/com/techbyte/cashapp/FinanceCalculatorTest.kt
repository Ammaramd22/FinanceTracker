package com.techbyte.cashapp

import com.techbyte.cashapp.domain.DateRange
import com.techbyte.cashapp.domain.Expense
import com.techbyte.cashapp.domain.ExpenseStatus
import com.techbyte.cashapp.domain.FinanceCalculator
import com.techbyte.cashapp.domain.Income
import com.techbyte.cashapp.domain.IncomeStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FinanceCalculatorTest {
    private val jan = LocalDate.of(2026, 1, 10).toEpochDay()
    private val feb = LocalDate.of(2026, 2, 10).toEpochDay()

    private val incomes = listOf(
        Income(1, "Salary", 100_000_00, jan, "", IncomeStatus.RECEIVED),
        Income(2, "Freelance", 20_000_00, jan, "", IncomeStatus.PENDING),
        Income(3, "Bonus", 5_000_00, feb, "", IncomeStatus.RECEIVED)
    )
    private val expenses = listOf(
        Expense(1, "Rent", 30_000_00, 1, "Housing", jan, "", ExpenseStatus.PAID),
        Expense(2, "Internet", 4_000_00, 1, "Bills", jan, "", ExpenseStatus.PENDING),
        Expense(3, "Food", 2_000_00, 1, "Food", feb, "", ExpenseStatus.PAID)
    )

    @Test
    fun availableBalanceUsesReceivedAndPaidOnly() {
        val snapshot = FinanceCalculator.snapshot(incomes, expenses)
        assertEquals(73_000_00, snapshot.availableBalanceCents)
        assertEquals(20_000_00, snapshot.pendingIncomeCents)
        assertEquals(4_000_00, snapshot.pendingExpenseCents)
        assertEquals(89_000_00, snapshot.projectedBalanceCents)
    }

    @Test
    fun pendingDoesNotAffectAvailableBalance() {
        val snapshot = FinanceCalculator.snapshot(incomes, expenses)
        assertEquals(105_000_00 - 32_000_00, snapshot.availableBalanceCents)
    }

    @Test
    fun monthlyFilterDoesNotChangeAllTimeAvailableBalance() {
        val allTime = FinanceCalculator.snapshot(incomes, expenses).availableBalanceCents
        val january = YearMonth.of(2026, 1)
        val period = FinanceCalculator.periodTotals(
            incomes,
            expenses,
            DateRange(january.atDay(1).toEpochDay(), january.atEndOfMonth().toEpochDay())
        )
        assertEquals(100_000_00, period.incomeCents)
        assertEquals(30_000_00, period.expenseCents)
        assertEquals(73_000_00, allTime)
        val february = YearMonth.of(2026, 2)
        val febPeriod = FinanceCalculator.periodTotals(
            incomes,
            expenses,
            DateRange(february.atDay(1).toEpochDay(), february.atEndOfMonth().toEpochDay())
        )
        assertEquals(5_000_00, febPeriod.incomeCents)
        assertEquals(2_000_00, febPeriod.expenseCents)
        assertEquals(allTime, FinanceCalculator.snapshot(incomes, expenses).availableBalanceCents)
    }

    @Test
    fun statusChangeRecalculatesBalances() {
        val receivedPending = incomes.map {
            if (it.id == 2L) it.copy(status = IncomeStatus.RECEIVED) else it
        }
        val snapshot = FinanceCalculator.snapshot(receivedPending, expenses)
        assertEquals(93_000_00, snapshot.availableBalanceCents)
        assertEquals(0, snapshot.pendingIncomeCents)
        assertEquals(89_000_00, snapshot.projectedBalanceCents)
    }
}
