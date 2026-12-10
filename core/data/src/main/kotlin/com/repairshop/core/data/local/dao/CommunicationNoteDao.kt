package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.CommunicationNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunicationNoteDao {
    @Query("SELECT * FROM communication_notes WHERE id = :id")
    suspend fun getById(id: Long): CommunicationNoteEntity?

    @Query("SELECT * FROM communication_notes WHERE id = :id")
    fun observeById(id: Long): Flow<CommunicationNoteEntity?>

    @Query("SELECT * FROM communication_notes WHERE recordId = :recordId ORDER BY timestamp DESC")
    fun observeByRecordId(recordId: Long): Flow<List<CommunicationNoteEntity>>

    @Query("SELECT * FROM communication_notes WHERE recordId = :recordId AND direction = :direction ORDER BY timestamp DESC")
    fun observeByRecordIdAndDirection(recordId: Long, direction: String): Flow<List<CommunicationNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: CommunicationNoteEntity): Long

    @Update
    suspend fun update(note: CommunicationNoteEntity)

    @Delete
    suspend fun delete(note: CommunicationNoteEntity)

    @Query("DELETE FROM communication_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM communication_notes WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}
