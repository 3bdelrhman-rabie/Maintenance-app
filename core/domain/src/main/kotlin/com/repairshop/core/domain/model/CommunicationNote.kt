package com.repairshop.core.domain.model

data class CommunicationNote(
    val id: Long = 0,
    val recordId: Long,
    val note: String,
    val direction: CommunicationDirection,
    val timestamp: Long
)

enum class CommunicationDirection {
    INBOUND,
    OUTBOUND
}
