package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.MediaAttachment
import com.repairshop.core.domain.model.MediaType

@Entity(
    tableName = "media_attachments",
    foreignKeys = [
        ForeignKey(
            entity = ServiceRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId")]
)
data class MediaAttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordId: Long,
    val uri: String,
    val type: String,
    val uploadedAt: Long
)

fun MediaAttachmentEntity.toDomain(): MediaAttachment = MediaAttachment(
    id = id,
    recordId = recordId,
    uri = uri,
    type = MediaType.valueOf(type),
    uploadedAt = uploadedAt
)

fun MediaAttachment.toEntity(): MediaAttachmentEntity = MediaAttachmentEntity(
    id = id,
    recordId = recordId,
    uri = uri,
    type = type.name,
    uploadedAt = uploadedAt
)
