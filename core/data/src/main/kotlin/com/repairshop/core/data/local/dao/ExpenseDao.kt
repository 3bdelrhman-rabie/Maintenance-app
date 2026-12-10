package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): ExpenseEntity?

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expenses 
        WHERE date >= :startEpochDay AND date <= :endEpochDay
        ORDER BY date DESC
    """)
    fun observeByDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY date DESC")
    fun observeByCategory(category: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getCount(): Int

    @Query("SELECT SUM(amountMinorUnits) FROM expenses WHERE date >= :startEpochDay AND date <= :endEpochDay")
    suspend fun getTotalByDateRange(startEpochDay: Long, endEpochDay: Long): Long?
}
