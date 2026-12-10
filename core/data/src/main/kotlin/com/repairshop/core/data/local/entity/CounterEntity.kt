package com.repairshop.core.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repairshop.core.domain.model.Counter

@Entity(
    tableName = "counters",
    indices = [Index(value = ["year", "month"], unique = true)]
)
data class CounterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val year: Int,
    val month: Int,
    val lastNumber: Int,
    val createdAt: Long,
    val updatedAt: Long
)

fun CounterEntity.toDomain(): Counter = Counter(
    id = id,
    year = year,
    month = month,
    lastNumber = lastNumber,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Counter.toEntity(): CounterEntity = CounterEntity(
    id = id,
    year = year,
    month = month,
    lastNumber = lastNumber,
    createdAt = createdAt,
    updatedAt = updatedAt
)
