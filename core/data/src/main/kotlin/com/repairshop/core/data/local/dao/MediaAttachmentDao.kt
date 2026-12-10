package com.repairshop.core.data.local.dao

import androidx.room.*
import com.repairshop.core.data.local.entity.MediaAttachmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaAttachmentDao {
    @Query("SELECT * FROM media_attachments WHERE id = :id")
    suspend fun getById(id: Long): MediaAttachmentEntity?

    @Query("SELECT * FROM media_attachments WHERE id = :id")
    fun observeById(id: Long): Flow<MediaAttachmentEntity?>

    @Query("SELECT * FROM media_attachments WHERE recordId = :recordId ORDER BY uploadedAt DESC")
    fun observeByRecordId(recordId: Long): Flow<List<MediaAttachmentEntity>>

    @Query("SELECT * FROM media_attachments WHERE recordId = :recordId AND type = :type ORDER BY uploadedAt DESC")
    fun observeByRecordIdAndType(recordId: Long, type: String): Flow<List<MediaAttachmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attachment: MediaAttachmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attachments: List<MediaAttachmentEntity>): List<Long>

    @Update
    suspend fun update(attachment: MediaAttachmentEntity)

    @Delete
    suspend fun delete(attachment: MediaAttachmentEntity)

    @Query("DELETE FROM media_attachments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM media_attachments WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}
