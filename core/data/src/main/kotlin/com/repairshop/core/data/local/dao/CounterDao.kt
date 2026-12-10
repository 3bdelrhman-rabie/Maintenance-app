package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.CounterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counters WHERE id = :id")
    suspend fun getById(id: Long): CounterEntity?

    @Query("SELECT * FROM counters WHERE id = :id")
    fun observeById(id: Long): Flow<CounterEntity?>

    @Query("SELECT * FROM counters WHERE year = :year AND month = :month")
    suspend fun getByYearMonth(year: Int, month: Int): CounterEntity?

    @Query("SELECT * FROM counters WHERE year = :year AND month = :month")
    fun observeByYearMonth(year: Int, month: Int): Flow<CounterEntity?>

    @Query("SELECT * FROM counters ORDER BY year DESC, month DESC")
    fun observeAll(): Flow<List<CounterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(counter: CounterEntity): Long

    @Update
    suspend fun update(counter: CounterEntity)

    @Delete
    suspend fun delete(counter: CounterEntity)

    @Query("DELETE FROM counters WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun incrementCounter(year: Int, month: Int): Int {
        val counter = getByYearMonth(year, month)
        return if (counter != null) {
            val newNumber = counter.lastNumber + 1
            update(counter.copy(lastNumber = newNumber, updatedAt = System.currentTimeMillis()))
            newNumber
        } else {
            val newCounter = CounterEntity(
                year = year,
                month = month,
                lastNumber = 1,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            insert(newCounter)
            1
        }
    }
}
