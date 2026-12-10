package com.repairshop.core.domain.repository

import com.repairshop.core.domain.model.CommunicationNote
import kotlinx.coroutines.flow.Flow

interface CommunicationRepository {
    suspend fun getById(id: Long): CommunicationNote?

    fun observeById(id: Long): Flow<CommunicationNote?>

    fun observeByServiceRecord(serviceRecordId: Long): Flow<List<CommunicationNote>>

    fun observeByType(serviceRecordId: Long, type: String): Flow<List<CommunicationNote>>

    suspend fun create(note: CommunicationNote): Long

    suspend fun update(note: CommunicationNote)

    suspend fun delete(id: Long)
}
