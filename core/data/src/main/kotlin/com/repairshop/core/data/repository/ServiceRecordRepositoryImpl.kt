package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.ServiceRecordDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.data.sync.DriveSync
import com.repairshop.core.domain.model.ServiceRecord
import com.repairshop.core.domain.model.ServiceStatus
import com.repairshop.core.domain.repository.ServiceRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceRecordRepositoryImpl @Inject constructor(
    private val dao: ServiceRecordDao,
    private val driveSync: DriveSync
) : ServiceRecordRepository {

    override suspend fun getById(id: Long): ServiceRecord? {
        return dao.getById(id)?.toDomain()
    }

    override fun observeById(id: Long): Flow<ServiceRecord?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun observeAll(): Flow<List<ServiceRecord>> {
        return dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByStatus(status: ServiceStatus): Flow<List<ServiceRecord>> {
        return dao.observeByStatus(status.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<ServiceRecord>> {
        return dao.observeByDateRange(
            startEpochDay = startDate.toEpochDay(),
            endEpochDay = endDate.toEpochDay()
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByCustomerPhone(phone: String): Flow<List<ServiceRecord>> {
        return dao.observeByCustomerPhone(phone).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchRecords(query: String): Flow<List<ServiceRecord>> {
        return dao.searchRecords(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun create(record: ServiceRecord): Long {
        val id = dao.insert(record.toEntity())
        // Trigger Drive sync in background (non-blocking)
        try {
            driveSync.uploadRecord(id)
        } catch (e: Exception) {
            // Log error but don't fail local insert
        }
        return id
    }

    override suspend fun update(record: ServiceRecord) {
        dao.update(record.toEntity())
        // Trigger Drive sync in background
        try {
            driveSync.uploadRecord(record.id)
        } catch (e: Exception) {
            // Log error but don't fail local update
        }
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun getCount(): Int {
        return dao.getCount()
    }

    override suspend fun getCountByStatus(status: ServiceStatus): Int {
        return dao.getCountByStatus(status.name)
    }

    override fun observeModifiedSince(timestamp: Long): Flow<List<ServiceRecord>> {
        return dao.observeModifiedSince(timestamp).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
