package com.techbyte.cashapp.data.repo

import androidx.room.withTransaction
import com.techbyte.cashapp.data.local.AppDatabase
import com.techbyte.cashapp.data.local.entity.CategoryEntity
import com.techbyte.cashapp.data.mapper.toDomain
import com.techbyte.cashapp.data.mapper.toEntity
import com.techbyte.cashapp.domain.Category
import com.techbyte.cashapp.domain.Expense
import com.techbyte.cashapp.domain.Income
import com.techbyte.cashapp.domain.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FinanceRepository(private val db: AppDatabase) {
    private val categories = db.categoryDao()
    private val incomes = db.incomeDao()
    private val expenses = db.expenseDao()
    private val notes = db.noteDao()

    val categoryFlow: Flow<List<Category>> = categories.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val incomeFlow: Flow<List<Income>> = incomes.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val expenseFlow: Flow<List<Expense>> = combine(
        expenses.observeAll(),
        categories.observeAll()
    ) { expenseList, categoryList ->
        val names = categoryList.associate { it.id to it.name }
        expenseList.map { it.toDomain(names[it.categoryId] ?: "Uncategorised") }
    }

    val noteFlow: Flow<List<Note>> = notes.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun addIncome(income: Income) = incomes.insert(income.toEntity())
    suspend fun updateIncome(income: Income) = incomes.update(income.toEntity())
    suspend fun deleteIncome(income: Income) = incomes.delete(income.toEntity())
    suspend fun getIncome(id: Long) = incomes.getById(id)?.toDomain()

    suspend fun addExpense(expense: Expense) = expenses.insert(expense.toEntity())
    suspend fun updateExpense(expense: Expense) = expenses.update(expense.toEntity())
    suspend fun deleteExpense(expense: Expense) = expenses.delete(expense.toEntity())
    suspend fun getExpense(id: Long): Expense? {
        val entity = expenses.getById(id) ?: return null
        val categoryName = categories.getAll().firstOrNull { it.id == entity.categoryId }?.name.orEmpty()
        return entity.toDomain(categoryName)
    }

    suspend fun addCategory(name: String): Result<Long> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Category name is required"))
        val exists = categories.getAll().any { it.name.equals(trimmed, ignoreCase = true) }
        if (exists) return Result.failure(IllegalArgumentException("Category already exists"))
        return Result.success(categories.insert(CategoryEntity(name = trimmed)))
    }

    suspend fun deleteCategory(category: Category): Result<Unit> {
        if (categories.expenseCount(category.id) > 0) {
            return Result.failure(IllegalStateException("Category is used by expenses"))
        }
        categories.delete(CategoryEntity(id = category.id, name = category.name))
        return Result.success(Unit)
    }

    suspend fun addNote(note: Note) = notes.insert(note.toEntity())
    suspend fun updateNote(note: Note) = notes.update(note.toEntity())
    suspend fun deleteNote(note: Note) = notes.delete(note.toEntity())
    suspend fun getNote(id: Long) = notes.getById(id)?.toDomain()

    suspend fun exportSnapshot(): BackupSnapshot {
        return BackupSnapshot(
            categories = categories.getAll(),
            incomes = incomes.getAll(),
            expenses = expenses.getAll(),
            notes = notes.getAll()
        )
    }

    suspend fun replaceAll(snapshot: BackupSnapshot) {
        db.withTransaction {
            expenses.deleteAll()
            incomes.deleteAll()
            notes.deleteAll()
            categories.deleteAll()
            categories.insertAll(snapshot.categories)
            incomes.insertAll(snapshot.incomes)
            expenses.insertAll(snapshot.expenses)
            notes.insertAll(snapshot.notes)
        }
    }
}

data class BackupSnapshot(
    val categories: List<com.techbyte.cashapp.data.local.entity.CategoryEntity>,
    val incomes: List<com.techbyte.cashapp.data.local.entity.IncomeEntity>,
    val expenses: List<com.techbyte.cashapp.data.local.entity.ExpenseEntity>,
    val notes: List<com.techbyte.cashapp.data.local.entity.NoteEntity>
)
