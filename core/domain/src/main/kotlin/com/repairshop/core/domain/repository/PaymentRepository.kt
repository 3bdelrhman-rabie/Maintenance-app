package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.Payment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface PaymentRepository {
    suspend fun getById(id: Long): Payment?

    fun observeById(id: Long): Flow<Payment?>

    fun observeByServiceRecord(serviceRecordId: Long): Flow<List<Payment>>

    fun observeByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Payment>>

    suspend fun getTotalByServiceRecord(serviceRecordId: Long): Double

    suspend fun create(payment: Payment): Long

    suspend fun update(payment: Payment)

    suspend fun delete(id: Long)
}
