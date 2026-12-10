package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.LineItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LineItemDao {
    @Query("SELECT * FROM line_items WHERE id = :id")
    suspend fun getById(id: Long): LineItemEntity?

    @Query("SELECT * FROM line_items WHERE id = :id")
    fun observeById(id: Long): Flow<LineItemEntity?>

    @Query("SELECT * FROM line_items WHERE recordId = :recordId ORDER BY createdAt ASC")
    fun observeByRecordId(recordId: Long): Flow<List<LineItemEntity>>

    @Query("SELECT SUM(unitPriceMinorUnits * quantity) FROM line_items WHERE recordId = :recordId")
    suspend fun getTotalByRecordId(recordId: Long): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lineItem: LineItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lineItems: List<LineItemEntity>): List<Long>

    @Update
    suspend fun update(lineItem: LineItemEntity)

    @Delete
    suspend fun delete(lineItem: LineItemEntity)

    @Query("DELETE FROM line_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM line_items WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}