package com.repairshop.core.domain.model

import java.time.LocalDate

/**
 * Expense domain model for tracking shop costs.
 * 
 * Money fields use Long minor units (cents) as per spec requirement.
 */
data class Expense(
    val id: Long = 0,
    val date: LocalDate,
    val category: ExpenseCategory,
    val amountMinorUnits: Long, // cents
    val description: String,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)

enum class ExpenseCategory {
    RENT,
    SUPPLIES,
    EQUIPMENT,
    UTILITIES,
    OTHER
}
