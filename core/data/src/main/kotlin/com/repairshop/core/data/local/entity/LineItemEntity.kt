package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.LineItem

@Entity(
    tableName = "line_items",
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
data class LineItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordId: Long,
    val description: String,
    val unitPriceMinorUnits: Long, // cents per unit
    val quantity: Int,
    val createdAt: Long,
    val updatedAt: Long
)

fun LineItemEntity.toDomain(): LineItem = LineItem(
    id = id,
    recordId = recordId,
    description = description,
    unitPriceMinorUnits = unitPriceMinorUnits,
    quantity = quantity,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun LineItem.toEntity(): LineItemEntity = LineItemEntity(
    id = id,
    recordId = recordId,
    description = description,
    unitPriceMinorUnits = unitPriceMinorUnits,
    quantity = quantity,
    createdAt = createdAt,
    updatedAt = updatedAt
)
