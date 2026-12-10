package com.repairshop.core.domain.model

data class MediaAttachment(
    val id: Long = 0,
    val recordId: Long,
    val uri: String,
    val type: MediaType,
    val uploadedAt: Long
)

enum class MediaType {
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT
}
