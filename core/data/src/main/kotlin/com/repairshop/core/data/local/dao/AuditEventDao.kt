package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.AuditEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditEventDao {
    @Query("SELECT * FROM audit_events WHERE id = :id")
    suspend fun getById(id: Long): AuditEventEntity?

    @Query("SELECT * FROM audit_events WHERE id = :id")
    fun observeById(id: Long): Flow<AuditEventEntity?>

    @Query("SELECT * FROM audit_events ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<AuditEventEntity>>

    @Query("SELECT * FROM audit_events WHERE entityType = :entityType AND entityId = :entityId ORDER BY timestamp DESC")
    fun observeByEntity(entityType: String, entityId: Long): Flow<List<AuditEventEntity>>

    @Query("""
        SELECT * FROM audit_events 
        WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp
        ORDER BY timestamp DESC
    """)
    fun observeByDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<AuditEventEntity>>

    @Query("SELECT * FROM audit_events WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeByUser(userId: String): Flow<List<AuditEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AuditEventEntity): Long

    @Delete
    suspend fun delete(event: AuditEventEntity)

    @Query("DELETE FROM audit_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM audit_events WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOlderThan(beforeTimestamp: Long): Int
}
