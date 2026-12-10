package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.CommunicationDirection
import com.repairshop.core.domain.model.CommunicationNote

@Entity(
    tableName = "communication_notes",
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
data class CommunicationNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordId: Long,
    val note: String,
    val direction: String,
    val timestamp: Long
)

fun CommunicationNoteEntity.toDomain(): CommunicationNote = CommunicationNote(
    id = id,
    recordId = recordId,
    note = note,
    direction = CommunicationDirection.valueOf(direction),
    timestamp = timestamp
)

fun CommunicationNote.toEntity(): CommunicationNoteEntity = CommunicationNoteEntity(
    id = id,
    recordId = recordId,
    note = note,
    direction = direction.name,
    timestamp = timestamp
)
