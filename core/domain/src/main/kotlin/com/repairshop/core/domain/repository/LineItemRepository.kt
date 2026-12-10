package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.LineItem
import kotlinx.coroutines.flow.Flow

interface LineItemRepository {
    suspend fun getById(id: Long): LineItem?

    fun observeById(id: Long): Flow<LineItem?>

    fun observeByServiceRecord(serviceRecordId: Long): Flow<List<LineItem>>

    suspend fun getTotalCostByServiceRecord(serviceRecordId: Long): Double

    suspend fun create(lineItem: LineItem): Long

    suspend fun update(lineItem: LineItem)

    suspend fun delete(id: Long)
}
