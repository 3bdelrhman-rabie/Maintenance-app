package com.repairshop.core.domain.model

data class AuditEvent(
    val id: Long = 0,
    val entityType: String,
    val entityId: Long,
    val action: AuditAction,
    val userId: String?,
    val timestamp: Long,
    val oldValue: String?,
    val newValue: String?
)

enum class AuditAction {
    CREATE,
    UPDATE,
    DELETE
}
