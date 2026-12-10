package com.repairshop.core.data.repository

import com.repairshop.core.data.local.dao.MediaAttachmentDao
import com.repairshop.core.data.local.entity.toEntity
import com.repairshop.core.data.local.entity.toDomain
import com.repairshop.core.domain.model.MediaAttachment
import com.repairshop.core.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepositoryImpl @Inject constructor(
    private val dao: MediaAttachmentDao
) : MediaRepository {

    override suspend fun getById(id: Long): MediaAttachment? {
        return dao.getById(id)?.toDomain()
    }

    override fun observeById(id: Long): Flow<MediaAttachment?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun observeByServiceRecord(serviceRecordId: Long): Flow<List<MediaAttachment>> {
        return dao.observeByRecordId(serviceRecordId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeByType(serviceRecordId: Long, mediaType: String): Flow<List<MediaAttachment>> {
        return dao.observeByRecordIdAndType(serviceRecordId, mediaType).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun create(media: MediaAttachment): Long {
        return dao.insert(media.toEntity())
    }

    override suspend fun update(media: MediaAttachment) {
        dao.update(media.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
