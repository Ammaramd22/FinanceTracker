package com.techbyte.cashapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.techbyte.cashapp.data.backup.BackupManager
import com.techbyte.cashapp.data.local.AppDatabase
import com.techbyte.cashapp.data.local.entity.CategoryEntity
import com.techbyte.cashapp.data.local.entity.ExpenseEntity
import com.techbyte.cashapp.data.local.entity.IncomeEntity
import com.techbyte.cashapp.data.local.entity.NoteEntity
import com.techbyte.cashapp.data.repo.FinanceRepository
import com.techbyte.cashapp.domain.ExpenseStatus
import com.techbyte.cashapp.domain.FinanceCalculator
import com.techbyte.cashapp.domain.IncomeStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class FinanceDatabaseTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: FinanceRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        runBlocking {
            db.categoryDao().insert(CategoryEntity(name = "Food"))
        }
        repository = FinanceRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun recordsPersistAndStatusChangeUpdatesBalance() = runBlocking {
        val day = LocalDate.of(2026, 3, 1).toEpochDay()
        repository.addIncome(
            com.techbyte.cashapp.domain.Income(title = "Salary", amountCents = 50000_00, dateEpochDay = day, note = "", status = IncomeStatus.PENDING)
        )
        repository.addExpense(
            com.techbyte.cashapp.domain.Expense(title = "Lunch", amountCents = 1500_00, categoryId = 1, dateEpochDay = day, note = "", status = ExpenseStatus.PENDING)
        )

        var incomes = repository.incomeFlow.first()
        var expenses = repository.expenseFlow.first()
        var snapshot = FinanceCalculator.snapshot(incomes, expenses)
        assertEquals(0, snapshot.availableBalanceCents)
        assertEquals(48500_00, snapshot.projectedBalanceCents)

        repository.updateIncome(incomes.first().copy(status = IncomeStatus.RECEIVED))
        repository.updateExpense(expenses.first().copy(status = ExpenseStatus.PAID))

        incomes = repository.incomeFlow.first()
        expenses = repository.expenseFlow.first()
        snapshot = FinanceCalculator.snapshot(incomes, expenses)
        assertEquals(48500_00, snapshot.availableBalanceCents)
        assertEquals(48500_00, snapshot.projectedBalanceCents)
        assertEquals("Salary", incomes.first().title)
    }

    @Test
    fun backupRoundTripValidatesAndRestores() = runBlocking {
        val day = LocalDate.of(2026, 4, 2).toEpochDay()
        db.incomeDao().insert(IncomeEntity(title = "Gift", amountCents = 2000_00, dateEpochDay = day, note = "n", status = "RECEIVED"))
        db.expenseDao().insert(ExpenseEntity(title = "Bus", amountCents = 100_00, categoryId = 1, dateEpochDay = day, note = "", status = "PAID"))
        db.noteDao().insert(NoteEntity(title = "Todo", description = "Save", createdAt = 1, updatedAt = 2))

        val json = BackupManager.toJson(repository.exportSnapshot())
        val parsed = BackupManager.parseAndValidate(json).getOrThrow()

        repository.replaceAll(
            parsed.copy(
                incomes = emptyList(),
                expenses = emptyList(),
                notes = emptyList()
            )
        )
        assertTrue(repository.incomeFlow.first().isEmpty())

        repository.replaceAll(parsed)
        assertEquals("Gift", repository.incomeFlow.first().first().title)
        assertEquals("Bus", repository.expenseFlow.first().first().title)
        assertEquals("Todo", repository.noteFlow.first().first().title)
    }

    @Test
    fun invalidBackupIsRejected() {
        val result = BackupManager.parseAndValidate("""{"hello":"world"}""")
        assertTrue(result.isFailure)
    }
}
