package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.MediaAttachment
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    suspend fun getById(id: Long): MediaAttachment?

    fun observeById(id: Long): Flow<MediaAttachment?>

    fun observeByServiceRecord(serviceRecordId: Long): Flow<List<MediaAttachment>>

    fun observeByType(serviceRecordId: Long, mediaType: String): Flow<List<MediaAttachment>>

    suspend fun create(media: MediaAttachment): Long

    suspend fun update(media: MediaAttachment)

    suspend fun delete(id: Long)
}
