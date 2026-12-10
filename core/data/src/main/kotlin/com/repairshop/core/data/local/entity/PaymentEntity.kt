package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.Payment
import com.repairshop.core.domain.model.PaymentMethod

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = ServiceRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordId: Long,
    val amountMinorUnits: Long, // cents
    val method: String,
    val paidAt: Long,
    val receiverId: String?,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)

fun PaymentEntity.toDomain(): Payment = Payment(
    id = id,
    recordId = recordId,
    amountMinorUnits = amountMinorUnits,
    method = PaymentMethod.valueOf(method),
    paidAt = paidAt,
    receiverId = receiverId,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Payment.toEntity(): PaymentEntity = PaymentEntity(
    id = id,
    recordId = recordId,
    amountMinorUnits = amountMinorUnits,
    method = method.name,
    paidAt = paidAt,
    receiverId = receiverId,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
