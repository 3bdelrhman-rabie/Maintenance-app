package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.Expense
import com.repairshop.core.domain.model.ExpenseCategory
import java.time.LocalDate

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long, // Epoch day
    val category: String,
    val amountMinorUnits: Long, // cents
    val description: String,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    date = LocalDate.ofEpochDay(date),
    category = ExpenseCategory.valueOf(category),
    amountMinorUnits = amountMinorUnits,
    description = description,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    date = date.toEpochDay(),
    category = category.name,
    amountMinorUnits = amountMinorUnits,
    description = description,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
