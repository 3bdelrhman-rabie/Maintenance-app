package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.ServiceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRecordDao {
    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun getById(id: Long): ServiceRecordEntity?

    @Query("SELECT * FROM service_records WHERE id = :id")
    fun observeById(id: Long): Flow<ServiceRecordEntity?>

    @Query("SELECT * FROM service_records ORDER BY receivedDate DESC")
    fun observeAll(): Flow<List<ServiceRecordEntity>>

    @Query("SELECT * FROM service_records WHERE status = :status ORDER BY receivedDate DESC")
    fun observeByStatus(status: String): Flow<List<ServiceRecordEntity>>

    @Query("""
        SELECT * FROM service_records 
        WHERE receivedDate >= :startEpochDay AND receivedDate <= :endEpochDay
        ORDER BY receivedDate DESC
    """)
    fun observeByDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ServiceRecordEntity>>

    @Query("""
        SELECT * FROM service_records 
        WHERE customerPhone = :phone 
        ORDER BY receivedDate DESC
    """)
    fun observeByCustomerPhone(phone: String): Flow<List<ServiceRecordEntity>>

    @Query("""
        SELECT * FROM service_records 
        WHERE customerName LIKE '%' || :query || '%' 
           OR deviceType LIKE '%' || :query || '%' 
           OR model LIKE '%' || :query || '%'
        ORDER BY receivedDate DESC
    """)
    fun searchRecords(query: String): Flow<List<ServiceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ServiceRecordEntity): Long

    @Update
    suspend fun update(record: ServiceRecordEntity)

    @Delete
    suspend fun delete(record: ServiceRecordEntity)

    @Query("DELETE FROM service_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM service_records")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM service_records WHERE status = :status")
    suspend fun getCountByStatus(status: String): Int

    @Query("SELECT * FROM service_records WHERE updatedAt > :timestamp AND deletedAt IS NULL ORDER BY updatedAt DESC")
    fun observeModifiedSince(timestamp: Long): Flow<List<ServiceRecordEntity>>
}
