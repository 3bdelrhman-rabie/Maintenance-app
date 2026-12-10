package com.repairshop.core.domain.model

/**
 * Line item (spare part) domain model.
 * 
 * Money amount uses Long minor units (cents) as per spec requirement.
 */
data class LineItem(
    val id: Long = 0,
    val recordId: Long,
    val description: String,
    val unitPriceMinorUnits: Long, // cents per unit
    val quantity: Int,
    val createdAt: Long,
    val updatedAt: Long
)
