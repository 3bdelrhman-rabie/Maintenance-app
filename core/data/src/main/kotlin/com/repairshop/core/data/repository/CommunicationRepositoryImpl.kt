package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.CommunicationNoteDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.domain.model.CommunicationNote
import com.repairshop.core.domain.repository.CommunicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunicationRepositoryImpl @Inject constructor(
    private val dao: CommunicationNoteDao
) : CommunicationRepository {

    override suspend fun getById(id: Long): CommunicationNote? {
        return dao.getById(id)?.toDomain()
    }

    override fun observeById(id: Long): Flow<CommunicationNote?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun observeByServiceRecord(serviceRecordId: Long): Flow<List<CommunicationNote>> {
        return dao.observeByRecordId(serviceRecordId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByType(serviceRecordId: Long, type: String): Flow<List<CommunicationNote>> {
        return dao.observeByRecordIdAndDirection(serviceRecordId, type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun create(note: CommunicationNote): Long {
        return dao.insert(note.toEntity())
    }

    override suspend fun update(note: CommunicationNote) {
        dao.update(note.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
