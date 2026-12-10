package com.repairshop.core.domain.model

/**
 * Payment domain model.
 * 
 * Money amount uses Long minor units (cents) as per spec requirement.
 */
data class Payment(
    val id: Long = 0,
    val recordId: Long,
    val amountMinorUnits: Long, // cents, not dollars
    val method: PaymentMethod,
    val paidAt: Long,
    val receiverId: String?,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)

enum class PaymentMethod {
    CASH,
    BANK_TRANSFER,
    MOBILE_MONEY,
    CARD
}
