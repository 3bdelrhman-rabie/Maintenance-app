package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE id = :id")
    suspend fun getById(id: Long): PaymentEntity?

    @Query("SELECT * FROM payments WHERE id = :id")
    fun observeById(id: Long): Flow<PaymentEntity?>

    @Query("SELECT * FROM payments WHERE recordId = :recordId ORDER BY paidAt DESC")
    fun observeByRecordId(recordId: Long): Flow<List<PaymentEntity>>

    @Query("""
        SELECT * FROM payments 
        WHERE paidAt >= :startTimestamp AND paidAt <= :endTimestamp
        ORDER BY paidAt DESC
    """)
    fun observeByDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE method = :method ORDER BY paidAt DESC")
    fun observeByMethod(method: String): Flow<List<PaymentEntity>>

    @Query("SELECT SUM(amountMinorUnits) FROM payments WHERE recordId = :recordId")
    suspend fun getTotalByRecordId(recordId: Long): Long?

    @Query("SELECT SUM(amountMinorUnits) FROM payments WHERE paidAt >= :startTimestamp AND paidAt <= :endTimestamp")
    suspend fun getTotalByDateRange(startTimestamp: Long, endTimestamp: Long): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Update
    suspend fun update(payment: PaymentEntity)

    @Delete
    suspend fun delete(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM payments WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}