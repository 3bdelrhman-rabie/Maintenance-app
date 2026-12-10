package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.LineItemDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.domain.model.LineItem
import com.repairshop.core.domain.repository.LineItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LineItemRepositoryImpl @Inject constructor(
    private val dao: LineItemDao
) : LineItemRepository {

    override suspend fun getById(id: Long): LineItem? {
        return dao.getById(id)?.toDomain()
    }

    override fun observeById(id: Long): Flow<LineItem?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun observeByServiceRecord(serviceRecordId: Long): Flow<List<LineItem>> {
        return dao.observeByRecordId(serviceRecordId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTotalCostByServiceRecord(serviceRecordId: Long): Double {
        return dao.getTotalByRecordId(serviceRecordId) ?: 0.0
    }

    override suspend fun create(lineItem: LineItem): Long {
        return dao.insert(lineItem.toEntity())
    }

    override suspend fun update(lineItem: LineItem) {
        dao.update(lineItem.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
