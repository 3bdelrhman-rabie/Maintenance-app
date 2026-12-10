package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.ServiceRecord
import com.repairshop.core.domain.model.ServiceStatus
import java.time.LocalDate

@Entity(tableName = "service_records")
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val deviceType: String,
    val deviceBrand: String,
    val model: String,
    val issueDescription: String,
    val serviceType: String,
    val status: String,
    val customerName: String,
    val customerPhone: String,
    val receivedDate: Long, // Epoch day
    val deliveryDate: Long?, // Epoch day
    val serviceFeeMinorUnits: Long, // cents
    val sparesUsedCostMinorUnits: Long, // cents
    val totalChargeMinorUnits: Long, // cents
    val profitShareMinorUnits: Long?, // cents
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null // null = active, non-null = soft-deleted epoch ms
)

fun ServiceRecordEntity.toDomain(): ServiceRecord = ServiceRecord(
    id = id,
    deviceType = deviceType,
    deviceBrand = deviceBrand,
    model = model,
    issueDescription = issueDescription,
    serviceType = serviceType,
    status = ServiceStatus.valueOf(status),
    customerName = customerName,
    customerPhone = customerPhone,
    receivedDate = LocalDate.ofEpochDay(receivedDate),
    deliveryDate = deliveryDate?.let { LocalDate.ofEpochDay(it) },
    serviceFeeMinorUnits = serviceFeeMinorUnits,
    sparesUsedCostMinorUnits = sparesUsedCostMinorUnits,
    totalChargeMinorUnits = totalChargeMinorUnits,
    profitShareMinorUnits = profitShareMinorUnits,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ServiceRecord.toEntity(): ServiceRecordEntity = ServiceRecordEntity(
    id = id,
    deviceType = deviceType,
    deviceBrand = deviceBrand,
    model = model,
    issueDescription = issueDescription,
    serviceType = serviceType,
    status = status.name,
    customerName = customerName,
    customerPhone = customerPhone,
    receivedDate = receivedDate.toEpochDay(),
    deliveryDate = deliveryDate?.toEpochDay(),
    serviceFeeMinorUnits = serviceFeeMinorUnits,
    sparesUsedCostMinorUnits = sparesUsedCostMinorUnits,
    totalChargeMinorUnits = totalChargeMinorUnits,
    profitShareMinorUnits = profitShareMinorUnits,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)
