package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "reviews",
    primaryKeys = ["sessionId", "position"],
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["userId", "cardId", "reviewedAt"])]
)
data class ReviewEntity(
    val sessionId: String,
    val position: Int,
    val userId: Long,
    val cardId: Long,
    val rating: String,
    val reviewedAt: Long,
    val difficulty: Double,
    val stability: Double,
    val dueAt: Long
)
