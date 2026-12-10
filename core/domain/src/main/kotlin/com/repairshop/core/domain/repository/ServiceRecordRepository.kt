package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.ServiceRecord
import com.repairshop.core.domain.model.ServiceStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ServiceRecordRepository {
    suspend fun getById(id: Long): ServiceRecord?

    fun observeById(id: Long): Flow<ServiceRecord?>

    fun observeAll(): Flow<List<ServiceRecord>>

    fun observeByStatus(status: ServiceStatus): Flow<List<ServiceRecord>>

    fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<ServiceRecord>>

    fun observeByCustomerPhone(phone: String): Flow<List<ServiceRecord>>

    fun searchRecords(query: String): Flow<List<ServiceRecord>>

    suspend fun create(record: ServiceRecord): Long

    suspend fun update(record: ServiceRecord)

    suspend fun delete(id: Long)

    suspend fun getCount(): Int

    suspend fun getCountByStatus(status: ServiceStatus): Int

    fun observeModifiedSince(timestamp: Long): Flow<List<ServiceRecord>>
}
