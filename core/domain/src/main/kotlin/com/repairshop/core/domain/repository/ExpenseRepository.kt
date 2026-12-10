package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {
    suspend fun create(expense: Expense): Long
    suspend fun update(expense: Expense)
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): Expense?
    fun observeAll(): Flow<List<Expense>>
    fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Expense>>
}
