package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.PaymentDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.domain.model.Payment
import com.repairshop.core.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val dao: PaymentDao
) : PaymentRepository {

    override suspend fun getById(id: Long): Payment? {
        return dao.getById(id)?.toDomain()
    }

    override fun observeById(id: Long): Flow<Payment?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun observeByServiceRecord(serviceRecordId: Long): Flow<List<Payment>> {
        return dao.observeByRecordId(serviceRecordId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Payment>> {
        val startTimestamp = startDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val endTimestamp = endDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        
        return dao.observeByDateRange(startTimestamp, endTimestamp).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTotalByServiceRecord(serviceRecordId: Long): Double {
        return dao.getTotalByRecordId(serviceRecordId) ?: 0.0
    }

    override suspend fun create(payment: Payment): Long {
        return dao.insert(payment.toEntity())
    }

    override suspend fun update(payment: Payment) {
        dao.update(payment.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
