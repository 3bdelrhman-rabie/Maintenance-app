package com.repairshop.core.domain.model

import java.time.LocalDate

/**
 * Service record domain model.
 * 
 * Money fields use Long minor units (cents) as per spec requirement.
 * Never use Double or Float for money.
 */
data class ServiceRecord(
    val id: Long = 0,
    val deviceType: String,
    val deviceBrand: String,
    val model: String,
    val issueDescription: String,
    val serviceType: String,
    val status: ServiceStatus,
    val customerName: String,
    val customerPhone: String,
    val receivedDate: LocalDate,
    val deliveryDate: LocalDate?,
    val serviceFeeMinorUnits: Long, // cents, not dollars
    val sparesUsedCostMinorUnits: Long, // cents
    val totalChargeMinorUnits: Long, // cents
    val profitShareMinorUnits: Long?, // cents
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)

enum class ServiceStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    DELIVERED,
    CANCELLED
}
