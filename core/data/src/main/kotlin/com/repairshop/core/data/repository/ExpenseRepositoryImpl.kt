package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.ExpenseDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.domain.model.Expense
import com.repairshop.core.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    
    override suspend fun create(expense: Expense): Long {
        return expenseDao.insert(expense.toEntity())
    }

    override suspend fun update(expense: Expense) {
        expenseDao.update(expense.toEntity())
    }

    override suspend fun delete(id: Long) {
        expenseDao.deleteById(id)
    }

    override suspend fun getById(id: Long): Expense? {
        return expenseDao.getById(id)?.toDomain()
    }

    override fun observeAll(): Flow<List<Expense>> {
        return expenseDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Expense>> {
        return expenseDao.observeByDateRange(
            startDate.toEpochDay(),
            endDate.toEpochDay()
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
