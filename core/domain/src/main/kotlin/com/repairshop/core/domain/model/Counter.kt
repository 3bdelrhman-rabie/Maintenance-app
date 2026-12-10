package com.repairshop.core.domain.model

data class Counter(
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val lastNumber: Int,
    val createdAt: Long,
    val updatedAt: Long
)
