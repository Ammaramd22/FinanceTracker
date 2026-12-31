package com.techbyte.cashapp.data.mapper

import com.techbyte.cashapp.data.local.entity.CategoryEntity
import com.techbyte.cashapp.data.local.entity.ExpenseEntity
import com.techbyte.cashapp.data.local.entity.IncomeEntity
import com.techbyte.cashapp.data.local.entity.NoteEntity
import com.techbyte.cashapp.domain.Category
import com.techbyte.cashapp.domain.Expense
import com.techbyte.cashapp.domain.ExpenseStatus
import com.techbyte.cashapp.domain.Income
import com.techbyte.cashapp.domain.IncomeStatus
import com.techbyte.cashapp.domain.Note

fun CategoryEntity.toDomain() = Category(id = id, name = name)

fun IncomeEntity.toDomain() = Income(
    id = id,
    title = title,
    amountCents = amountCents,
    dateEpochDay = dateEpochDay,
    note = note,
    status = IncomeStatus.valueOf(status)
)

fun Income.toEntity() = IncomeEntity(
    id = id,
    title = title,
    amountCents = amountCents,
    dateEpochDay = dateEpochDay,
    note = note,
    status = status.name
)

fun ExpenseEntity.toDomain(categoryName: String) = Expense(
    id = id,
    title = title,
    amountCents = amountCents,
    categoryId = categoryId,
    categoryName = categoryName,
    dateEpochDay = dateEpochDay,
    note = note,
    status = ExpenseStatus.valueOf(status)
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    title = title,
    amountCents = amountCents,
    categoryId = categoryId,
    dateEpochDay = dateEpochDay,
    note = note,
    status = status.name
)

fun NoteEntity.toDomain() = Note(
    id = id,
    title = title,
    description = description,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    description = description,
    createdAt = createdAt,
    updatedAt = updatedAt
)
