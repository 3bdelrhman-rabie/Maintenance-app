package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.AuditAction
import com.repairshop.core.domain.model.AuditEvent

@Entity(
    tableName = "audit_events",
    indices = [Index("entityType"), Index("entityId"), Index("timestamp")]
)
data class AuditEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val entityType: String,
    val entityId: Long,
    val action: String,
    val userId: String?,
    val timestamp: Long,
    val oldValue: String?,
    val newValue: String?
)

fun AuditEventEntity.toDomain(): AuditEvent = AuditEvent(
    id = id,
    entityType = entityType,
    entityId = entityId,
    action = AuditAction.valueOf(action),
    userId = userId,
    timestamp = timestamp,
    oldValue = oldValue,
    newValue = newValue
)

fun AuditEvent.toEntity(): AuditEventEntity = AuditEventEntity(
    id = id,
    entityType = entityType,
    entityId = entityId,
    action = action.name,
    userId = userId,
    timestamp = timestamp,
    oldValue = oldValue,
    newValue = newValue
)
