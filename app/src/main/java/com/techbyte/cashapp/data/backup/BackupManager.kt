package com.techbyte.cashapp.data.backup

import com.techbyte.cashapp.data.local.entity.CategoryEntity
import com.techbyte.cashapp.data.local.entity.ExpenseEntity
import com.techbyte.cashapp.data.local.entity.IncomeEntity
import com.techbyte.cashapp.data.local.entity.NoteEntity
import com.techbyte.cashapp.data.repo.BackupSnapshot
import com.techbyte.cashapp.domain.ExpenseStatus
import com.techbyte.cashapp.domain.IncomeStatus
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    const val SCHEMA_VERSION = 1
    const val APP_ID = "com.techbyte.cashapp"

    fun toJson(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("appId", APP_ID)
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("categories", JSONArray().also { array ->
            snapshot.categories.forEach { category ->
                array.put(
                    JSONObject()
                        .put("id", category.id)
                        .put("name", category.name)
                )
            }
        })
        root.put("incomes", JSONArray().also { array ->
            snapshot.incomes.forEach { income ->
                array.put(
                    JSONObject()
                        .put("id", income.id)
                        .put("title", income.title)
                        .put("amountCents", income.amountCents)
                        .put("dateEpochDay", income.dateEpochDay)
                        .put("note", income.note)
                        .put("status", income.status)
                )
            }
        })
        root.put("expenses", JSONArray().also { array ->
            snapshot.expenses.forEach { expense ->
                array.put(
                    JSONObject()
                        .put("id", expense.id)
                        .put("title", expense.title)
                        .put("amountCents", expense.amountCents)
                        .put("categoryId", expense.categoryId)
                        .put("dateEpochDay", expense.dateEpochDay)
                        .put("note", expense.note)
                        .put("status", expense.status)
                )
            }
        })
        root.put("notes", JSONArray().also { array ->
            snapshot.notes.forEach { note ->
                array.put(
                    JSONObject()
                        .put("id", note.id)
                        .put("title", note.title)
                        .put("description", note.description)
                        .put("createdAt", note.createdAt)
                        .put("updatedAt", note.updatedAt)
                )
            }
        })
        return root.toString(2)
    }

    fun parseAndValidate(raw: String): Result<BackupSnapshot> {
        return try {
            val root = JSONObject(raw)
            if (root.optString("appId") != APP_ID) {
                return Result.failure(IllegalArgumentException("This file is not a Finance Tracker backup."))
            }
            val version = root.optInt("schemaVersion", -1)
            if (version != SCHEMA_VERSION) {
                return Result.failure(IllegalArgumentException("Unsupported backup version: $version"))
            }
            val categories = parseCategories(root.getJSONArray("categories"))
            val incomes = parseIncomes(root.getJSONArray("incomes"))
            val expenses = parseExpenses(root.getJSONArray("expenses"))
            val notes = parseNotes(root.getJSONArray("notes"))

            val categoryIds = categories.map { it.id }.toSet()
            if (categoryIds.size != categories.size) {
                return Result.failure(IllegalArgumentException("Backup contains duplicate category IDs."))
            }
            if (incomes.map { it.id }.toSet().size != incomes.size) {
                return Result.failure(IllegalArgumentException("Backup contains duplicate income IDs."))
            }
            if (expenses.map { it.id }.toSet().size != expenses.size) {
                return Result.failure(IllegalArgumentException("Backup contains duplicate expense IDs."))
            }
            if (notes.map { it.id }.toSet().size != notes.size) {
                return Result.failure(IllegalArgumentException("Backup contains duplicate note IDs."))
            }
            expenses.forEach { expense ->
                if (expense.categoryId !in categoryIds) {
                    return Result.failure(IllegalArgumentException("Backup expense refers to a missing category."))
                }
            }
            Result.success(BackupSnapshot(categories, incomes, expenses, notes))
        } catch (error: Exception) {
            Result.failure(IllegalArgumentException("Backup file is invalid or corrupted."))
        }
    }

    private fun parseCategories(array: JSONArray): List<CategoryEntity> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val id = item.getLong("id")
                val name = item.getString("name").trim()
                require(id > 0) { "Invalid category id" }
                require(name.isNotEmpty()) { "Invalid category name" }
                add(CategoryEntity(id = id, name = name))
            }
        }
    }

    private fun parseIncomes(array: JSONArray): List<IncomeEntity> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val status = item.getString("status")
                require(status == IncomeStatus.PENDING.name || status == IncomeStatus.RECEIVED.name)
                val amount = item.getLong("amountCents")
                require(amount >= 0)
                add(
                    IncomeEntity(
                        id = item.getLong("id").also { require(it > 0) },
                        title = item.getString("title").trim().also { require(it.isNotEmpty()) },
                        amountCents = amount,
                        dateEpochDay = item.getLong("dateEpochDay"),
                        note = item.optString("note"),
                        status = status
                    )
                )
            }
        }
    }

    private fun parseExpenses(array: JSONArray): List<ExpenseEntity> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val status = item.getString("status")
                require(status == ExpenseStatus.PENDING.name || status == ExpenseStatus.PAID.name)
                val amount = item.getLong("amountCents")
                require(amount >= 0)
                add(
                    ExpenseEntity(
                        id = item.getLong("id").also { require(it > 0) },
                        title = item.getString("title").trim().also { require(it.isNotEmpty()) },
                        amountCents = amount,
                        categoryId = item.getLong("categoryId").also { require(it > 0) },
                        dateEpochDay = item.getLong("dateEpochDay"),
                        note = item.optString("note"),
                        status = status
                    )
                )
            }
        }
    }

    private fun parseNotes(array: JSONArray): List<NoteEntity> {
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(
                    NoteEntity(
                        id = item.getLong("id").also { require(it > 0) },
                        title = item.getString("title").trim().also { require(it.isNotEmpty()) },
                        description = item.optString("description"),
                        createdAt = item.getLong("createdAt"),
                        updatedAt = item.getLong("updatedAt")
                    )
                )
            }
        }
    }
}
