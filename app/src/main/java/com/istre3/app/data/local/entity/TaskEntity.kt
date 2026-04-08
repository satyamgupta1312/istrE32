package com.istre3.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val type: String,
    val status: String,
    val consumerName: String = "",
    val consumerPhone: String = "",
    val consumerAddress: String = "",
    val consumerLat: Double? = null,
    val consumerLng: Double? = null,
    val itemCount: Int = 0,
    val createdAt: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)
